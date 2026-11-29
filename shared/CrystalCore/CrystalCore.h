#ifndef CRYSTAL_CORE_H
#define CRYSTAL_CORE_H

#ifdef __cplusplus
extern "C" {
#endif

#define CRYSTAL_CORE_VERSION "0.1.0"

const char *crystal_core_version(void);

int crystal_core_is_valid_username(const char *username);

long long crystal_core_remaining_seconds(
    long long expires_at_seconds,
    long long current_time_seconds
);

#ifdef __cplusplus
}
#endif

#endif
