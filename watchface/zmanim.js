// Zmanim for Ollee: a thin Forge display face. All the real work - Hebcal
// polling, next-zman scheduling, Shabbat/Yom Tov mode - happens in the
// phone app; this script has no network access (Forge scripts can't reach
// one) and does no zmanim math of its own. It just shows whatever time it's
// sent over BLE, and chimes.
//
// Message format written to RX (see forge_emulator's examples/bleEcho.js for
// the BLE service/characteristic UUIDs):
//   byte 0: '1' for an urgent alert (candle lighting / Havdalah), '0' for a
//           routine update (next zman).
//   byte 1: '1' if the time is PM, '0' if AM - drives Ollee.drawPM so the
//           watch's own AM/PM segment lights up correctly.
//   byte 2-5: zero-padded 12-hour "HHMM" digits, e.g. "0653" for 6:53.
//           No colon or letter suffix in the text itself - Ollee.drawColon
//           lights the watch's real colon segment instead (see
//           forge_emulator's docs/concepts/display.md "Showing the time"),
//           which wasn't available before Forge Beta 2 and is why earlier
//           versions of this face packed the colon/suffix into the text.
//
// Background subscription (Ollee.subscribe(E_BLE_RX) in init()) means a
// message still updates the display and chimes even while another face is
// on screen - the same pattern as forge_emulator's examples/bleInbox.js.
// An urgent alert gets three beeps instead of one, since candle lighting is
// the one reminder you can't just check your phone for once Shabbat starts
// (see forge_emulator's examples/chime.js for the beep-chain pattern this
// borrows).

var lastDigits = '';
var lastPm = false;
var urgent = false;
var beepsLeft = 0;

const subscribe = E_A_SHORT;

function show() {
  Ollee.drawMain(lastDigits || 'zman  ');
  Ollee.drawColon(!!lastDigits);
  Ollee.drawPM(!!lastDigits && lastPm);
  Ollee.drawLap(urgent);
}

function ring() {
  Ollee.beep();
  if (--beepsLeft > 0) Ollee.setTimeout(ring, 400);
}

// Runs at upload and every boot, so messages are received before the face
// has ever been opened.
function init() {
  Ollee.subscribe(E_BLE_RX);
}

function enter() {
  Ollee.clear();
  show();
}

// Runs for every message, on screen or not (background-subscribed above).
function ble_rx(data) {
  urgent = data.charAt(0) === '1';
  lastPm = data.charAt(1) === '1';
  lastDigits = data.slice(2);
  if (Ollee.active()) show();
  beepsLeft = urgent ? 3 : 1;
  ring();
}

// A: acknowledge an urgent alert (clears the LAP indicator).
function a_short() {
  urgent = false;
  show();
}
