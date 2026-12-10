# Defesaço WebService

JSON REST API used by the Android Java app. Stores real submitted match records in `matches.json`.

## Run locally

Install Node.js 18 or newer, then from this folder run:

```sh
node server.js
```

Keep the server running while using the app in an Android Studio emulator. In a second Android Studio Terminal tab, run this PowerShell command to forward the emulator's localhost port to the computer:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000
```

The app then calls `http://127.0.0.1:3000/api/matches`. Repeat the `adb reverse` command after every emulator restart.

For a physical Android device, change `BASE_URL` in `MatchApi.java` to `http://YOUR_COMPUTER_LAN_IP:3000/api/matches`; connect both devices to the same network. Use an HTTPS host for an internet deployment and disable cleartext traffic in the manifest.

## API

- `POST /api/matches` accepts `{ "player": "Lia", "date": "2026-12-10T15:00:00Z", "score": 95, "durationSeconds": 30, "newRecord": true }` and persists it.
- `GET /api/matches` returns persisted results, newest first. The app derives the latest ten and top ten views from this response.

The endpoint uses JSON over HTTP for local development. The Android app keeps the personal best in SharedPreferences and continues playing if the server is unavailable.
