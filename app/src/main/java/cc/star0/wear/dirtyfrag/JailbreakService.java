package cc.star0.wear.dirtyfrag;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.PowerManager;
import android.util.Log;

public class JailbreakService extends Service implements IReporter {
    private static final String TAG = "dfroot";
    private static final String PREFS = "dfroot";
    private static final String PREF_SOFT_REBOOT = "soft_reboot";
    private static final String PREF_LAST_RUN_SUCCESS = "last_run_success";

    public static final String EXTRA_REPLY = "reply";
    public static final String EXTRA_AUTO_REBOOT = "auto_reboot";
    public static final int MSG_LOG = 1;
    public static final int MSG_DONE = 2;

    private Messenger reply;
    private PowerManager.WakeLock wakeLock;
    private String lastFailReason = null;
    private Context deCtx;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        reply = intent.getParcelableExtra(EXTRA_REPLY, Messenger.class);
        boolean autoReboot = intent.getBooleanExtra(EXTRA_AUTO_REBOOT, false);
        String suManager = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("su_manager", null);
        deCtx = createDeviceProtectedStorageContext();
        android.content.SharedPreferences.Editor de =
                deCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        de.putString("su_manager", suManager == null ? "" : suManager)
                .putBoolean(PREF_SOFT_REBOOT, autoReboot)
                .apply();
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(PREF_LAST_RUN_SUCCESS, false)
                .apply();

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "dfroot:jailbreak");
        wakeLock.acquire(5 * 60 * 1000L);
        Log.i(TAG, "jailbreak: run starting");

        new Thread(this::run).start();
        return START_NOT_STICKY;
    }

    private void run() {
        int rc = 2;
        try {
            rc = ExploitRunner.run(deCtx, this);
            Log.i(TAG, "jailbreak: exploit rc=" + rc);
            if (rc != 0) {
                String why = lastFailReason != null ? lastFailReason
                        : rc == 1 ? "ksud nonzero exit"
                        : rc == 2 ? "check logcat & dmesg"
                        : "failed to patch files";
                report("\n=== exploit failed: " + why + " ===\n");
            }
            getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(PREF_LAST_RUN_SUCCESS, rc == 0)
                    .apply();
        } catch (Exception e) {
            Log.e(TAG, "exploit exception", e);
            report("\nexception: " + e + "\n");
        } finally {
            Log.i(TAG, "jailbreak: run done rc=" + rc);
            send(Message.obtain(null, MSG_DONE, rc, 0));
            if (wakeLock != null) wakeLock.release();
            stopSelf();
        }
    }

    @Override
    public void report(String msg) {
        Log.i(TAG, msg.trim());
        RunLog.append(this, msg);
        int err = msg.indexOf("ERROR - ");
        if (err >= 0) {
            lastFailReason = msg.substring(err + 8).trim();
        }
        Message m = Message.obtain(null, MSG_LOG);
        m.getData().putString("log", msg);
        send(m);
    }

    private void send(Message m) {
        if (reply == null) return;
        try {
            reply.send(m);
        } catch (Exception e) {
            Log.e(TAG, "reply to UI failed", e);
        }
    }
}
