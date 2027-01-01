/*
 * Copyright (C) 2026 giftiar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.mcpmate.bridge;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.provider.Settings;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class StopBar {

    public static final String MARK = "MCP 急停开关";

    private static volatile boolean small;

    private static WindowManager wm;
    private static LinearLayout capsule;
    private static TextView label;
    private static TextView btn;
    private static volatile boolean shown;
    private static final Rect RECT = new Rect();
    private static WindowManager.LayoutParams lp;
    private static int hintMoved;

    public static void setSmall(boolean v) {
        small = v;
    }

    public static boolean isSmall() {
        return small;
    }

    public static void refresh(Context c) {
        if (!shown || c == null) {
            return;
        }
        hide();
        show(c);
    }

    public static boolean hitBall(int x, int y) {
        if (!shown) {
            return false;
        }
        synchronized (RECT) {
            return RECT.width() > 0 && RECT.contains(x, y);
        }
    }

    public static String boundsText() {
        synchronized (RECT) {
            if (RECT.width() <= 0) {
                return "";
            }
            return RECT.left + "," + RECT.top + "-"
                    + RECT.right + "," + RECT.bottom;
        }
    }

    static int[] realSize(Context c) {
        int w = 0;
        int h = 0;
        try {
            Display d = ((WindowManager) c.getSystemService(Context.WINDOW_SERVICE))
                    .getDefaultDisplay();
            Point p = new Point();
            d.getRealSize(p);
            w = p.x;
            h = p.y;
        } catch (Throwable ignored) {
        }
        if (w <= 0 || h <= 0) {
            try {
                android.util.DisplayMetrics dm = c.getResources().getDisplayMetrics();
                w = dm.widthPixels;
                h = dm.heightPixels;
            } catch (Throwable ignored) {
            }
        }
        return new int[]{w, h};
    }

    public static boolean canDraw(Context c) {
        try {
            if (Build.VERSION.SDK_INT < 23) {
                return true;
            }
            return Settings.canDrawOverlays(c);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isShown() {
        return shown;
    }

    private static String desc() {
        return MARK + "：用户专用安全按钮。单击立即暂停 AI 操作，再次单击恢复；长按可拖动。"
                + "当前状态=" + (Config.isPaused() ? "已暂停" : "运行中");
    }

    private static void syncRect(WindowManager.LayoutParams p) {
        synchronized (RECT) {
            RECT.set(p.x, p.y, p.x + p.width, p.y + p.height);
        }
    }

    public static synchronized void show(Context ctx) {
        if (shown) {
            return;
        }
        if (!canDraw(ctx)) {
            Log.add("悬浮球未显示：缺少悬浮窗权限");
            return;
        }
        try {
            final Context app = ctx.getApplicationContext();
            wm = (WindowManager) app.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) {
                return;
            }
            Kona.P pal = Kona.cur(app);

            final LinearLayout cap = Kit.hbox(app);
            cap.setPadding(Kit.dp(app, 16), Kit.dp(app, 9),
                    Kit.dp(app, 9), Kit.dp(app, 9));
            Kit.rippleBg(cap, Kit.pill(pal.surfaceLowest, pal.outlineStrong, 1, app),
                    Kit.alphaOf(pal.onSurface, 0.08f));
            Kit.shadow(cap, 6);

            boolean running0 = BridgeService.running;
            boolean paused0 = Config.isPaused();

            TextView lb = Kit.text(app, labelText(running0, paused0), 13f,
                    pal.onSurface, false);
            lb.setSingleLine(true);
            cap.addView(lb, Kit.lp(app, -2, -2, 0, 0, 10, 0));

            TextView bt = Kit.text(app, btnText(running0, paused0), 11.5f,
                    pal.onPrimary, true);
            bt.setSingleLine(true);
            bt.setGravity(Gravity.CENTER);
            bt.setBackground(Kit.pill(pal.primary, 0, 0, app));
            bt.setPadding(Kit.dp(app, 13), Kit.dp(app, 5),
                    Kit.dp(app, 13), Kit.dp(app, 5));
            cap.addView(bt, Kit.lp(app, -2, -2));

            cap.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int w = cap.getMeasuredWidth();
            int h = cap.getMeasuredHeight();

            int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;

            final WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    w, h, type, flags, PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.START;

            int[] sz = realSize(app);
            int defX = Math.max(0, sz[0] - w - Kit.dp(app, 12));
            int defY = Math.max(Kit.dp(app, 70), Math.round(sz[1] * 0.33f));
            int sx = Config.getStopX();
            int sy = Config.getStopY();
            p.x = sx < 0 ? defX : Math.min(sx, Math.max(0, sz[0] - w));
            p.y = sy < 0 ? defY : Math.min(sy, Math.max(0, sz[1] - h));

            final int limitW = Math.max(0, sz[0] - w);
            final int limitH = Math.max(0, sz[1] - h);

            cap.setOnTouchListener(new View.OnTouchListener() {
                float downX;
                float downY;
                int startX;
                int startY;
                boolean dragging;

                public boolean onTouch(View host, MotionEvent e) {
                    int act = e.getActionMasked();
                    if (act == MotionEvent.ACTION_DOWN) {
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = p.x;
                        startY = p.y;
                        dragging = false;
                        return true;
                    }
                    if (act == MotionEvent.ACTION_MOVE) {
                        int dx = (int) (e.getRawX() - downX);
                        int dy = (int) (e.getRawY() - downY);
                        if (!dragging && (Math.abs(dx) > Kit.dp(app, 6)
                                || Math.abs(dy) > Kit.dp(app, 6))) {
                            dragging = true;
                        }
                        if (dragging) {
                            p.x = clamp(startX + dx, 0, limitW);
                            p.y = clamp(startY + dy, 0, limitH);
                            try {
                                wm.updateViewLayout(host, p);
                            } catch (Throwable ignored) {
                            }
                            syncRect(p);
                        }
                        return true;
                    }
                    if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                        if (!dragging
                                && e.getX() >= bt.getLeft() && e.getX() <= bt.getRight()
                                && e.getY() >= bt.getTop() && e.getY() <= bt.getBottom()) {
                            toggle(app);
                        } else if (dragging) {
                            Config.setStopPos(p.x, p.y);
                            syncRect(p);
                        }
                        return true;
                    }
                    return true;
                }
            });

            wm.addView(cap, p);
            capsule = cap;
            label = lb;
            btn = bt;
            lp = p;
            shown = true;
            applyState(app);
            syncRect(p);
            Log.add("悬浮球已就位（单击急停，长按拖动）");
        } catch (Throwable t) {
            Log.add("悬浮球创建失败: " + t);
        }
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) {
            return min;
        }
        if (v > max) {
            return max;
        }
        return v;
    }

    private static String labelText(boolean running, boolean paused) {
        if (!running) {
            return "待机";
        }
        return paused ? "已急停" : "运行中";
    }

    private static String btnText(boolean running, boolean paused) {
        return (running && paused) ? "恢复" : "急停";
    }

    private static void remeasure(Context app) {
        try {
            if (capsule == null || lp == null) {
                return;
            }
            capsule.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int w = capsule.getMeasuredWidth();
            int h = capsule.getMeasuredHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int[] sz = realSize(app);
            int nw = Math.min(w, Math.max(1, sz[0]));
            int nh = Math.min(h, Math.max(1, sz[1]));
            if (nw == lp.width && nh == lp.height) {
                return;
            }
            lp.width = nw;
            lp.height = nh;
            lp.x = clamp(lp.x, 0, Math.max(0, sz[0] - nw));
            lp.y = clamp(lp.y, 0, Math.max(0, sz[1] - nh));
            if (wm != null && capsule.getParent() != null) {
                wm.updateViewLayout(capsule, lp);
            }
            syncRect(lp);
        } catch (Throwable ignored) {
        }
    }

    private static void applyState(Context app) {
        Kona.P p = Kona.cur(app);
        boolean running = BridgeService.running;
        boolean paused = Config.isPaused();

        String txt = labelText(running, paused);
        String bt = btnText(running, paused);
        if (label != null) {
            label.setText(txt);
            label.setTextColor(paused ? p.danger : p.onSurface);
            label.setContentDescription(desc());
        }
        if (btn != null) {
            btn.setText(bt);
            btn.setTextColor(paused
                    ? (p.dark ? 0xFF1A1A1A : 0xFFFFFFFF) : p.onPrimary);
            btn.setBackground(Kit.pill(paused ? p.danger : p.primary, 0, 0, app));
        }
        if (capsule != null) {
            Kit.rippleBg(capsule,
                    Kit.pill(p.surfaceLowest, p.outlineStrong, 1, app),
                    Kit.alphaOf(p.onSurface, 0.08f));
        }
        remeasure(app);
    }

    public static synchronized void hide() {
        try {
            if (wm != null && capsule != null) {
                wm.removeView(capsule);
            }
        } catch (Throwable ignored) {
        }
        capsule = null;
        label = null;
        btn = null;
        lp = null;
        wm = null;
        shown = false;
        synchronized (RECT) {
            RECT.setEmpty();
        }
    }

    private static void toggle(Context app) {
        if (!BridgeService.running) {
            Kit.toast(app, "服务未启动");
            return;
        }
        setPaused(app, !Config.isPaused(), true);
    }

    public static void setPaused(Context app, boolean nowPaused, boolean toast) {
        Config.setPaused(nowPaused);
        String msg = nowPaused ? "已急停：AI 的所有操作已被阻止" : "已恢复：允许 AI 操作";
        Log.add(msg);
        try {
            applyState(app);
        } catch (Throwable ignored) {
        }
        try {
            Notif.alert(app, nowPaused);
        } catch (Throwable ignored) {
        }
        try {
            BridgeService.refreshPaused();
        } catch (Throwable ignored) {
        }
        try {
            InfoBar.render(null);
        } catch (Throwable ignored) {
        }
        if (toast) {
            Kit.toast(app, msg);
        }
    }

    static void repaint(Context app, boolean nowPaused) {
        try {
            applyState(app);
        } catch (Throwable ignored) {
        }
    }

    static void syncPos() {
        WindowManager.LayoutParams p = lp;
        if (p == null || wm == null || capsule == null) {
            return;
        }
        int[] sz = realSize(capsule.getContext());
        p.x = clamp(p.x, 0, Math.max(0, sz[0] - p.width));
        p.y = clamp(p.y, 0, Math.max(0, sz[1] - p.height));
        try {
            wm.updateViewLayout(capsule, p);
        } catch (Throwable ignored) {
        }
        Config.setStopPos(p.x, p.y);
        syncRect(p);
    }
}
