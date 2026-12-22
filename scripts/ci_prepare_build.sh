#!/usr/bin/env bash
# Prepare ignored API_KEYS and signing keystore for a CI build.
#
# Environment/secrets:
#   TELEGRAM_APP_ID, TELEGRAM_APP_HASH, MAPS_V2_API
#   EXINUGRAM_KEYSTORE_BASE64, EXINUGRAM_KEYSTORE_PASSWORD,
#   EXINUGRAM_KEY_ALIAS, EXINUGRAM_KEY_PASSWORD
#
# Missing Telegram keys fall back to compile-only placeholders and emit a warning.
# Missing keystore secrets generate a temporary CI keystore (signature changes every run).
set -euo pipefail

ROOT="${GITHUB_WORKSPACE:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)}"
cd "$ROOT"

app_id="${TELEGRAM_APP_ID:-0}"
app_hash="${TELEGRAM_APP_HASH:-}"
maps_api="${MAPS_V2_API:-}"

store_password="${EXINUGRAM_KEYSTORE_PASSWORD:-exinugram-ci}"
key_alias="${EXINUGRAM_KEY_ALIAS:-exinugram}"
key_password="${EXINUGRAM_KEY_PASSWORD:-$store_password}"
keystore="TMessagesProj/config/exteraGram.jks"
mkdir -p "$(dirname "$keystore")"

if [[ -n "${EXINUGRAM_KEYSTORE_BASE64:-}" ]]; then
    printf '%s' "$EXINUGRAM_KEYSTORE_BASE64" | base64 --decode > "$keystore"
    echo "Using keystore from EXINUGRAM_KEYSTORE_BASE64."
else
    key_password="exinugram-ci"
    store_password="exinugram-ci"
    key_alias="exinugram"
    rm -f "$keystore"
    keytool -genkeypair -noprompt \
        -keystore "$keystore" \
        -storetype PKCS12 \
        -alias "$key_alias" \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -storepass "$store_password" \
        -keypass "$key_password" \
        -dname "CN=ExInuGram CI, O=ExInuGram" >/dev/null 2>&1
    echo "::warning title=Ephemeral signing key::EXINUGRAM_KEYSTORE_BASE64 is not set; generated a temporary CI keystore."
fi

cat > API_KEYS <<EOF
APP_ID = ${app_id}
APP_HASH = "${app_hash}"
MAPS_V2_API = "${maps_api}"

SIGNING_KEY_PASSWORD = ${key_password}
SIGNING_KEY_ALIAS = ${key_alias}
SIGNING_KEY_STORE_PASSWORD = ${store_password}
EOF

if [[ "$app_id" == "0" || -z "$app_hash" ]]; then
    echo "::warning title=Telegram API keys missing::TELEGRAM_APP_ID / TELEGRAM_APP_HASH are not set; this APK is compile-only and cannot log in."
fi
