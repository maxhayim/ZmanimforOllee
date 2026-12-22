<p align="center">
  <img src="docs/assets/logo.png" alt="Zmanim for Ollee Logo" width="200"/>
</p>

<p align="center">
  <a href="https://github.com/olleewatch/forge_emulator">
    <img src="https://img.shields.io/badge/Ollee%20Watch-Forge-blueviolet" alt="Ollee Watch Forge">
  </a>
  <a href="https://kotlinlang.org/">
    <img src="https://img.shields.io/badge/Kotlin-Android-blue" alt="Kotlin">
  </a>
  <a href="https://opensource.org/licenses/MIT">
    <img src="https://img.shields.io/badge/License-MIT-green" alt="License">
  </a>
  <img src="https://img.shields.io/badge/status-early%20WIP-orange" alt="Status">
</p>

# 🕯️ Zmanim for Ollee

**Website:** [maxhayim.github.io/ZmanimforOllee](https://maxhayim.github.io/ZmanimforOllee/) · [Español](https://maxhayim.github.io/ZmanimforOllee/es/) · [עברית](https://maxhayim.github.io/ZmanimforOllee/he/) · [ייִדיש](https://maxhayim.github.io/ZmanimforOllee/yi/)

**Zmanim for Ollee** pushes halachic times (zmanim) to an [**Ollee Watch**](https://www.olleewatch.com/) — candle lighting, Havdalah, and daily tefillah times — as a custom watchface, built on the official **[Ollee Watch Forge](https://github.com/olleewatch/forge_emulator)** SDK.

Ollee Watch Forge lets you write custom watchfaces in plain JavaScript and talk to the
watch over a documented BLE GATT service — no more reverse engineering required. It's now
**Beta 2**: on-watch deployment and submitting to the **Forge App Store** both work (see
[Status](#status) and [`docs/app-store-listing.md`](docs/app-store-listing.md) for the
submission itself, which needs a real Ollee Watch account and is a manual, one-time step).
Earlier design work in this repo leaned on the community protocol
reverse-engineered by [FreeOllee](https://github.com/Arthur86000/FreeOllee) (Arthur86000) and
[FreeOllee-Faces / Super FreeOllee](https://github.com/kenblizzardcaron/FreeOllee-Faces)
(kenblizzardcaron); that effort is credited in Acknowledgments but is no longer the
dependency now that an official SDK exists.

Zmanim are computed from the [Hebcal](https://www.hebcal.com/) REST APIs.
No scraping, no shared credentials.

---

## What this does

- Pulls daily zmanim from the **Hebcal Zmanim API** (`hebcal.com/zmanim`) for your GPS location.
- Pulls candle lighting / Havdalah times (weekly Shabbat **and** Yom Tov) from the **Hebcal Calendar API** (`hebcal.com/hebcal`).
- A phone-side app computes the next zman and writes a short message to the watch over Forge's
  BLE GATT service; the [`watchface/zmanim.js`](watchface/zmanim.js) Forge face just displays
  whatever time it receives (digits, colon, and AM/PM indicator) and chimes.
- Candle lighting / Havdalah messages are flagged **urgent** and get three beeps instead of
  one — the one reminder you can't just check your phone for once Shabbat starts.
- The watchface keeps listening for messages in the background (`Ollee.subscribe(E_BLE_RX)`),
  so an urgent alert still buzzes your wrist even while another face is on screen.

Two pieces, split the way Forge intends: the **watchface** (`watchface/zmanim.js`) is a thin,
dumb display — it has no network access and does no zmanim math of its own, by design (Forge
scripts can't reach the network). The **phone app** (`app/`, Android/Kotlin) does all the Hebcal
computation and scheduling, and just writes short strings to the watch. It runs as a foreground
service: it finds the already-paired Ollee watch, connects over BLE, polls Hebcal every 5
minutes, and writes a message only when the next zman actually changes.

---

## Screenshots

### App Screenshots

From the debug build running on a real Android phone (not paired with a watch yet):

| Stopped | Running |
|:---:|:---:|
| <img src="docs/assets/screenshots/app/home.png" width="220" alt="App showing the stopped state, with a Start button"> | <img src="docs/assets/screenshots/app/running.png" width="220" alt="App showing the running state, with a Stop button, after starting the foreground service"> |

Starting the service here is what first caught a real threading bug: `ZmanimForegroundService`
was calling back into `MainActivity`'s UI from its background poll thread instead of the main
thread, which crashed on a real device immediately (never surfaced by unit tests alone). Fixed
by posting that callback through a main-thread `Handler`.

### Watch Screenshots

From the [Forge emulator](https://github.com/olleewatch/forge_emulator) (Beta 2; still no real
watch to screenshot against):

| Idle (no message received) | Routine update | Urgent alert |
|:---:|:---:|:---:|
| <img src="docs/assets/screenshots/watch/idle.png" width="220" alt="Watch showing the idle 'zman' fallback text, illustrating why letters are a bad idea on this display"> | <img src="docs/assets/screenshots/watch/routine-update.png" width="220" alt="Watch showing a routine zman time update, 6:53 with the colon lit and no PM indicator"> | <img src="docs/assets/screenshots/watch/urgent-alert.png" width="220" alt="Watch showing an urgent candle-lighting alert, 6:08 PM, with the LAP indicator lit"> |

The idle screenshot is a good illustration of design-notes.md's "prefer digits over letters"
point: the fallback text `'zman  '` is genuinely hard to read on the 7-segment display, while
the time-formatted updates (routine and urgent) are clear. Those two also show the watch's own
colon and PM indicators lighting correctly — a Beta 2 display API that replaced an earlier
workaround of packing a `:` character and `P`/`A` suffix into the text itself (which didn't
render on Beta 1). The urgent screenshot also shows the `LAP` indicator lighting up, both driven
by `watchface/zmanim.js`'s beep-chain.

---

## Status

🚧 Early WIP.

- [x] Forge watchface script (`watchface/zmanim.js`) — receives a time + urgent flag over BLE,
      displays it (digits, colon, AM/PM), chimes. Runs today in the
      [Forge emulator](https://github.com/olleewatch/forge_emulator).
- [x] Phone app (`app/`) — Hebcal polling, next-zman scheduling, Shabbat/Yom Tov freeze mode, BLE
      writes to the watch over Forge's GATT service. Builds and unit tests pass
      (`./gradlew assembleDebug test`); also run on a real Android phone (not yet against a real
      watch — see below).
- [x] On-watch deployment — unblocked now that Forge **Beta 2** is out (Beta 1 was
      emulator-only); not yet tried against a real watch, since that needs the Ollee Watch app
      and a physical Forge slot.
- [ ] Submit to the **Forge App Store** — listing text is drafted in
      [`docs/app-store-listing.md`](docs/app-store-listing.md); actually submitting needs signing
      in with an Ollee Watch account, so that step is still manual.
- [ ] Multiple halachic opinions (currently GRA only), manual settings UI for location/candle
      minutes (currently SharedPreferences only, no screen for them yet).

Design notes so far live in [`docs/design-notes.md`](docs/design-notes.md).

---

## Watchface

[`watchface/zmanim.js`](watchface/zmanim.js) is a Forge watchface: a single self-contained
JavaScript file, no phone-app code baked in. Test it by cloning
[olleewatch/forge_emulator](https://github.com/olleewatch/forge_emulator) (Beta 2 or later),
opening `index.html`, and using **Load file** to load `zmanim.js`. Submitting it to the Forge
App Store is covered separately in
[`docs/app-store-listing.md`](docs/app-store-listing.md).

**BLE message protocol** (phone → watch, over Forge's BLE service
`C6FB0001-A37D-40AC-89BE-887D25E1F5B3`, write to RX `C6FB0002-...`):

- Byte 0: `'1'` for an urgent alert (candle lighting / Havdalah), `'0'` for a routine update.
- Byte 1: `'1'` if the time is PM, `'0'` if AM.
- Bytes 2-5: zero-padded 12-hour `HHMM` digits, e.g. `"0653"` for 6:53.

No colon or letter suffix travels in the text — the watch lights its own colon and PM segments
(`Ollee.drawColon`, `Ollee.drawPM`), a Beta 2 display API. The watch display is a 7-segment LCD,
not pixels — stick to characters that render cleanly on it (digits render reliably; letters are
hit-or-miss, see
[`docs/concepts/display.md`](https://github.com/olleewatch/forge_emulator/blob/main/docs/concepts/display.md)
in the Forge repo), which is why this protocol sends digits and flags rather than formatted text.

---

## Phone app

`app/` is a plain Android/Kotlin app (no third-party dependencies — platform BLE, location,
and HTTP APIs, `org.json` for parsing). `ZmanimForegroundService` does the real work:

1. Finds the already-paired Ollee watch (by name, among bonded Bluetooth devices — pairing
   itself still happens in Android's Bluetooth settings) and holds a BLE GATT connection to it.
2. Every 5 minutes, fetches today's zmanim and any Shabbat/Yom Tov candle-lighting/Havdalah
   windows from Hebcal, and figures out the next one up (`ZmanSchedule`, pure logic, unit tested).
3. Writes a message to the watch only when that next zman actually changes — not every poll.
4. On crossing into a Shabbat/Yom Tov window, sends one urgent message and then **freezes**
   (no more Hebcal polling, no more BLE writes) until Havdalah — see design-notes.md's
   "Shabbat / Yom Tov mode".

Build it with `./gradlew assembleDebug`, run tests with `./gradlew test`.

### Configuration

Currently via `SharedPreferences` only (`Prefs.kt`) — no settings screen yet:

- **Location** — a manual lat/lon override if set, otherwise the platform `LocationManager`'s
  last known fix (no Google Play Services dependency, same as Super FreeOllee's
  GrapheneOS-friendly approach). Hebcal needs `latitude`/`longitude` (not `lat`/`lon`) and a
  `tzid` — the app sends the device's current timezone.
- **Candle-lighting minutes** — minutes before sunset, default 18 (Hebcal's `b=` param).
- Halachic opinion is currently fixed to GRA; MGA/Baal HaTanya (which Hebcal returns in the
  same response) are a documented open question in design-notes.md, not yet exposed.

---

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

---

## Contributing

Pull requests are welcome. Open an issue first to discuss ideas or report bugs — see
[CONTRIBUTING.md](CONTRIBUTING.md).

---

## Acknowledgments

* [Hebcal](https://www.hebcal.com/) — Jewish calendar and zmanim data
* [Ollee Watch Forge](https://github.com/olleewatch/forge_emulator) — the official watchface SDK this project is built on
* [FreeOllee](https://github.com/Arthur86000/FreeOllee) — original Ollee BLE protocol reverse engineering (historical reference, no longer a dependency)
* [FreeOllee-Faces / Super FreeOllee](https://github.com/kenblizzardcaron/FreeOllee-Faces) — full protocol
  documentation and reference implementation (historical reference, no longer a dependency)
