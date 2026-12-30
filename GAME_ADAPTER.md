# Game adapter contract

The bridge currently broadcasts normalized `gift_action` messages over WebSocket. A game-side adapter should subscribe and translate only supported actions:

- `push`
- `respawn`
- `freeze`
- `launch`
- `kill` (only in a private/test mode where the game explicitly supports this)

Suggested message:
```json
{"type":"gift_action","gift":"Rose","action":"push","user":"viewer123","count":1}
```

No Gorilla Tag memory editing, input injection, anti-cheat bypass, or public-lobby disruption is included. Implement a game adapter only against a permitted modding interface and test in a private lobby. The exact Gorilla Tag integration depends on the current game version and allowed mod loader/API; this starter intentionally does not pretend that a generic Android app can control the game.
