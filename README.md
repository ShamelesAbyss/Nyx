<div align="center">

<img src="brand/eclipse-hero.svg" alt="NYX Eclipse AI — Your intelligence. Your device. Your rules." width="100%">

# NYX ECLIPSE AI

**A local-first Android AI workstation.**  
Run models. Direct agents. Execute authorized work. Keep the evidence.

[![Release](https://img.shields.io/badge/RELEASE-v0.9.3_PRISM-9D72F6?style=for-the-badge&logo=github&logoColor=white)](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.3)
[![Android](https://img.shields.io/badge/ANDROID-ARM64-37A76F?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/KOTLIN-JETPACK_COMPOSE-7856D9?style=for-the-badge&logo=kotlin&logoColor=white)](#build-and-contribute)
[![License](https://img.shields.io/badge/LICENSE-APACHE_2.0-6854AA?style=for-the-badge)](LICENSE)

[**Download**](#download) · [**Explore**](#the-workstation) · [**Architecture**](#architecture) · [**Verification**](#verification) · [**Road-to-1.0**](#road-to-10)

</div>

---

## Intelligence should belong to you.

NYX brings model inference, agents and evidence-oriented execution into one native Android workspace. It is designed to operate on hardware you control, with a choice of model providers and explicit permission boundaries. No account, subscription or mandatory cloud provider is required for native inference.

Rather than treating an assistant's confident answer as proof of completed work, NYX records the observations behind its tasks: execution results, owned files, checksums and persistent histories. Those checks establish particular technical facts, not the truth of every model-generated claim.

## Download

<div align="center">

<img src="brand/nyx_launcher.png" width="100" alt="Existing NYX application icon">

### [Download NYX v0.9.3 — Project PRISM (APK)](https://github.com/ShamelesAbyss/Nyx/releases/download/v0.9.3/NYX-v0.9.3.apk)

[All release assets](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.3) · [SHA-256 checksums](https://github.com/ShamelesAbyss/Nyx/releases/download/v0.9.3/NYX-v0.9.3-SHA256SUMS.txt) · [Source archive](https://github.com/ShamelesAbyss/Nyx/releases/download/v0.9.3/NYX-Source-v0.9.3.zip)

</div>

> [!IMPORTANT]
> The current APK is ARM64-only and uses the established **debug signing certificate**. It is an experimental development distribution, not a production-signed store release. Existing installations with the same signer can update in place; back up important data first. No model weights are bundled.

> **In development:** [Operation Nocturne](docs/NOCTURNE.md) is being qualified. The download above remains the latest public release.

## The workstation

| System | What NYX provides |
| :--- | :--- |
| **Native inference** | Bundled llama.cpp CPU runtime, compatible GGUF import and model management; no Termux required for basic native chat. |
| **Provider flexibility** | Native GGUF, Ollama and configured OpenAI-compatible endpoints, behind a shared provider layer. |
| **Autonomous objectives** | Capability-aware planning, dependency-aware tasks, bounded repair, durable state, execution histories and explicit verification. |
| **Termux / Debian PRoot** | Optional authorized terminal and development tools; environment detection and permission-scoped execution. |
| **Workbench** | Retained research inputs and selected work products, with ownership and integrity checks, preview, save and share. |
| **Arsenal & Gateways** | Scoped skills and MCP/GitHub integration with credentials, budgets and allowlists. |
| **Mission Results** | Deterministic presentation of recorded checks, actual outputs and available artifacts; historical selection cannot control another mission. |
| **Adaptive performance** | Eco, Balanced, Performance and Adaptive modes, bounded calibration, native prompt reuse and resource-aware scheduling. |

These are implemented capabilities with different levels of verification. The project owner reports substantial real-world use on a Pixel 10 Pro Fold, on both its cover display and unfolded inner display. Formal, version-specific physical-device and real-model workflow acceptance remains open.

### Project PRISM — nine destinations, one interface

The adaptive Eclipse shell unifies the navigation and presentation of Chat, Models, Agents, Autonomy, Arsenal, Gateways, Workflows, Performance and Settings. Compact windows use a complete Sections menu; expanded windows expose a scrollable rail. Larger text remains a supported design target.

<div align="center">

| Chat | Models | Agents |
| :---: | :---: | :---: |
| <img src="docs/prism/emulator-acceptance/01-chat-360x640.png" width="210" alt="Chat"> | <img src="docs/prism/emulator-acceptance/02-models-360x640.png" width="210" alt="Models"> | <img src="docs/prism/emulator-acceptance/03-agents-360x640.png" width="210" alt="Agents"> |
| **Autonomy** | **Arsenal** | **Gateways** |
| <img src="docs/prism/emulator-acceptance/04-autonomy-360x640.png" width="210" alt="Autonomy"> | <img src="docs/prism/emulator-acceptance/05-arsenal-360x640.png" width="210" alt="Arsenal"> | <img src="docs/prism/emulator-acceptance/06-gateways-360x640.png" width="210" alt="Gateways"> |
| **Workflows** | **Performance** | **Settings** |
| <img src="docs/prism/emulator-acceptance/07-workflows-360x640.png" width="210" alt="Workflows"> | <img src="docs/prism/emulator-acceptance/08-performance-360x640.png" width="210" alt="Performance"> | <img src="docs/prism/emulator-acceptance/09-settings-360x640.png" width="210" alt="Settings"> |

<img src="docs/prism/emulator-acceptance/10-expanded-rail-1000x800.png" width="700" alt="Expanded navigation rail on emulator">

*Actual PRISM emulator acceptance screenshots; not physical foldable screenshots or artistic mockups.*

</div>

## Architecture

<img src="brand/eclipse-architecture.svg" width="100%" alt="NYX architecture: Android interface, objective engine, providers, tools, evidence verifier and persistent state">

NYX separates inference from execution authority. A model proposes bounded work; the objective engine dispatches dependency-ready tasks within resource and permission limits; the verifier records local observations before declaring technical completion.

- **Direct, Incremental, Full and Guided** strategies use observed model capabilities. Guided inference cannot execute privileged tools.
- **Quick Actions** allow explicitly approved inspection, fixed project tests and existing Workbench artifact verification without model planning.
- **Recovery** preserves task history and requires review for uncertain mutations rather than automatically replaying them.
- **Security** uses task-scoped authority, Android permissions, guarded paths and credential handling. There is no root or hidden permission bypass.

## Getting started

### A. Native GGUF

1. Install the current APK on a compatible ARM64 Android device.
2. Obtain a compatible small instruct-tuned GGUF model under its own license. Start with a modest context and model size.
3. Open **Models → Import GGUF**, select the file, review metadata and memory admission, and load the model.
4. Open **Chat** and send a short prompt.

Native Android inference requires further physical-device acceptance. Linux host inference and ARM64 packaging do not establish real-device performance.

### B. Ollama or compatible endpoint

1. Set up a local or remote inference server you trust. For on-device terminal tools, follow the [Termux setup instructions](USER_GUIDE.md).
2. In Settings configure the appropriate endpoint, for example `http://127.0.0.1:11434` for a local Ollama server or the configured OpenAI-compatible `/v1` URL.
3. Connect, select an available model and test a simple chat. Managed Ollama lifecycle controls remain evidence-gated.
4. Grant terminal and workspace permissions only if you want those optional capabilities.

See [USER_GUIDE.md](USER_GUIDE.md) for setup, local tools, model selection, agents, objectives, retained artifacts and troubleshooting.

## Requirements

| | |
| :--- | :--- |
| Package | `com.nyx.ai` |
| Current release | 0.9.3 / versionCode 27 |
| Android | API 26 minimum; API 37 compile/target |
| Architecture | `arm64-v8a` |
| Storage / memory | Model- and context-dependent; leave headroom for import and working state |
| Termux | Optional; required for its associated terminal workflows |
| License | Apache-2.0; bundled upstream components retain their notices |

## Verification

| PRISM release evidence | Reported result |
| :--- | :--- |
| JVM suite | **1,251 tests / 137 suites**; no failures, errors or skips |
| Production-screen host checks | **48** passed |
| Console host checks | **24** passed |
| Emulator instrumentation | **12/12** passed |
| Exact APK emulator acceptance | All nine destinations rendered; expanded rail and 170% text checked |
| Upgrade | v0.9.2.1 → v0.9.3 on emulator; data marker retained |
| Native packaging | ARM64; app and test APKs passed 16 KB ZIP alignment |

These figures describe the published release evidence, not a new execution of its tests. The emulator used ARM64 translation.

**Owner-reported physical-device use:** The project owner confirms substantial hands-on use of NYX on a Google Pixel 10 Pro Fold, using both the normal cover display and the unfolded inner display. This is real-world ARM64 phone and foldable usage evidence, not emulator evidence. The exact tested APK version, feature-by-feature results and measurement logs have not yet been supplied for this README audit. Formal acceptance of fold/unfold transitions, IME, TalkBack, SAF recovery, native model execution, Termux/PRoot/Ollama and real-model autonomous outcomes therefore remains to be documented separately.

[Release notes](RELEASE_NOTES_v0.9.3.md) · [Implementation report](PRISM_IMPLEMENTATION_REPORT.md) · [Test evidence](TEST_RESULTS.md) · [Device acceptance matrix](docs/prism/DEVICE_ACCEPTANCE.md)

## Road to 1.0

NYX is an experimental application. The next engineering focus should be turning the existing owner-reported real-device usage into repeatable, version-specific acceptance evidence, small-model reliability, lifecycle and permission recovery, foldable accessibility, durable local deliverables, and a sustainable signing and distribution pipeline. F-Droid eligibility is an investigation target, **not an existing listing or approval**.

Research currently has bounded URL-driven retrieval; general browser automation, broad search and advanced document parsers are not established capabilities. Not every model can plan, invoke tools or complete artifact workflows. Evidence of retained bytes does not guarantee semantic correctness. No universal performance or battery claim is made.

## Engineering lineage

| Release | Milestone |
| :--- | :--- |
| [0.9.3](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.3) | PRISM — adaptive Eclipse shell and owned Mission Results |
| [0.9.2.1](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.2.1) | Relay Ownership Hotfix — safer managed-server recovery |
| [0.9.2](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.2) | Relay — planning evidence, routing and telemetry |
| [0.9.1](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.1) | Ignition — deterministic Quick Actions |
| [0.9.0](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.9.0) | Bedrock — secure autonomous execution |
| [0.8.9](https://github.com/ShamelesAbyss/Nyx/releases/tag/v0.8.9) | Workbench — retained work products |

[Full changelog](CHANGELOG.md) · [All releases](https://github.com/ShamelesAbyss/Nyx/releases) · [Complete previous README technical reference](README-PRISM-REFERENCE.md)

## Build and contribute

Use the documented JDK 21, Android SDK/NDK, CMake, Kotlin and Gradle wrapper versions. Read [AGENTS.md](AGENTS.md) before making changes; the [build handoff](docs/CODEX_HANDOFF.md) defines the protected owner-approved release process and established certificate requirements.

| Resource | Purpose |
| :--- | :--- |
| [BUILD.md](BUILD.md) | Build, test, signing and packaging instructions |
| [USER_GUIDE.md](USER_GUIDE.md) | Complete user documentation |
| [ENGINEERING_STANDARDS.md](ENGINEERING_STANDARDS.md) | Compatibility and engineering policy |
| [BEDROCK_SECURITY_AUDIT.md](BEDROCK_SECURITY_AUDIT.md) | Security and boundary audit |
| [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) | Upstream attribution |
| [Issues](https://github.com/ShamelesAbyss/Nyx/issues) | Reproducible bug reports and feature proposals |

Contributions should include focused tests and honest evidence. Do not expose signing material, credentials, private data or model weights.

<div align="center">

<img src="brand/eclipse-emblem.svg" alt="NYX documentation emblem" width="104">

**Your intelligence. Your device. Your rules.**

<sub>NYX ECLIPSE AI · SHAMELESABYSS · Apache-2.0</sub>

</div>

---

### In Loving Memory of Ashlan Haley Rapponotti

*June 21, 2003 – November 13, 2026*

For the beautiful woman who listened to my passions, believed in me, and made my world a happier place simply by being part of it.

Every creation, every discovery, and every milestone reached carries a piece of my heart dedicated to you.

**Forever loved. Forever missed. Forever remembered.** 💜
