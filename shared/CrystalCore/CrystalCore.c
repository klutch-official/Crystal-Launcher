#include "CrystalCore.h"

const char *crystal_core_version(void) {
    return CRYSTAL_CORE_VERSION;
}

int crystal_core_is_valid_username(const char *username) {
    if (username == 0) {
        return 0;
    }

    int length = 0;

    while (username[length] != '\0') {
        char c = username[length];

        if (!((c >= 'A' && c <= 'Z') ||
              (c >= 'a' && c <= 'z') ||
              (c >= '0' && c <= '9') ||
              c == '_')) {
            return 0;
        }

        length++;

        if (length > 16) {
            return 0;
        }
    }

    return length >= 3 && length <= 16;
}

long long crystal_core_remaining_seconds(
    long long expires_at_seconds,
    long long current_time_seconds
) {
    if (expires_at_seconds <= current_time_seconds) {
        return 0;
    }

    return expires_at_seconds - current_time_seconds;
}
