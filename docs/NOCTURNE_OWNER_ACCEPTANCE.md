# Nocturne: owner signing recovery and Fold acceptance

Signing is **on hold until the owner resumes it**. These instructions do not
authorize a signature, release, or F-Droid submission. The Nocturne test APK
uses a disposable identity and must not replace an installed copy of PRISM.

## 1. Verify the existing keystore on a trusted computer

Use the original **PRISM** keystore or its exact backup. The expected SHA-256
certificate fingerprint is
`aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55`.
A malformed Base64 secret does not establish a mismatch because the diagnostic
cannot yet read a certificate. Do not run `keytool -genkeypair` or let an IDE
generate a replacement.

In PowerShell, enter the path to an existing trusted backup when prompted.
The temporary file written here contains only the public DER certificate.
The original keystore is read-only and the password is entered directly at
the keytool prompt, not on a command line.

```powershell
$path = (Resolve-Path -LiteralPath (Read-Host 'Exact original NYX keystore path')).Path
$expected = 'aa188be93aff8afda48936af2ddc4ee3e9a02a0cc6b4607addb09c8dd3a6bb55'
$cert = Join-Path ([IO.Path]::GetTempPath()) ("nyx-public-cert-" + [Guid]::NewGuid() + ".der")
try {
    & keytool -exportcert -alias androiddebugkey -keystore $path -file $cert
    if ($LASTEXITCODE -ne 0) { throw 'Cannot read the original certificate using the release alias.' }
    $actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $cert).Hash.ToLowerInvariant()
    if ($actual -ne $expected) { throw "Wrong certificate ($actual). Stop. Do not replace or regenerate a key." }
    Write-Host "Original NYX certificate confirmed: $actual"
} finally {
    if (Test-Path -LiteralPath $cert) { Remove-Item -LiteralPath $cert }
}
```

If the alias or password fails or the fingerprint differs, stop. Try the next
trusted backup; do not uninstall the existing app. The value on GitHub is not a
recoverable backup. A different certificate will not upgrade PRISM in place.

## 2. Restore the protected value only when ready

After the check above succeeds, use a GitHub CLI session authenticated as the
repo owner. With the same `$path` in that PowerShell session, pipe the exact
file bytes as standard Base64. This changes only the environment-scoped NYX
secret, not the PEM certificate, alias, repository-wide secrets or approvals.
Do not use a filename as the secret value, print or save the Base64, or paste
it into messages.

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes($path)) |
    gh secret set NYX_KEYSTORE_BASE64 --env release --repo ShamelesAbyss/Nyx
if ($LASTEXITCODE -ne 0) { throw 'GitHub did not confirm saving the protected NYX secret.' }
```

After owner authorization, rerun **Verify protected signing identity**, select
the `release` environment in **Review deployments**, and approve that
diagnostic only. Require its explicit matched-certificate and usable-key
result. This workflow does not issue an APK or publish. Do not dispatch the
separate **Release** workflow or enable a bypass.

## 3. Test the owner-signed Nocturne candidate on the Fold

Wait for a privately delivered, verified candidate, not the disposable CI APK.
Keep PRISM installed, and back up important device data using available
NYX export mechanisms before testing. Confirm the APK manifest reports
`com.nyx.ai`, versionName `0.10.0`, versionCode `28`, and the established
certificate above. Compare the provided SHA-256 to the downloaded APK with
`Get-FileHash -Algorithm SHA256 -LiteralPath $apk`; check the certificate with
the installed Android SDK's `apksigner verify --verbose --print-certs`.
If Android rejects the update, record the exact error and do not uninstall,
clear data, or use downgrade/signature bypass options.

| Area | Physical test and pass condition |
| --- | --- |
| Upgrade and restart | Install as an update; reopen saved chats, settings, and a known local model. Force-stop and relaunch once. The same data is still present. |
| Fold and IME | Open all nine destinations, switch cover → inner → cover with a text draft and keyboard open, then rotate. No draft loss or inaccessible control. With a separating hinge, active controls stay within usable content. |
| ARM64 inference | Use only a checksum-pinned GGUF that is already on the device. In airplane mode ask a simple known-answer question. Verify output; stop an active request, then retry one fresh request. No cancelled text should resume later. Record model and context settings. |
| Owned local execution | Use a disposable workspace with no credentials and a small deterministic program. Approve only the relevant access. Confirm failing test evidence, apply a known repair, rerun and compare retained report bytes and SHA-256 outside the app. Decline an unnecessary permission and confirm it stays denied. |
| Recovery | With an interrupted **read-only** trial, reopen and review its status. With a fixture designated uncertain or mutating, confirm the app does not automatically replay it. Keep the original workspace unchanged. |
| Sharing and boundaries | Export one approved fixture artifact. Confirm the share sheet contains only the selected content, files outside the workspace are not allowed, and output survives navigation. |
| Device record | Record device model, Android/GrapheneOS build and observed times. If using ADB, record `adb shell getconf PAGE_SIZE`; never report 16 KiB runtime as tested if the device reports 4096. |

Record pass, fail, or not tested for each row. Emulator evidence is not
physical hardware evidence. Report only hashes, test labels and redacted
errors; don't send key material, secrets, private chats or workspace contents.
A separate final owner authorization is required before protected publication.
