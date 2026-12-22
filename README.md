# Sidephone Calendar
An offline calendar app for Android phones with small screens, and physical buttons.

Optimized to use on Sidephone SP-01 with all keypad tiles.

## Development Setup
Just clone the project and import it in Android Studio. It depends on standard AndroidX components and RoomDB 3. The proper versions that work together are in `libs.versions.toml`, so Android Studio should download and use them without any extra configuration.

Tested with Android Studio Rabbit 2 | 2026.2.2

### Database Migration Note
If you ever see migration `3.json` disagree with Event.kt, rebuild with --rerun-tasks. Room seems to copy the schema from a cached build step.

## License
This project is licensed under the MIT License - see the [LICENSE](LICENSE.txt) file for details.

Calendar icons created by [Icon home - Flaticon](https://www.flaticon.com/free-icons/calendar).

## TODO
- Sync with Google
- Sync with Proton?

### Google findings

#### Gaps
  1. Time zones. Local events have no time zone, while Google times carry an offset and a timeZone. The simplest fix is to treat local times as the device's zone and convert on import. Travel would then shift times, which is acceptable for most users. The cleaner option is a timeZone column on Event.
  2. Recurrence rules the app can't show. Examples are BYMONTHDAY=1,15, BYSETPOS, RDATE, or several RRULEs. I'd import those as read-only and keep the raw RRULE so the app never overwrites them with a simplified version.
  3. Negative reminders (for example "09:00 on the day" for all-day events, stored as -540). As far as I know, the API only accepts 0–40320 minutes, so these may not round-trip. I'll verify this during the proof of concept.
  4. This would be the app's first network access. It needs the INTERNET permission, which matters since the README calls it an offline calendar. Sync should stay strictly opt-in.

#### Proposed phases
  1. Login proof of concept: AppAuth with PKCE, a sync settings screen showing the browser notice, the refresh token encrypted with Android Keystore, and a fetch of the calendar list. Test it on the SP-01 with Firefox and Brave.
  2. Database changes (migration 3→4): a calendars table; on events, Google ID, etag, calendar ID, a dirty flag and soft-delete markers; on overrides, the Google instance ID.