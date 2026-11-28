package net.kdt.pojavlaunch.authenticator.impl;

import static net.kdt.pojavlaunch.PojavApplication.sExecutorService;

import android.util.Log;

import androidx.annotation.NonNull;

import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.authenticator.AuthType;
import net.kdt.pojavlaunch.authenticator.BackgroundLogin;
import net.kdt.pojavlaunch.authenticator.accounts.Account;
import net.kdt.pojavlaunch.authenticator.accounts.Accounts;
import net.kdt.pojavlaunch.authenticator.listener.LoginListener;
import net.kdt.pojavlaunch.authenticator.model.OAuthTokenResponse;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class ElyByBackgroundLogin implements BackgroundLogin {

    public static final BackgroundLogin.Creator CREATOR = ElyByBackgroundLogin::new;

    private static final String REDEEM_URL =
            "https://autumn-glitter-a6c6.kysnow978.workers.dev/oauth/redeem?ticket=";

    private OAuthTokenResponse mOAuthData;
    private ElyAccountInfo mAccountInfo;
    private long mExpiresAt;

    private ElyByBackgroundLogin() {}

    private void acquireAccountDetails(
            @NonNull LoginListener listener,
            String ticket,
            boolean isRefresh,
            Account existingAccount
    ) {
        ProgressLayout.setProgress(ProgressLayout.AUTHENTICATE, 0);

        sExecutorService.execute(() -> {
            listener.setMaxLoginProgress(2);

            try {
                notifyProgress(listener, 1);

                RedeemResponse response = redeemTicket(ticket);

                if (response == null || response.tokens == null ||
                        response.account == null ||
                        response.tokens.accessToken == null ||
                        response.tokens.refreshToken == null ||
                        response.account.uuid == null ||
                        response.account.username == null) {
                    throw new IOException("Cloudflare returned incomplete account data");
                }

                mOAuthData = response.tokens;
                mAccountInfo = response.account;
                mExpiresAt = System.currentTimeMillis() +
                        mOAuthData.expiresIn * 1000L;

                notifyProgress(listener, 2);

                if (isRefresh) {
                    fillAccount(existingAccount);
                    existingAccount.save();

                    Tools.runOnUiThread(() ->
                            listener.onLoginDone(existingAccount));
                } else {
                    Account account = Accounts.create(this::fillAccount);

                    Tools.runOnUiThread(() ->
                            listener.onLoginDone(account));
                }

            } catch (Exception e) {
                Log.e("ElyByLogin", "Ely.by authentication failed", e);
                Tools.runOnUiThread(() -> listener.onLoginError(e));
            } finally {
                ProgressLayout.clearProgress(ProgressLayout.AUTHENTICATE);
            }
        });
    }

    private RedeemResponse redeemTicket(String ticket) throws IOException {
        HttpURLConnection connection = null;

        try {
            URL url = new URL(REDEEM_URL + ticket);
            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setUseCaches(false);
            connection.setRequestProperty("Cache-Control", "no-store");
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();

            if (status < 200 || status >= 300) {
                throw new IOException(
                        "Cloudflare ticket redemption failed (HTTP " + status + ")");
            }

            try (InputStreamReader reader =
                         new InputStreamReader(connection.getInputStream())) {
                return Tools.GLOBAL_GSON.fromJson(reader, RedeemResponse.class);
            }

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void fillAccount(Account account) {
        account.expiresAt = mExpiresAt;
        account.authType = AuthType.ELY_BY;
        account.accessToken = mOAuthData.accessToken;
        account.refreshToken = mOAuthData.refreshToken;
        account.username = mAccountInfo.username;
        account.profileId = mAccountInfo.uuid;
        account.xuid = null;
        account.updateSkinFace();
    }

    @Override
    public void createAccount(@NonNull LoginListener listener, String ticket) {
        acquireAccountDetails(listener, ticket, false, null);
    }

    @Override
    public void refreshAccount(@NonNull LoginListener listener, Account account) {
        sExecutorService.execute(() -> {
            try {
                listener.setMaxLoginProgress(2);
                notifyProgress(listener, 1);

                RefreshResponse response = refreshElyByToken(account.refreshToken);

                if (response == null ||
                        response.tokens == null ||
                        response.tokens.accessToken == null ||
                        response.account == null ||
                        response.account.uuid == null ||
                        response.account.username == null) {
                    throw new IOException("Incomplete refresh response from Cloudflare");
                }

                mOAuthData = response.tokens;
                mAccountInfo = response.account;
                mExpiresAt = System.currentTimeMillis() +
                        mOAuthData.expiresIn * 1000L;

                notifyProgress(listener, 2);

                String savedRefreshToken = account.refreshToken;

                fillAccount(account);
                account.refreshToken = savedRefreshToken;
                account.save();

                Tools.runOnUiThread(() ->
                        listener.onLoginDone(account));

            } catch (Exception e) {
                Log.e("ElyByLogin", "Ely.by token refresh failed", e);
                Tools.runOnUiThread(() ->
                        listener.onLoginError(e));
            } finally {
                ProgressLayout.clearProgress(ProgressLayout.AUTHENTICATE);
            }
        });
    }


    private RefreshResponse refreshElyByToken(String refreshToken)
            throws IOException {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(
                    "https://autumn-glitter-a6c6.kysnow978.workers.dev/oauth/refresh"
            );

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setDoOutput(true);
            connection.setUseCaches(false);

            connection.setRequestProperty(
                    "Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cache-Control", "no-store");

            JSONObject body = new JSONObject();

            try {
                body.put("refresh_token", refreshToken);
            } catch (org.json.JSONException e) {
                throw new IOException("Could not create refresh request", e);
            }

            byte[] data = body.toString().getBytes(StandardCharsets.UTF_8);

            try (OutputStream output = connection.getOutputStream()) {
                output.write(data);
            }

            int status = connection.getResponseCode();

            if (status < 200 || status >= 300) {
                throw new IOException(
                        "Cloudflare refresh failed (HTTP " + status + ")");
            }

            try (InputStreamReader reader = new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8)) {
                return Tools.GLOBAL_GSON.fromJson(reader, RefreshResponse.class);
            }

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void notifyProgress(LoginListener listener, int step) {
        Tools.runOnUiThread(() -> listener.onLoginProgress(step));
        ProgressLayout.setProgress(
                ProgressLayout.AUTHENTICATE, step * 50);
    }

    private static class RefreshResponse {
        OAuthTokenResponse tokens;
        ElyAccountInfo account;
    }

    private static class RedeemResponse {
        OAuthTokenResponse tokens;
        ElyAccountInfo account;
    }

    private static class ElyAccountInfo {
        String uuid;
        String username;
    }
}
