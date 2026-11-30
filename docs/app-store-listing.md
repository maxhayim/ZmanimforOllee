# Forge App Store listing (draft)

Submitting is a manual step only you can do - it needs your own Ollee Watch
account and happens in the emulator's **Upload > Submit to App Store** tab
(the emulator must be served over HTTP, not opened as a file). This doc is
the listing text pre-written so that step is just copy/paste. See
[forge_emulator's publishing guide](https://github.com/olleewatch/forge_emulator/blob/main/docs/guides/publishing.md)
for the full process and what reviewers check.

## Before submitting

1. `cd` into a local clone of [`olleewatch/forge_emulator`](https://github.com/olleewatch/forge_emulator)
   (Beta 2 or later) and serve it: `python -m http.server 8000`, then open
   http://localhost:8000/.
2. **Load file** → `watchface/zmanim.js` from this repo.
3. **Run**, check the size bar is under 8158 bytes (it's currently well under
   - see the comment at the top of `zmanim.js` for the wire protocol).
4. Press **M** a few times to confirm `enter()` redraws cleanly, and watch
   the log for `Uncaught error, face would be disabled on watch`.
5. If you have Beta 2 on a real watch, upload it there first (**Upload**,
   sign in, then **Settings > Forge Apps** in the Ollee Watch app) and
   confirm it still looks right on real hardware, not just the emulator.
6. Click **Upload** → **Submit to App Store** tab, sign in, and fill in the
   fields below.

## Listing fields

| Field | Value |
| --- | --- |
| App name | `Zmanim for Ollee` (17 characters, plain ASCII) |
| Version | `1.0` (first submission) |
| Developer name | `maxhayim` *(change if you'd rather show something else)* |
| Contact email | *(fill in - private, Ollee only emails you here about this submission)* |
| Category | `Daily` |
| Tags | `zmanim, shabbat, jewish, halacha, prayer` |
| Icon | `docs/assets/app-icon.png` (512x512 PNG, 21.7 KB) |

### Summary (120 characters max)

```
Jewish prayer times (zmanim) and Shabbat/Havdalah alerts, pushed from your phone to your Ollee Watch.
```

### Description (2000 characters max)

```
Shows the next Jewish prayer time (zman) on your watch, computed from your
location by a companion phone app and pushed over Bluetooth. Candle
lighting and Havdalah get an urgent alert you can't miss.

Buttons:
- A: acknowledge an urgent alert (clears the LAP indicator). Doesn't stop
  the countdown to the next zman - just quiets the "look at your wrist"
  signal once you've seen it.
- L: not used in this version.

Display:
- The main digits show the next zman's time, e.g. "6:53" with the colon lit
  and the PM indicator lit for afternoon/evening times, off for morning
  ones. Before the first message arrives (or if the phone hasn't connected
  yet), it shows "zman" as a placeholder.
- LAP lights up on an urgent alert (candle lighting or Havdalah) and stays
  lit until you press A.

Other behavior:
- A routine update beeps once; an urgent alert beeps three times, since
  candle lighting is the one reminder you can't just check your phone for
  once Shabbat starts.
- The face keeps listening for updates in the background, so an alert still
  buzzes your wrist even while another face is on screen.
- The phone app (open source, linked in the watch face's source comments)
  does all the Hebcal computation: it polls hebcal.com for the day's zmanim
  and any Shabbat/Yom Tov candle-lighting/Havdalah window, and only writes
  to the watch when the next zman actually changes. During Shabbat/Yom Tov
  itself it sends one alert at candle lighting and then goes quiet - no
  further polling or Bluetooth writes - until Havdalah.
```

## After submitting

Review takes about a week. Check **Upload > Submit to App Store > My
submissions** for status, or wait for Ollee's email to the contact address
above. If changes are requested, fix `watchface/zmanim.js`, bump the version
(`1.1`, etc.), and resubmit from the same dialog - see the publishing guide's
"Review" table for what each status means.
