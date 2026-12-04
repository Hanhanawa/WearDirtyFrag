package cc.star0.wear.dirtyfrag;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver implements IReporter {
    private static final String TAG = "dfroot";
    private static final String PREFS = "dfroot";
    private static final String PREF_AUTORUN = "autorun";
    private static final String PREF_AUTORUN_LEGACY = "autorun_expert_hint";
    private static final String PREF_AUTO_SOFT_REBOOT = "auto_soft_reboot";
    private static final String PREF_SOFT_REBOOT = "soft_reboot";
    private static final String PREF_BOOT_AUTORUN_SUCCESS = "boot_autorun_success";
    private static final String PREF_BOOT_AUTORUN_COUNT = "boot_autorun_boot_count";

    private Context logContext;

    @Override
    public void report(String msg) {
        Log.i(TAG, msg.trim());
        if (logContext != null) RunLog.append(logContext, msg);
        if (msg.contains("ksud start: SUCCESS")) markBootAutorunSuccess();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (RootState.hooked()) {
            Log.i(TAG, "boot: /dev/df present, "
                    + (RootState.suPresent() ? "su present - already rooted this boot"
                                             : "no su appeared - hooked this boot without root")
                    + "; skipping, the hook cannot run twice in one boot");
            return;
        }
        Log.i(TAG, "boot: " + intent.getAction());
        final Context deCtx = context.createDeviceProtectedStorageContext();
        logContext = deCtx;
        resetBootAutorunStatus(deCtx);
        android.content.SharedPreferences bootPrefs =
                deCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean autorun = bootPrefs.contains(PREF_AUTORUN)
                ? bootPrefs.getBoolean(PREF_AUTORUN, false)
                : bootPrefs.getBoolean(PREF_AUTORUN_LEGACY, false);
        if (!autorun) {
            Log.i(TAG, "boot: autorun off - skipped");
            return;
        }
        boolean autoSoftReboot = bootPrefs.getBoolean(PREF_AUTO_SOFT_REBOOT, false);
        deCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(PREF_SOFT_REBOOT, autoSoftReboot).apply();
        if (!RunLog.beginRun(deCtx)) {
            Log.e(TAG, "boot: unable to rotate run logs; autorun skipped");
            return;
        }
        RunLog.append(deCtx, "=== boot autorun ===");

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "dfroot:boot");
        wl.acquire();
        new Thread(() -> {
            boolean ok = false;
            try {
                int rc = ExploitRunner.run(deCtx, this);
                Log.i(TAG, "boot: exploit rc=" + rc);
                ok = rc == 0;
                if (ok) markBootAutorunSuccess();
            } catch (Exception e) {
                Log.e(TAG, "boot: exploit exception", e);
            } finally {
                wl.release();
            }
            if (!ok) {
                Log.i(TAG, "boot: failed - disabling autorun interlock");
                context.getPackageManager().setComponentEnabledSetting(
                        new ComponentName(context, BootReceiver.class),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP);
            }
        }, "dfroot-boot").start();
    }

    private static int bootCount(Context context) {
        try {
            return Settings.Global.getInt(
                    context.getContentResolver(), Settings.Global.BOOT_COUNT);
        } catch (Exception e) {
            return -1;
        }
    }

    private void resetBootAutorunStatus(Context context) {
        android.content.SharedPreferences.Editor edit =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PREF_BOOT_AUTORUN_SUCCESS, false);
        int count = bootCount(context);
        if (count >= 0) {
            edit.putInt(PREF_BOOT_AUTORUN_COUNT, count);
        } else {
            edit.remove(PREF_BOOT_AUTORUN_COUNT);
        }
        edit.commit();
    }

    private void markBootAutorunSuccess() {
        if (logContext == null) return;
        android.content.SharedPreferences.Editor edit =
                logContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PREF_BOOT_AUTORUN_SUCCESS, true);
        int count = bootCount(logContext);
        if (count >= 0) edit.putInt(PREF_BOOT_AUTORUN_COUNT, count);
        else edit.remove(PREF_BOOT_AUTORUN_COUNT);
        edit.commit();
    }
}
