# LibreTV Android TV port

Experimental port of the unchanged upstream LibreTV application for TCL Android TV. Not an official APK.

- Build upstream with `DOCKER_BUILD=1 npm run build`, copy `.next/static` and `public` into standalone output.
- Embed a compatible Android Node runtime (Node 18.18+ required by Next.js 15; prefer a maintained Node 22+ runtime).
- Bind the server exclusively to 127.0.0.1; generate and persist a random local password and proxy secret; retain upstream authentication and SSRF protections.
- Extract assets to app-private writable storage before starting Node. Exclude Linux-only native binaries from Android runtime payload.
- Use a TV-launchable WebView activity with D-pad focus, back navigation and media playback; prevent untrusted external navigation.
- Support arm64-v8a and armeabi-v7a where runtime binaries are available.
- Validate startup, authentication, search with authorized sources, playback, remote navigation, restart and exit on Android before release.

Status: requirements documented; Android implementation and APK build not yet completed. Upstream AGPL obligations apply to distribution.
