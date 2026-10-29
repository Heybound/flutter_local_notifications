package com.dexterous.flutterlocalnotifications;

import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.Keep;
import androidx.core.app.NotificationManagerCompat;

import com.dexterous.flutterlocalnotifications.models.NotificationDetails;
import com.dexterous.flutterlocalnotifications.utils.StringUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;

/** Created by michaelbui on 24/3/18. */
@Keep
public class ScheduledNotificationReceiver extends BroadcastReceiver {

  private static final String TAG = "ScheduledNotifReceiver";

  /**
   * Heybound fork: lets the app take over a due notification instead of posting it, e.g. to show it
   * in-app while in the foreground. The plugin addresses its alarms to this class explicitly, so the
   * app cannot intercept them any other way.
   */
  public interface ForegroundInterceptor {
    /** Returns true when the app handles the notification itself, so it is not posted. */
    boolean intercept(Context context, NotificationDetails notificationDetails);
  }

  private static volatile ForegroundInterceptor foregroundInterceptor;

  public static void setForegroundInterceptor(ForegroundInterceptor interceptor) {
    foregroundInterceptor = interceptor;
  }

  /** Posts the notification as the receiver would, for an interceptor that fails to handle it. */
  public static void postNotification(Context context, NotificationDetails notificationDetails) {
    FlutterLocalNotificationsPlugin.showNotification(context, notificationDetails);
  }

  @Override
  @SuppressWarnings("deprecation")
  public void onReceive(final Context context, Intent intent) {
    String notificationDetailsJson =
        intent.getStringExtra(FlutterLocalNotificationsPlugin.NOTIFICATION_DETAILS);
    if (StringUtils.isNullOrEmpty(notificationDetailsJson)) {
      // This logic is needed for apps that used the plugin prior to 0.3.4

      Notification notification;
      int notificationId = intent.getIntExtra("notification_id", 0);

      if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        notification = intent.getParcelableExtra("notification", Notification.class);
      } else {
        notification = intent.getParcelableExtra("notification");
      }

      if (notification == null) {
        // This means the notification is corrupt
        FlutterLocalNotificationsPlugin.removeNotificationFromCache(context, notificationId);
        Log.e(TAG, "Failed to parse a notification from  Intent. ID: " + notificationId);
        return;
      }

      notification.when = System.currentTimeMillis();
      NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
      notificationManager.notify(notificationId, notification);
      boolean repeat = intent.getBooleanExtra("repeat", false);
      if (!repeat) {
        FlutterLocalNotificationsPlugin.removeNotificationFromCache(context, notificationId);
      }
    } else {
      Gson gson = FlutterLocalNotificationsPlugin.buildGson();
      Type type = new TypeToken<NotificationDetails>() {}.getType();
      NotificationDetails notificationDetails = gson.fromJson(notificationDetailsJson, type);

      ForegroundInterceptor interceptor = foregroundInterceptor;
      if (interceptor == null || !interceptor.intercept(context, notificationDetails)) {
        FlutterLocalNotificationsPlugin.showNotification(context, notificationDetails);
      }
      // Runs even when intercepted: it schedules a repeat's next occurrence and clears a one-off
      // from the plugin's pending cache.
      FlutterLocalNotificationsPlugin.scheduleNextNotification(context, notificationDetails);
    }
  }
}
