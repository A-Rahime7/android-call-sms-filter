package com.example.homework;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;

import androidx.annotation.RequiresPermission;

public class CallReceiver extends BroadcastReceiver {

    @RequiresPermission(Manifest.permission.ANSWER_PHONE_CALLS)
    @Override
    public void onReceive(Context context, Intent intent) {

        String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);

        if (!TelephonyManager.EXTRA_STATE_RINGING.equals(state)) return;

        String incomingNumber =
                intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);

        if (incomingNumber == null || incomingNumber.isEmpty()) return;

        if (FileHelper.shouldAllow(context, incomingNumber)) {
            return;
        }

        boolean isBlacklisted = FileHelper.containsNumber(
                context,
                FileHelper.getBlacklistFile(),
                incomingNumber
        );

        String message = isBlacklisted
                ? "Call blocked (blacklist)"
                : "Call blocked (not on whitelist)";

        NotificationHelper.showNotification(
                context,
                "Call Alert",
                message
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            TelecomManager telecomManager =
                    (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);

            if (telecomManager != null) {
                telecomManager.endCall();
            }
        }
    }
}
