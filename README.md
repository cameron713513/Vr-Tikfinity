# VR Live Chaos

A starter Android/Meta Quest companion app plus a local WebSocket event bridge.

## What works in this starter
- Android app connects to a bridge over WebSocket and displays incoming actions.
- Node bridge maps gift names to configurable actions.
- Send test events with HTTP to verify the flow.
- GitHub Actions builds a debug APK and publishes it as a workflow artifact.

## Important integration limits
TikTok does not provide a universal public LIVE gift API for arbitrary apps. The bridge includes a provider adapter seam; connect a compliant TikTok LIVE event provider and pass normalized gift events to `POST /event`.
The Quest APK receives actions, but it does not inject input into Gorilla Tag. Actual in-game effects require a compatible, permitted game-side mod/adapter. Do not use this to disrupt public lobbies or bypass anti-cheat. Start with private lobbies and actions everyone has agreed to.

## Run the bridge
Requires Node.js 20+.

```bash
cd bridge
npm install
npm start
```

Default WebSocket: `ws://YOUR_COMPUTER_LAN_IP:8787`
HTTP event endpoint: `http://YOUR_COMPUTER_LAN_IP:8787/event`

Edit `bridge/mappings.json` to map gift names to actions. Example:

```json
{
  "Rose": "push",
  "Finger Heart": "respawn",
  "TikTok": "freeze"
}
```

Test:
```bash
curl -X POST http://localhost:8787/event \
  -H "Content-Type: application/json" \
  -d '{"gift":"Rose","user":"viewer123","count":1}'
```

## Android / Quest
Open the `android` folder in Android Studio and build the app, or use the GitHub Actions workflow. In the app, enter the bridge computer's LAN IP and port `8787`, then tap Connect. The headset and computer must be on the same network. This is a standard Android companion app, not an immersive Unity overlay.

## Build APK on GitHub
1. Create an empty GitHub repository.
2. Upload the contents of this ZIP to the repository root.
3. Open **Actions** and run **Build Quest APK**, or push to `main`.
4. Download `vr-live-chaos-debug-apk` from the workflow run's Artifacts section.

The artifact is a debug APK for testing/sideloading. A release APK should be signed with your own private keystore; never upload that keystore to a public repository.
