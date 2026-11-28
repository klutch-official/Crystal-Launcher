#include <jni.h>
#include <stdint.h>
#include <stdbool.h>
#include <string.h>
#include <cdiscord.h>

#define CRYSTAL_DISCORD_APP_ID UINT64_C(1571571651093733446)

static Discord_Client discord_client;
static Discord_Activity discord_activity;
static Discord_ActivityAssets discord_assets;

static bool discord_initialized = false;

static char activity_name_text[] = "Crystal Launcher";
static char activity_details_text[] = "Browsing the launcher";
static char activity_state_text[] = "Choosing a Minecraft version";
static char activity_image_text[] = "crystal_logo";

static Discord_String activity_name = {
    (uint8_t *)activity_name_text,
    sizeof(activity_name_text) - 1
};

static Discord_String activity_details = {
    (uint8_t *)activity_details_text,
    sizeof(activity_details_text) - 1
};

static Discord_String activity_state = {
    (uint8_t *)activity_state_text,
    sizeof(activity_state_text) - 1
};

static Discord_String activity_image = {
    (uint8_t *)activity_image_text,
    sizeof(activity_image_text) - 1
};

static void on_status_changed(
        Discord_Client_Status status,
        Discord_Client_Error error,
        int32_t errorDetail,
        void *userData) {

    if (status != Discord_Client_Status_Ready) {
        return;
    }

    Discord_Activity_SetName(&discord_activity, activity_name);
    Discord_Activity_SetType(
        &discord_activity,
        Discord_ActivityTypes_Playing
    );

    Discord_Activity_SetDetails(
        &discord_activity,
        &activity_details
    );

    Discord_Activity_SetState(
        &discord_activity,
        &activity_state
    );

    Discord_ActivityAssets_Init(&discord_assets);

    Discord_ActivityAssets_SetLargeImage(
        &discord_assets,
        &activity_image
    );

    Discord_Activity_SetAssets(
        &discord_activity,
        &discord_assets
    );

    Discord_Client_UpdateRichPresence(
        &discord_client,
        &discord_activity,
        NULL,
        NULL,
        NULL
    );
}

JNIEXPORT void JNICALL
Java_net_kdt_pojavlaunch_DiscordPresence_nativeInitialize(
        JNIEnv *env,
        jclass clazz) {

    if (discord_initialized) {
        return;
    }

    Discord_Client_Init(&discord_client);
    Discord_Client_SetApplicationId(
        &discord_client,
        CRYSTAL_DISCORD_APP_ID
    );

    Discord_Activity_Init(&discord_activity);

    Discord_Client_SetStatusChangedCallback(
        &discord_client,
        on_status_changed,
        NULL,
        NULL
    );

    discord_initialized = true;
    Discord_Client_Connect(&discord_client);
}

JNIEXPORT void JNICALL
Java_net_kdt_pojavlaunch_DiscordPresence_nativeDisconnect(
        JNIEnv *env,
        jclass clazz) {

    if (!discord_initialized) {
        return;
    }

    Discord_Client_Disconnect(&discord_client);

    Discord_ActivityAssets_Drop(&discord_assets);
    Discord_Activity_Drop(&discord_activity);
    Discord_Client_Drop(&discord_client);

    discord_initialized = false;
}
