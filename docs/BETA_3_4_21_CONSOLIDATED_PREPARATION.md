# Ultgram Beta 3.4.21 — standalone preparation and acceptance

## Source and release boundaries
Production main eb69d178: tested Beta 3.4.17 (7183033), PR #69. Draft media recovery PR #72, e677666, is ancestor of b900049 (3.4.20) and 71e6719 (activity branch); do not merge the stack twice. Candidate 3.4.21 / 7183037 uses the existing feature/ys-core-040-activity branch, one unsigned FOSS ARM64 build, original package and publisher certificate. No new Core grants, daemon communication, signing keys or root requirement. No claim of successful APK, device verification or publication until evidence is available. Existing 3.4.19 pinned extractor recovery is included; YouTube authentication is not proven resolved, and no credentials/cookies or authorization bypass are introduced.

## Observability inventory and trust boundary
| Path | Owned policy and local evidence | Core gap |
| --- | --- | --- |
| Pinned tgnet ConnectionsManager and ConnectionSocket, integrate-native-strict.py | Native MTProto/SOCKS proxy configuration and strict guard, no direct fallback intended | TCP/IPv4/IPv6 ownership and independent route/egress must be proved; guard is not an app-wide firewall |
| DNS / proxy resolution | Strict guard covers its intended native path; Java direct probe publicHost uses InetAddress.getAllByName | Resolver transport and all other upstream DNS paths unverified; do not infer encrypted DNS from configuration |
| Website extractor UltVideoSiteDownloader, Python/yt-dlp/FFmpeg | Shared bounded worker, policy rechecks and process cancellation | Native child attribution and coverage independently required; no inherited MTProto proxy |
| Direct media probe / Android DownloadManager | Epoch, account and policy checks, async disconnect request, owned download cancellation | DNS already in progress cannot be recalled; Android service UID and redirects are not Ultgram-owned sockets |
| Extractor maintenance | Strict gate, pinned embedded baseline, reviewed update and integrity validation | Separate HTTPS and local process paths; no claim of network coverage |
| Upstream calls, push, webviews, translation, other integrations | Preserve current behavior | Inventory incomplete; no whole-app leak-free claim |

Local existing explicit website queue snapshot is not a Core transport. Counts exclude stale account ownership; recent job evidence has finite monotonic freshness; invalid or missing evidence is unknown, not protection. No future helper can change enforcement; absent, incompatible, terminated or stale helper is equivalent to no evidence. No app content, URLs, cookies, account IDs, addresses, message IDs or cross-app data in reports. Core enrollment stays disabled pending Wonhee/Core authenticated acceptance and independently supported Ultgram capabilities.

## One consolidated acceptance session (after exact-head CI and signed APK)
- Upgrade from installed production package without uninstall; verify version/code/cert and retained accounts, settings, proxy and auto-post consent. Rootless A36 and Pixel 8a Enhanced.
- Public authorized standard YouTube and Shorts, Instagram Reel/post, X, TikTok, Reddit and other supported site examples; confirm actual playable chat attachment vs explicit local save. For auth-denied media report sanitized failure; do not claim access. Manual video plus M4A/MP3/Opus, automatic outgoing video, incoming local-only, group/protected-chat rules, duplicate and mixed queue capacity. Check extractor version and provenance offline.
- Strict proxy invalid/unreachable and valid routes, Wi-Fi/cellular, IPv4/IPv6, mode on during queue, metadata probe, extraction and Android DownloadManager then off; inspect independently captured controlled network evidence, not just UI. Confirm no stale job resumed; any in-flight DNS/cancellation exposure remains a blocker to stronger claims.
- Account switch/logout while queued and running; old queue/recent data absent. Repeated status requests, restart, unknown and expired evidence. No live helper dependency.
- Existing messaging, translation, themes, folders, story save, cache and updater regressions. Verify no new permissions or background IPC.
- Resource baseline: python3 scripts/measure-ultgram-local.py, optional --launch, ANDROID_SERIAL selects device. Compare same device/conditions before and after, three samples per condition. CPU percent is Android's sample, package PSS/RSS only; unavailable is null, launch timing is not guaranteed cold start, no independent child attribution. Measure idle, normal use and authorized extractor workload, and report median/range; no device metrics yet.
- Retain exact source/build hashes and signed publisher verification. Do not use debug APK to replace production. After all checks, review one consolidated candidate; do not publish automatically.

## CI and outstanding work
Source/JVM regression checks run on branch pushes; full Android workflow remains explicit manual dispatch after checks pass. Private signing stays manual on reviewed main or established local persistent publisher path. No new APK requested before fast checks. Actual extraction, socket routing, performance and signed upgrade acceptance still require the physical suite. Future SDK/ABI integration is a separate gate, not part of this release.
