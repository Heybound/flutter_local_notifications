# Heybound fork

Branch `heybound/v22.3.2` is upstream tag `flutter_local_notifications-v22.3.2` plus one commit, consumed by the Heybound app through `dependency_overrides` pinned to that commit.

The commit adds `ScheduledNotificationReceiver.ForegroundInterceptor`, a static hook that `onReceive` consults before posting a scheduled notification. When it returns true the notification is not posted; the next occurrence of a repeating notification is still scheduled. The app uses it to show a due notification as an in-app banner while it is in the foreground. The plugin builds its alarm intents explicitly for `ScheduledNotificationReceiver`, so overriding the receiver in the app's manifest cannot intercept them. With no interceptor set, the behaviour is upstream's.

To upgrade: branch from the new upstream tag, cherry-pick this commit, check that `onReceive` still deserializes `NotificationDetails` and then calls `showNotification` and `scheduleNextNotification`, push, and bump the sha in the app's `pubspec.yaml`.
