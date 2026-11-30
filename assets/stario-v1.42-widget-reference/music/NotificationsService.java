package com.stario.launcher;

import android.content.Intent;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import java.util.HashMap;

/* loaded from: classes.dex */
public class NotificationsService extends NotificationListenerService {
    public static final String NOTIFICATIONS_EVENT = "com.stario.launcher.NOTIFICATIONS_LISTENER_EVENT";
    public static final String UPDATE_NOTIFICATIONS = "com.stario.launcher.UPDATE_NOTIFICATIONS";
    private static NotificationsService instance;

    public static NotificationsService getInstance() {
        return instance;
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationPosted(StatusBarNotification statusBarNotification) {
        try {
            Intent intent = new Intent();
            intent.setAction(UPDATE_NOTIFICATIONS);
            int i = 0;
            for (StatusBarNotification statusBarNotification2 : getActiveNotifications()) {
                if (statusBarNotification2.getPackageName().equals(statusBarNotification.getPackageName()) && (statusBarNotification2.getNotification().flags & 512) != 512) {
                    i++;
                }
            }
            intent.putExtra("activeNotification", statusBarNotification.getPackageName());
            intent.putExtra("count", i);
            sendBroadcast(intent);
        } catch (Exception e) {
            Log.e("NotificationsService", "onNotificationRemoved: ", e);
        }
        super.onNotificationPosted(statusBarNotification);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRemoved(StatusBarNotification statusBarNotification) {
        try {
            Intent intent = new Intent();
            intent.setAction(UPDATE_NOTIFICATIONS);
            int i = 0;
            for (StatusBarNotification statusBarNotification2 : getActiveNotifications()) {
                if (statusBarNotification2.getPackageName().equals(statusBarNotification.getPackageName()) && (statusBarNotification2.getNotification().flags & 512) != 512) {
                    i++;
                }
            }
            intent.putExtra("activeNotification", statusBarNotification.getPackageName());
            intent.putExtra("count", i);
            sendBroadcast(intent);
        } catch (Exception e) {
            Log.e("NotificationsService", "onNotificationRemoved: ", e);
        }
        super.onNotificationRemoved(statusBarNotification);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onListenerConnected() {
        instance = this;
        try {
            Intent intent = new Intent();
            intent.setAction(NOTIFICATIONS_EVENT);
            intent.putExtra("activeNotifications", convertToNotificationLists(getActiveNotifications()));
            sendBroadcast(intent);
        } catch (Exception e) {
            Log.e("NotificationsService", e.getMessage());
        }
        super.onListenerConnected();
    }

    public static HashMap<String, Integer> convertToNotificationLists(StatusBarNotification[] statusBarNotificationArr) {
        HashMap<String, Integer> hashMap = new HashMap<>();
        if (statusBarNotificationArr != null) {
            for (StatusBarNotification statusBarNotification : statusBarNotificationArr) {
                String packageName = statusBarNotification.getPackageName();
                if ((statusBarNotification.getNotification().flags & 512) != 512) {
                    hashMap.put(packageName, Integer.valueOf(hashMap.containsKey(packageName) ? 1 + hashMap.get(packageName).intValue() : 1));
                }
            }
        }
        return hashMap;
    }
}
