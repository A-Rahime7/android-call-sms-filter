package com.example.homework;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;

public class SmsReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(action)) return;


        context.stopService(new Intent(context, MyService.class));

        SmsMessage[] messages =
                Telephony.Sms.Intents.getMessagesFromIntent(intent);

        if (messages == null || messages.length == 0) return;

        String sender = messages[0].getDisplayOriginatingAddress();
        if (sender == null) return;
        sender = sender.trim();
        if (sender.isEmpty()) return;

        if (FileHelper.shouldAllow(context, sender)) {
            return;
        }

        boolean isBlacklisted = FileHelper.containsNumber(
                context,
                FileHelper.getBlacklistFile(),
                sender
        );

        String message = isBlacklisted
                ? "SMS blocked (blacklist)"
                : "SMS blocked (not on whitelist)";

        Intent serviceIntent = new Intent(context, MyService.class);
        serviceIntent.setAction(MyService.ACTION_START_ALERT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }

        abortBroadcast();
        NotificationHelper.showNotification(
                context,
                "SMS Alert",
                message
        );
    }
}
