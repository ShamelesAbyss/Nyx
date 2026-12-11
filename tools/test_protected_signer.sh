#!/usr/bin/env bash
# Uses temporary synthetic keys only. Never invokes real signing or networking.
set -euo pipefail
root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
export RUNNER_TEMP="$tmp"
umask 077
keytool -genkeypair -keystore "$tmp/key" -alias androiddebugkey -keyalg RSA \
  -keysize 2048 -storepass android -keypass android -dname 'CN=NYX Test Fixture' \
  -validity 2 >/dev/null 2>&1
keytool -exportcert -keystore "$tmp/key" -alias androiddebugkey -storepass android \
  -file "$tmp/cert" >/dev/null 2>&1
fixture=$(sha256sum "$tmp/cert")
fixture=${fixture%% *}
cp "$root/tools/decode_protected_keystore.py" "$tmp/"
sed "s/readonly expected=.*/readonly expected=$fixture/" "$root/tools/check_protected_signer.sh" > "$tmp/check"
test "$fixture" != aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55
if NYX_KEYSTORE_BASE64='' bash "$root/tools/check_protected_signer.sh" > "$tmp/log" 2>&1; then exit 1; fi
grep -q 'is missing' "$tmp/log"
if NYX_KEYSTORE_BASE64='invalid!' bash "$root/tools/check_protected_signer.sh" > "$tmp/log" 2>&1; then exit 1; fi
grep -q 'is not valid Base64' "$tmp/log"
if NYX_KEYSTORE_BASE64=$(base64 -w0 "$tmp/key") bash "$root/tools/check_protected_signer.sh" > "$tmp/log" 2>&1; then exit 1; fi
grep -q 'Certificate mismatch' "$tmp/log"
NYX_KEYSTORE_BASE64=$(base64 -w0 "$tmp/key") bash "$tmp/check" | grep -q 'Protected NYX signing key verified'
wrapped=$(printf '\357\273\277'; base64 "$tmp/key" | sed 's/$/\r/')
NYX_KEYSTORE_BASE64="$wrapped" bash "$tmp/check" | grep -q 'Protected NYX signing key verified'
if NYX_KEYSTORE_BASE64=$(base64 -w0 "$tmp/cert") bash "$tmp/check" > "$tmp/log" 2>&1; then exit 1; fi
grep -q 'cannot provide' "$tmp/log"
keytool -importcert -noprompt -keystore "$tmp/trust" -alias androiddebugkey -storepass android \
  -file "$tmp/cert" >/dev/null 2>&1
if NYX_KEYSTORE_BASE64=$(base64 -w0 "$tmp/trust") bash "$tmp/check" > "$tmp/log" 2>&1; then exit 1; fi
grep -q 'signing key is not usable' "$tmp/log"
if compgen -G "$tmp/nyx-signer.*" >/dev/null; then exit 1; fi
printf '%s\n' 'PASS: missing, malformed, mismatched, matching, Windows-wrapped, raw-certificate, and certificate-only inputs; temporary cleanup.'
