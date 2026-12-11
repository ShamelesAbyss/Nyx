# NYX v0.10.0 | Nocturne

**Qualification candidate. Not a public release.** PRISM is still the latest public download.

- **Local intelligence stays local.** Stop and Unload now invalidate queued native model operations as well as in-flight work. Fresh requests remain possible after cancellation. CPU inference continues to use bundled llama.cpp; no GPU acceleration claim.
- **Work is only complete when the checks pass.** Malformed stored evidence can no longer silently become a weaker verification path. Resuming a task retains its declared checks rather than losing them when results are saved.
- **Clearer environment setup.** NYX distinguishes absent tools from failed or incomplete Termux/PRoot probes. Managed Ollama gives specific next steps and does not launch a binary known to be incompatible.
- **An adaptive workspace.** The existing nine destinations remain available. On separating hinges the shell uses a continuous pane, and compact navigation gives the keyboard more room without losing the Sections menu.

The distribution build is non-debuggable and retains the established certificate for upgrades. The package remains `com.nyx.ai` (versionCode 28), ARM64, minimum Android API 26. No Room schema migration, change of signing identity, mandatory cloud service, or new tool authority is planned in this candidate.

The [qualification record and Pixel Fold checklist](docs/NOCTURNE.md) distinguish focused host evidence, Android CI, signed installation and formal physical-device acceptance. Distribution and official F-Droid submission require separate owner approval.
