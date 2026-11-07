# Heybound fork

Branch `heybound/v22.3.2-active-payload` is upstream tag `flutter_local_notifications-v22.3.2` plus two commits, consumed by the Heybound app through `dependency_overrides` pinned to the branch tip.

The first commit adds `ScheduledNotificationReceiver.ForegroundInterceptor`, a static hook that `onReceive` consults before posting a scheduled notification. When it returns true the notification is not posted; the next occurrence of a repeating notification is still scheduled. The app uses it to show a due notification as an in-app banner while it is in the foreground. The plugin builds its alarm intents explicitly for `ScheduledNotificationReceiver`, so overriding the receiver in the app's manifest cannot intercept them. With no interceptor set, the behaviour is upstream's.

The second commit makes `getActiveNotifications` return the payload on Android, read from an extra that `createNotification` stores for a non-empty payload. An active notification posted without a payload reports `payload` as null. The app matches stale notifications on it.

To upgrade: branch from the new upstream tag, cherry-pick these commits, check that `onReceive` still deserializes `NotificationDetails` and then calls `showNotification` and `scheduleNextNotification`, and that every post still goes through `createNotification`, push, and bump the sha in the app's `pubspec.yaml`.
