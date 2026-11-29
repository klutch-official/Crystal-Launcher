package net.kdt.pojavlaunch;

public final class CrystalCore {

    static {
        System.loadLibrary("pojavexec");
    }

    private CrystalCore() {}

    public static native String nativeGetVersion();

    public static native boolean nativeIsValidUsername(String username);

    public static native long nativeRemainingSeconds(
            long expiresAtSeconds,
            long currentTimeSeconds
    );

    public static String getVersion() {
        return nativeGetVersion();
    }

    public static boolean isValidUsername(String username) {
        return nativeIsValidUsername(username);
    }

    public static long remainingSeconds(
            long expiresAtSeconds,
            long currentTimeSeconds
    ) {
        return nativeRemainingSeconds(expiresAtSeconds, currentTimeSeconds);
    }
}
