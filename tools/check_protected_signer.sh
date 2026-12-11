#!/usr/bin/env bash
# Inspect the published signing identity without building or publishing an APK.
set -euo pipefail
umask 077
readonly expected=aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55
if [[ -z "${NYX_KEYSTORE_BASE64:-}" ]]; then
  printf '%s\n' 'The protected NYX signing secret is missing.' >&2
  exit 1
fi

# The existing release consumes the AGP default debug keystore identity. Keep
# the decoded file away from that path, caches, artifacts, and the repository.
scratch=$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/nyx-signer.XXXXXXXX")
trap 'rm -f -- "$scratch/store" "$scratch/cert.der" "$scratch/proof.csr"; rmdir -- "$scratch"' EXIT
if ! printf '%s' "$NYX_KEYSTORE_BASE64" | base64 --decode > "$scratch/store" 2>/dev/null ||
   [[ ! -s "$scratch/store" ]]; then
  echo 'The protected NYX signing secret does not decode to a keystore.' >&2
  exit 1
fi
unset NYX_KEYSTORE_BASE64

# Android's default debug alias and passwords are part of the existing AGP
# build contract, not alternate owner credentials.
if ! keytool -exportcert -alias androiddebugkey -keystore "$scratch/store" \
       -storepass android -file "$scratch/cert.der" >/dev/null 2>&1; then
  echo 'The protected store cannot provide the established Android signing alias.' >&2
  exit 1
fi
actual=$(sha256sum "$scratch/cert.der")
actual=${actual%% *}
if [[ "$actual" != "$expected" ]]; then
  echo 'Certificate mismatch. Restore the established keystore; no candidate or release was made.' >&2
  exit 1
fi

# A trusted-certificate-only entry produces the same public bytes but cannot
# sign an APK. Require proof that the existing private-key entry is usable.
if ! keytool -certreq -alias androiddebugkey -keystore "$scratch/store" \
       -storepass android -keypass android -file "$scratch/proof.csr" >/dev/null 2>&1; then
  echo 'The correct certificate is present, but the signing key is not usable.' >&2
  exit 1
fi
printf 'Protected NYX signing key verified; certificate SHA-256: %s\n' "$expected"
