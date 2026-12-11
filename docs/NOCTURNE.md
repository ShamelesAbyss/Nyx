# Operation Nocturne

Nocturne is a **development checkpoint**, not a release or proof of physical-device
behavior. The current public baseline is PRISM (v0.9.3, versionCode 27,
`com.nyx.ai`). It resolves to commit `f767d8f2013250ee8617f5c82b1bbfde28289bdd`.
The campaign starts from `1c8b28e4dafea9d9bc37ffd5bf3b05495bf87e24` on main.
The difference at campaign start is infrastructure and documentation, not
a different runtime shipped under the same version.

## Non-publishing release path

1. Download and check the public PRISM APK. Its checked-in signing pin and
   its public APK certificate must agree.
2. Use the protected **Verify protected signing identity** action with the
   owner's normal environment approval. It exports only the public certificate
   into runner scratch, proves the correct private entry can sign, then deletes
   scratch. It does not build/sign an APK, upload artifacts, tag, or publish.
3. Stage application changes together and run exact-commit Verify. Distinguish
   standalone JVM regressions, real host/native tests, Android emulator tests,
   and physical hardware acceptance.
4. Package the non-debuggable release variant with the existing NYX signer.
   The debug and Android instrumentation builds remain verification tools.
   Preserve APK alignment before signing so a source rebuild can be compared.
   Establish the private transfer of an owner-signed candidate before uploading
   any candidate built with the established key. Ordinary CI evidence and
   disposable-signature APKs are not distribution candidates.
5. Target versionName 0.10.0 and versionCode 28 or greater than every supported
   public distribution at qualification. Preserve package, Room/user data,
   signer, nine destinations, Eclipse artwork, and the README memorial.
6. Ask the owner to complete the physical-device checklist and approve final
   protected publication. No automated promotion or F-Droid submission.

## Scope and local evidence

- Native runtime: stop/unload ownership, GGUF import boundaries, context
  budgets, streaming and memory recovery. Existing CPU intelligence must
  remain usable offline. Any GPU claim requires a device and actual measurements.
- Objective execution: a persisted verification plan must fail closed on
  malformed evidence, preserve declarations when saving reports, and never
  use model prose as process exit or output proof.
- Termux/PRoot/Ollama: report the missing component and clear recovery steps
  while retaining user permission, allowlists, and task/workspace ownership.
- Adaptive workspace: allow a real separating hinge or IME to constrain the
  existing shell while retaining all destinations and controls. A synthetic
  fold test is not a Pixel Fold or GrapheneOS hardware test.
- Open Horizon: official F-Droid preparation is separate from GitHub source
  development. Preserve public distribution signing continuity, do not share
  signing material, and do not submit before the owner's approval.

## Physical acceptance on Pixel 10 Pro Fold

1. Back up NYX through its supported export; retain the current PRISM install.
   Install the owner-signed candidate **over** PRISM without clearing data.
   Confirm existing conversations, settings, files, and an imported model remain.
2. Open an objective, cover screen → inner screen → cover screen with
   keyboard open. Check system Back, IME, readable panes and all nine destinations.
3. Enable airplane mode. Open an appropriately sized known GGUF model through
   the document picker; record load/first token, then stop during streaming,
   unload, and retry. No login or remote service should be required.
4. Test existing Termux / Debian PRoot / managed Ollama individually. Confirm
   explicit approval and bounded workspace ownership; complete one independent
   setup on non-rooted Android if needed. Do not enable permissions app-wide to
   make diagnostics appear green.
5. Run a non-networked sample objective against a throwaway workspace. Confirm
   actual output and checksums, restart NYX, and confirm the result and task
   history persist. Do not replay an interrupted mutating task automatically.
6. Check installation/alignment against the qualification report. Record device,
   OS build, page size, tested actions, and any remaining blockers. Do not
   report an untested configuration as supported.

For the original signing certificate recovery and physical device procedure,
see [the owner acceptance checklist](NOCTURNE_OWNER_ACCEPTANCE.md).
