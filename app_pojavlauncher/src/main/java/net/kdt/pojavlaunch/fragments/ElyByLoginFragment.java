package net.kdt.pojavlaunch.fragments;

import android.net.Uri;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.extra.ExtraConstants;

public class ElyByLoginFragment extends WebViewCompletionFragment {

    public static final String TAG = "ELYBY_LOGIN_FRAGMENT";

    private static final String AUTH_URL =
            "https://autumn-glitter-a6c6.kysnow978.workers.dev/oauth/start";

    public ElyByLoginFragment() {
        super("crystal://elyby/callback", AUTH_URL);
    }

    @Override
    protected void signalCompletion(String fullUrl) {
        FragmentActivity activity = getActivity();
        if (activity == null) return;

        Uri uri = Uri.parse(fullUrl);

        String error = uri.getQueryParameter("error");
        if (error != null) {
            Toast.makeText(activity, "Ely.by login failed: " + error,
                    Toast.LENGTH_LONG).show();
            activity.onBackPressed();
            return;
        }

        String ticket = uri.getQueryParameter("ticket");

        if (ticket == null || !ticket.matches("[a-f0-9]{64}")) {
            Toast.makeText(activity, "Invalid Ely.by login ticket",
                    Toast.LENGTH_LONG).show();
            activity.onBackPressed();
            return;
        }

        ExtraCore.setValue(ExtraConstants.ELYBY_LOGIN_TODO, ticket);

        Toast.makeText(activity, "Ely.by login completed",
                Toast.LENGTH_SHORT).show();

        Tools.backToMainMenu(activity);
    }
}
