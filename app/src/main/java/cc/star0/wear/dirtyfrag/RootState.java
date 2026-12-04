package cc.star0.wear.dirtyfrag;

import java.io.File;

final class RootState {

    static final String HOOK_NODE = "/dev/df";

    enum State {
        NOT_HOOKED,
        ROOTED,
        HOOKED_NO_ROOT
    }

    private static final String[] SU_PATHS = {"/system/bin/su", "/system/xbin/su", "/sbin/su"};

    private RootState() {}

    static boolean suPresent() {
        for (String path : SU_PATHS) {
            if (new File(path).canExecute()) return true;
        }
        return false;
    }

    static boolean hooked() {
        return new File(HOOK_NODE).exists();
    }

    static State state() {
        if (!hooked()) return State.NOT_HOOKED;
        return suPresent() ? State.ROOTED : State.HOOKED_NO_ROOT;
    }
}
