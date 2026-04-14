package com.smishguard.app.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import com.smishguard.app.services.SmsAnalysisService;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) return;
        Bundle b = intent.getExtras();
        if (b == null) return;
        Object[] pdus = (Object[]) b.get("pdus");
        String format = b.getString("format");
        if (pdus == null) return;

        StringBuilder msg = new StringBuilder();
        String sender = null;
        for (Object pdu : pdus) {
            SmsMessage sms = format != null
                    ? SmsMessage.createFromPdu((byte[]) pdu, format)
                    : SmsMessage.createFromPdu((byte[]) pdu);
            if (sms != null) {
                if (sender == null) sender = sms.getDisplayOriginatingAddress();
                msg.append(sms.getDisplayMessageBody());
            }
        }
        if (sender != null && msg.length() > 0) {
            Intent si = new Intent(ctx, SmsAnalysisService.class);
            si.putExtra(SmsAnalysisService.EXTRA_SENDER, sender);
            si.putExtra(SmsAnalysisService.EXTRA_MESSAGE, msg.toString());
            ctx.startService(si);
        }
    }
}
