#include <jni.h>
#include "CrystalCore.h"

JNIEXPORT jstring JNICALL
Java_net_kdt_pojavlaunch_CrystalCore_nativeGetVersion(
        JNIEnv *env,
        jclass clazz) {
    return (*env)->NewStringUTF(env, crystal_core_version());
}

JNIEXPORT jboolean JNICALL
Java_net_kdt_pojavlaunch_CrystalCore_nativeIsValidUsername(
        JNIEnv *env,
        jclass clazz,
        jstring username) {

    if (username == NULL) {
        return JNI_FALSE;
    }

    const char *value = (*env)->GetStringUTFChars(env, username, NULL);

    if (value == NULL) {
        return JNI_FALSE;
    }

    int valid = crystal_core_is_valid_username(value);

    (*env)->ReleaseStringUTFChars(env, username, value);

    return valid ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jlong JNICALL
Java_net_kdt_pojavlaunch_CrystalCore_nativeRemainingSeconds(
        JNIEnv *env,
        jclass clazz,
        jlong expiresAtSeconds,
        jlong currentTimeSeconds) {

    return (jlong) crystal_core_remaining_seconds(
        (long long) expiresAtSeconds,
        (long long) currentTimeSeconds
    );
}
