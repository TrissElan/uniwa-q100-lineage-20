package com.q100.screenmode;

import android.content.Context;
import android.graphics.Point;
import android.os.IBinder;
import android.util.Log;
import android.view.Display;

import java.lang.reflect.Method;

public final class DisplayModeHelper {
    private static final String TAG = "Q100ScreenMode";
    private static final int PORTRAIT_WIDTH = 720;
    private static final int PORTRAIT_HEIGHT = 1280;

    private DisplayModeHelper() {
    }

    public static Object getWindowManagerService() throws Exception {
        Class<?> serviceManagerClass = Class.forName("android.os.ServiceManager");
        Method getServiceMethod = serviceManagerClass.getMethod("getService", String.class);
        IBinder binder = (IBinder) getServiceMethod.invoke(null, "window");
        if (binder == null) {
            throw new IllegalStateException("window service binder is null");
        }
        Class<?> stubClass = Class.forName("android.view.IWindowManager$Stub");
        Method asInterfaceMethod = stubClass.getMethod("asInterface", IBinder.class);
        Object wm = asInterfaceMethod.invoke(null, binder);
        if (wm == null) {
            throw new IllegalStateException("IWindowManager proxy is null");
        }
        return wm;
    }

    public static boolean isPortraitScaled() {
        try {
            Object wm = getWindowManagerService();
            Point base = new Point();
            Method getBaseDisplaySize = wm.getClass().getMethod(
                    "getBaseDisplaySize", int.class, Point.class);
            getBaseDisplaySize.invoke(wm, Display.DEFAULT_DISPLAY, base);
            return base.y > base.x;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to query base display size", t);
            return false;
        }
    }

    public static boolean setPortraitScaled(boolean enable) {
        try {
            Object wm = getWindowManagerService();
            if (enable) {
                Method setForced = wm.getClass().getMethod(
                        "setForcedDisplaySize", int.class, int.class, int.class);
                setForced.invoke(wm, Display.DEFAULT_DISPLAY, PORTRAIT_WIDTH, PORTRAIT_HEIGHT);
            } else {
                Method clearForced = wm.getClass().getMethod(
                        "clearForcedDisplaySize", int.class);
                clearForced.invoke(wm, Display.DEFAULT_DISPLAY);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to set portrait scaled mode: " + enable, t);
            return false;
        }
    }

    public static boolean ensureIgnoreOrientationRequest() {
        try {
            Object wm = getWindowManagerService();
            Method setIgnore = wm.getClass().getMethod(
                    "setIgnoreOrientationRequest", int.class, boolean.class);
            setIgnore.invoke(wm, Display.DEFAULT_DISPLAY, true);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to set ignoreOrientationRequest", t);
            return false;
        }
    }

    public static void collapsePanels(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            Object statusBar = ctx.getSystemService("statusbar");
            if (statusBar != null) {
                Method collapsePanels = statusBar.getClass().getMethod("collapsePanels");
                collapsePanels.invoke(statusBar);
            }
        } catch (Throwable ignored) {
        }
    }
}
