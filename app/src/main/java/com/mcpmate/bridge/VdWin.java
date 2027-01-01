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

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.RectF;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class VdWin {

    private static VdWin inst;

    private static final int OPEN_W_DP = 200;
    private static final int MIN_W_DP = 120;
    private static final int PREVIEW_LONG = 1100;
    private static final int PREVIEW_Q = 72;
    private static final long FRAME_GAP = 120L;
    private static final long DUR_OPEN = 300L;
    private static final long DUR_CLOSE = 320L;
    private static final long OVERLAP = 100L;

    private final Context ctx;
    private final WindowManager wm;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final PathInterpolator ease = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private int scrW;
    private int scrH;
    private float aspect = 2.0f;
    private volatile float lastPreviewAspect;

    private FrameLayout capRoot;
    private WindowManager.LayoutParams capLp;

    private FrameLayout pipRoot;
    private ImageView image;
    private WindowManager.LayoutParams pipLp;

    private volatile boolean open;
    private volatile boolean busy;
    private volatile int pollGen;
    private Thread poll;

    public static void show(Context c) {
        if (inst != null) {
            return;
        }
        VdWin w = new VdWin(c);
        if (w.attach()) {
            inst = w;
            Log.add("虚拟屏小窗已就绪");
        } else {
            Log.add("虚拟屏小窗创建失败");
        }
    }

    public static void hide() {
        VdWin w = inst;
        inst = null;
        if (w != null) {
            w.detach();
        }
    }

    public static boolean isShowing() {
        return inst != null;
    }

    public static void collapseIfOpen() {
        VdWin w = inst;
        if (w != null && w.open) {
            w.collapse();
        }
    }

    public static void refresh(Context c) {
        VdWin w = inst;
        if (w != null) {
            w.rebuild();
        } else {
            show(c);
        }
    }

    private VdWin(Context c) {
        ctx = c.getApplicationContext();
        wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
    }

    private int dp(float v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static int clamp(int v, int lo, int hi) {
        if (v < lo) {
            return lo;
        }
        if (v > hi) {
            return hi;
        }
        return v;
    }

    private static int overlayType() {
        return Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private int[] realSize() {
        int w = 0;
        int h = 0;
        try {
            if (wm != null) {
                Point p = new Point();
                wm.getDefaultDisplay().getRealSize(p);
                w = p.x;
                h = p.y;
            }
        } catch (Throwable ignored) {
        }
        if (w <= 0 || h <= 0) {
            android.util.DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            w = dm.widthPixels;
            h = dm.heightPixels;
        }
        return new int[]{w, h};
    }

    private void recomputeAspect() {
        int w = Config.getVdW();
        int h = Config.getVdH();
        boolean land = Config.getVdOrient() == 1;
        if (w <= 0 || h <= 0) {
            int[] s = VdMgr.autoSize(ctx);
            w = land ? s[1] : s[0];
            h = land ? s[0] : s[1];
        } else if (land != (w > h)) {
            int t = w;
            w = h;
            h = t;
        }
        if (w > 0 && h > 0) {
            aspect = h / (float) w;
        }
    }

    private boolean attach() {
        try {
            int[] real = realSize();
            scrW = real[0];
            scrH = real[1];
            if (wm == null || scrW <= 0 || scrH <= 0) {
                return false;
            }
            recomputeAspect();
            buildCapsule();
            if (Config.isVdBallOpen()) {
                expand(false);
            }
            return true;
        } catch (Throwable t) {
            Log.add("VdWin attach: " + t);
            return false;
        }
    }

    private void buildCapsule() {
        Kona.P p = Kona.cur(ctx);

        capRoot = new FrameLayout(ctx);
        int pad = dp(4);
        capRoot.setPadding(pad, pad, pad, pad);

        LinearLayout box = Kit.hbox(ctx);
        box.setPadding(dp(11), dp(8), dp(11), dp(8));
        box.setBackground(Kit.gdStroke(11, p.surfaceLowest, p.outlineStrong, 1, ctx));
        Kit.shadow(box, 2);

        ImageView ic = new ImageView(ctx);
        ic.setImageResource(R.drawable.ic_monitor);
        ic.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
        box.addView(ic, Kit.lp(ctx, 14, 14, 0, 0, 5, 0));

        TextView tv = Kit.text(ctx, "虚拟屏", 10.5f, p.onSurface, true);
        tv.setSingleLine(true);
        box.addView(tv, Kit.lp(ctx, -2, -2, 0, 0, 4, 0));

        ImageView chev = new ImageView(ctx);
        chev.setImageResource(R.drawable.ic_chev_down);
        chev.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
        chev.setAlpha(0.7f);
        box.addView(chev, Kit.lp(ctx, 9, 9));

        capRoot.addView(box, new FrameLayout.LayoutParams(-2, -2));

        capRoot.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int w = Math.max(1, capRoot.getMeasuredWidth());
        int h = Math.max(1, capRoot.getMeasuredHeight());

        capLp = new WindowManager.LayoutParams(
                w, h, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        capLp.gravity = Gravity.TOP | Gravity.START;

        int sx = Config.getVdBallX();
        int sy = Config.getVdBallY();
        int defX = Math.max(0, scrW - w - dp(12));
        int defY = Math.max(dp(60), Math.round(scrH * 0.62f));
        capLp.x = sx < 0 ? defX : clamp(sx, 0, Math.max(0, scrW - w));
        capLp.y = sy < 0 ? defY : clamp(sy, 0, Math.max(0, scrH - h));

        final int slop = dp(6);
        capRoot.setOnTouchListener(new View.OnTouchListener() {
            float downX;
            float downY;
            int startX;
            int startY;
            boolean moved;

            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    downX = e.getRawX();
                    downY = e.getRawY();
                    startX = capLp.x;
                    startY = capLp.y;
                    moved = false;
                    return true;
                }
                if (a == MotionEvent.ACTION_MOVE) {
                    int dx = Math.round(e.getRawX() - downX);
                    int dy = Math.round(e.getRawY() - downY);
                    if (!moved && (Math.abs(dx) > slop || Math.abs(dy) > slop)) {
                        moved = true;
                    }
                    if (moved) {
                        capLp.x = clamp(startX + dx, 0,
                                Math.max(0, scrW - capLp.width));
                        capLp.y = clamp(startY + dy, 0,
                                Math.max(0, scrH - capLp.height));
                        push(capRoot, capLp);
                    }
                    return true;
                }
                if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    if (!moved) {
                        expand(true);
                    } else {
                        Config.setVdBallPos(capLp.x, capLp.y);
                    }
                    return true;
                }
                return true;
            }
        });

        wm.addView(capRoot, capLp);
    }

    private void seedPipSize() {
        int w = dp(OPEN_W_DP);
        int h = Math.round(w * aspect);
        int capH = Math.round(scrH * 0.62f);
        if (h > capH) {
            h = capH;
            w = Math.round(h / aspect);
        }
        int minW = dp(MIN_W_DP);
        if (w < minW) {
            w = minW;
            h = Math.round(w * aspect);
        }
        if (w > scrW - dp(8)) {
            w = scrW - dp(8);
            h = Math.round(w * aspect);
        }
        pipLp.width = Math.max(dp(60), w);
        pipLp.height = Math.max(dp(60), h);
    }

    private void expand(boolean anim) {
        if (open || busy || pipRoot != null || capLp == null) {
            return;
        }
        Kona.P p = Kona.cur(ctx);
        recomputeAspect();

        pipRoot = buildPip(p);
        pipLp = new WindowManager.LayoutParams();
        pipLp.type = overlayType();
        pipLp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        pipLp.format = PixelFormat.TRANSLUCENT;
        pipLp.gravity = Gravity.TOP | Gravity.START;
        seedPipSize();
        pipLp.x = clamp(capLp.x, 0, Math.max(0, scrW - pipLp.width));
        pipLp.y = clamp(capLp.y, 0, Math.max(0, scrH - pipLp.height));

        if (capRoot != null) {
            capRoot.setVisibility(View.INVISIBLE);
        }

        try {
            wm.addView(pipRoot, pipLp);
        } catch (Throwable t) {
            Log.add("VdWin open: " + t);
            pipRoot = null;
            pipLp = null;
            image = null;
            if (capRoot != null) {
                capRoot.setVisibility(View.VISIBLE);
            }
            return;
        }

        Config.setVdBallOpen(true);
        open = true;

        if (anim) {
            busy = true;
            pipRoot.setPivotX(0f);
            pipRoot.setPivotY(0f);
            pipRoot.setScaleX(capLp.width / (float) pipLp.width);
            pipRoot.setScaleY(capLp.height / (float) pipLp.height);
            pipRoot.setTranslationX(capLp.x - pipLp.x);
            pipRoot.setTranslationY(capLp.y - pipLp.y);
            pipRoot.setAlpha(0f);
            pipRoot.animate()
                    .scaleX(1f).scaleY(1f)
                    .translationX(0f).translationY(0f)
                    .alpha(1f)
                    .setDuration(DUR_OPEN)
                    .setInterpolator(ease)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator a) {
                            busy = false;
                        }
                    })
                    .start();
        }

        startPoll();
    }

    private void collapse() {
        if (!open || busy || pipRoot == null || capLp == null) {
            return;
        }
        busy = true;
        open = false;
        Config.setVdBallOpen(false);
        pollGen++;

        final FrameLayout pr = pipRoot;
        final WindowManager.LayoutParams pl = pipLp;
        final int cw = capLp.width;
        final int ch = capLp.height;
        final int cx = capLp.x;
        final int cy = capLp.y;

        if (capRoot != null) {
            capRoot.setVisibility(View.VISIBLE);
            capRoot.setPivotX(cw / 2f);
            capRoot.setPivotY(ch / 2f);
            capRoot.setAlpha(0f);
            capRoot.setScaleX(0.9f);
            capRoot.setScaleY(0.9f);
            capRoot.animate()
                    .alpha(1f).scaleX(1f).scaleY(1f)
                    .setStartDelay(OVERLAP)
                    .setDuration(DUR_CLOSE - OVERLAP)
                    .setInterpolator(ease)
                    .start();
        }

        pr.setPivotX(0f);
        pr.setPivotY(0f);
        pr.animate()
                .scaleX(cw / (float) pl.width)
                .scaleY(ch / (float) pl.height)
                .translationX(cx - pl.x)
                .translationY(cy - pl.y)
                .alpha(0f)
                .setDuration(DUR_CLOSE)
                .setInterpolator(ease)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator a) {
                        removePip();
                        busy = false;
                    }
                })
                .start();
    }

    private void removePip() {
        FrameLayout pr = pipRoot;
        pipRoot = null;
        pipLp = null;
        releaseBitmap();
        image = null;
        if (pr != null) {
            try {
                if (pr.getParent() != null) {
                    wm.removeViewImmediate(pr);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void releaseBitmap() {
        ImageView iv = image;
        if (iv == null) {
            return;
        }
        Object tag = iv.getTag();
        iv.setTag(null);
        if (tag instanceof Bitmap) {
            try {
                ((Bitmap) tag).recycle();
            } catch (Throwable ignored) {
            }
        }
    }

    private void detach() {
        pollGen++;
        Thread t = poll;
        poll = null;
        if (t != null) {
            try {
                t.join(400L);
            } catch (Throwable ignored) {
            }
        }
        removePip();
        if (capRoot != null) {
            try {
                if (capRoot.getParent() != null) {
                    wm.removeViewImmediate(capRoot);
                }
            } catch (Throwable ignored) {
            }
        }
        capRoot = null;
        capLp = null;
        open = false;
        busy = false;
    }

    private void rebuild() {
        if (busy) {
            return;
        }
        int x = capLp != null ? capLp.x : -1;
        int y = capLp != null ? capLp.y : -1;
        boolean wasOpen = Config.isVdBallOpen();
        detach();
        if (!attach()) {
            return;
        }
        if (x >= 0 && capLp != null) {
            capLp.x = clamp(x, 0, Math.max(0, scrW - capLp.width));
            capLp.y = clamp(y, 0, Math.max(0, scrH - capLp.height));
            push(capRoot, capLp);
            Config.setVdBallPos(capLp.x, capLp.y);
        }
        if (wasOpen && !open) {
            expand(false);
        }
    }

    private FrameLayout buildPip(Kona.P p) {
        FrameLayout root = new FrameLayout(ctx);
        int bg = p.dark ? p.surfaceLow : p.surfaceHigh;
        root.setBackground(Kit.gd(12, bg, ctx));
        root.setClipToOutline(true);

        image = new ImageView(ctx);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        root.addView(image, new FrameLayout.LayoutParams(-1, -1));

        int cs = dp(28);

        View tl = resizeCorner(true, true);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(cs, cs);
        tlp.gravity = Gravity.TOP | Gravity.START;
        root.addView(tl, tlp);

        View tr = resizeCorner(true, false);
        FrameLayout.LayoutParams trp = new FrameLayout.LayoutParams(cs, cs);
        trp.gravity = Gravity.TOP | Gravity.END;
        root.addView(tr, trp);

        View bl = resizeCorner(false, true);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(cs, cs);
        blp.gravity = Gravity.BOTTOM | Gravity.START;
        root.addView(bl, blp);

        View br = resizeCorner(false, false);
        FrameLayout.LayoutParams brp = new FrameLayout.LayoutParams(cs, cs);
        brp.gravity = Gravity.BOTTOM | Gravity.END;
        root.addView(br, brp);

        Handle handle = new Handle(ctx);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(dp(84), dp(28));
        hlp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = dp(2);
        handle.setOnTouchListener(new MoveTouch(handle));
        root.addView(handle, hlp);

        TextView close = Kit.text(ctx, "\u00D7", 14f, 0xFFFFFFFF, true);
        close.setGravity(Gravity.CENTER);
        close.setIncludeFontPadding(false);
        close.setBackground(Kit.oval(0x6B000000));
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(dp(20), dp(20));
        clp.gravity = Gravity.TOP | Gravity.END;
        clp.setMargins(0, dp(8), dp(8), 0);
        root.addView(close, clp);
        Kit.click(close, new Runnable() {
            public void run() {
                collapse();
            }
        });

        root.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                return true;
            }
        });
        return root;
    }

    private View resizeCorner(boolean top, boolean left) {
        View v = new View(ctx);
        v.setClickable(true);
        v.setContentDescription("缩放小窗");
        v.setOnTouchListener(new ResizeTouch(top, left));
        return v;
    }

    private void push(View v, WindowManager.LayoutParams lp) {
        try {
            if (v != null && lp != null && v.getParent() != null) {
                wm.updateViewLayout(v, lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private final class ResizeTouch implements View.OnTouchListener {
        private final boolean top;
        private final boolean left;
        private float sx;
        private float sy;
        private int x0;
        private int y0;
        private int w0;
        private int h0;

        private int activeId = -1;

        ResizeTouch(boolean top, boolean left) {
            this.top = top;
            this.left = left;
        }

        public boolean onTouch(View v, MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                if (pipLp == null) {
                    return true;
                }
                activeId = e.getPointerId(0);
                sx = e.getRawX();
                sy = e.getRawY();
                x0 = pipLp.x;
                y0 = pipLp.y;
                w0 = pipLp.width;
                h0 = pipLp.height;
                return true;
            }
            if (a == MotionEvent.ACTION_POINTER_UP) {
                if (activeId == e.getPointerId(e.getActionIndex())) {
                    activeId = -1;
                }
                return true;
            }
            if (a == MotionEvent.ACTION_MOVE && pipLp != null) {
                int idx = activeId < 0 ? -1 : e.findPointerIndex(activeId);
                if (idx < 0) {
                    return true;
                }
                float dx = e.getRawX(idx) - sx;
                float dy = e.getRawY(idx) - sy;
                boolean horizontal = Math.abs(dx) >= Math.abs(dy);
                float primary = horizontal ? dx : dy;
                boolean grow;
                if (!top && !left) {
                    grow = primary > 0;
                } else if (!top) {
                    grow = horizontal ? primary < 0 : primary > 0;
                } else if (!left) {
                    grow = horizontal ? primary > 0 : primary < 0;
                } else {
                    grow = primary < 0;
                }
                int delta = Math.round(Math.abs(primary));
                int minW = dp(MIN_W_DP);
                int minH = Math.max(1, Math.round(minW * aspect));
                int newW = Math.max(minW, w0 + (grow ? delta : -delta));
                int newH = Math.round(newW * aspect);
                int nx = x0;
                int ny = y0;
                if (left) {
                    nx = x0 + (w0 - newW);
                }
                if (top) {
                    ny = y0 + (h0 - newH);
                }
                if (nx < 0) {
                    newW = Math.max(minW, newW + nx);
                    newH = Math.round(newW * aspect);
                    if (top) {
                        ny = y0 + (h0 - newH);
                    }
                    nx = 0;
                }
                if (nx + newW > scrW) {
                    newW = Math.max(minW, scrW - nx);
                    newH = Math.round(newW * aspect);
                    if (top) {
                        ny = y0 + (h0 - newH);
                    }
                }
                if (ny < 0) {
                    newH = Math.max(minH, newH + ny);
                    newW = Math.max(minW, Math.round(newH / aspect));
                    if (left) {
                        nx = x0 + (w0 - newW);
                    }
                    ny = 0;
                }
                if (ny + newH > scrH) {
                    newH = Math.max(minH, scrH - ny);
                    newW = Math.max(minW, Math.round(newH / aspect));
                    if (left) {
                        nx = x0 + (w0 - newW);
                    }
                }
                int fx = clamp(nx, 0, Math.max(0, scrW - newW));
                int fy = clamp(ny, 0, Math.max(0, scrH - newH));
                if (newW != pipLp.width || newH != pipLp.height
                        || fx != pipLp.x || fy != pipLp.y) {
                    pipLp.width = newW;
                    pipLp.height = newH;
                    pipLp.x = fx;
                    pipLp.y = fy;
                    push(pipRoot, pipLp);
                }
                return true;
            }
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                activeId = -1;
                return true;
            }
            return true;
        }
    }

    private final class Handle extends View {

        private final Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rc = new RectF();
        private boolean active;

        Handle(Context c) {
            super(c);
            setClickable(true);
            setContentDescription("拖动移动小窗");
        }

        void setActive(boolean on) {
            if (active == on) {
                return;
            }
            active = on;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas cv) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float cw = dp(40);
            float ch = dp(14);
            rc.set(cx - cw / 2f, cy - ch / 2f, cx + cw / 2f, cy + ch / 2f);
            pt.setStyle(Paint.Style.FILL);
            pt.setColor(active ? 0x8C000000 : 0x59000000);
            cv.drawRoundRect(rc, ch / 2f, ch / 2f, pt);
            float bw = dp(24);
            float bh = dp(3);
            rc.set(cx - bw / 2f, cy - bh / 2f, cx + bw / 2f, cy + bh / 2f);
            pt.setColor(0xFFFFFFFF);
            cv.drawRoundRect(rc, bh / 2f, bh / 2f, pt);
        }
    }

    private final class MoveTouch implements View.OnTouchListener {

        private final Handle handle;
        private int activeId = -1;
        private float sx;
        private float sy;
        private int x0;
        private int y0;

        MoveTouch(Handle h) {
            handle = h;
        }

        public boolean onTouch(View v, MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                if (pipLp == null) {
                    return true;
                }
                activeId = e.getPointerId(0);
                sx = e.getRawX();
                sy = e.getRawY();
                x0 = pipLp.x;
                y0 = pipLp.y;
                handle.setActive(true);
                return true;
            }
            if (a == MotionEvent.ACTION_MOVE && pipLp != null) {
                int idx = activeId < 0 ? -1 : e.findPointerIndex(activeId);
                if (idx < 0) {
                    return true;
                }
                int dx = Math.round(e.getRawX(idx) - sx);
                int dy = Math.round(e.getRawY(idx) - sy);
                int nx = clamp(x0 + dx, 0, Math.max(0, scrW - pipLp.width));
                int ny = clamp(y0 + dy, 0, Math.max(0, scrH - pipLp.height));
                if (nx != pipLp.x || ny != pipLp.y) {
                    pipLp.x = nx;
                    pipLp.y = ny;
                    push(pipRoot, pipLp);
                }
                return true;
            }
            if (a == MotionEvent.ACTION_POINTER_UP) {
                if (activeId == e.getPointerId(e.getActionIndex())) {
                    activeId = -1;
                }
                return true;
            }
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                activeId = -1;
                handle.setActive(false);
                return true;
            }
            return true;
        }
    }

    private void syncAspect(float pa) {
        if (pa <= 0.05f) {
            return;
        }
        if (Math.abs(pa - lastPreviewAspect) < 0.02f) {
            return;
        }
        lastPreviewAspect = pa;
        if (Math.abs(pa - aspect) < 0.02f) {
            return;
        }
        aspect = pa;
        if (open && pipRoot != null && pipLp != null) {
            int w = pipLp.width;
            int h = Math.round(w * aspect);
            int capH = Math.round(scrH * 0.62f);
            if (h > capH) {
                h = capH;
                w = Math.max(dp(MIN_W_DP), Math.round(h / aspect));
                h = Math.round(w * aspect);
            }
            pipLp.width = w;
            pipLp.height = h;
            pipLp.x = clamp(pipLp.x, 0, Math.max(0, scrW - w));
            pipLp.y = clamp(pipLp.y, 0, Math.max(0, scrH - h));
            push(pipRoot, pipLp);
        }
        Log.add("屏幕方向已同步 " + (aspect >= 1f ? "竖屏" : "横屏"));
    }

    private void startPoll() {
        final int gen = ++pollGen;
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (pollGen == gen) {
                    long t0 = System.currentTimeMillis();
                    byte[] jpg = null;
                    try {
                        jpg = VdMgr.preview(PREVIEW_LONG, PREVIEW_Q);
                    } catch (Throwable ignored) {
                    }
                    if (jpg != null && jpg.length > 4) {
                        BitmapFactory.Options opt = new BitmapFactory.Options();
                        opt.inMutable = true;
                        Bitmap decoded = BitmapFactory.decodeByteArray(
                                jpg, 0, jpg.length, opt);
                        if (decoded != null) {
                            Bitmap use = decoded;
                            if (!decoded.isMutable()) {
                                Bitmap cp = null;
                                try {
                                    cp = decoded.copy(Bitmap.Config.ARGB_8888, true);
                                } catch (Throwable ignored) {
                                }
                                decoded.recycle();
                                use = cp;
                            }
                            if (use != null) {
                                final Bitmap bmp = use;
                                Overlay.paint(bmp);
                                final int pw = bmp.getWidth();
                                final int ph = bmp.getHeight();
                                ui.post(new Runnable() {
                                    public void run() {
                                        if (pw > 0 && ph > 0) {
                                            syncAspect(ph / (float) pw);
                                        }
                                        draw(bmp);
                                    }
                                });
                            }
                        }
                    }
                    long cost = System.currentTimeMillis() - t0;
                    long wait = FRAME_GAP - cost;
                    if (wait > 0) {
                        try {
                            Thread.sleep(wait);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }, "vd-win");
        t.setDaemon(true);
        poll = t;
        t.start();
    }

    private void draw(Bitmap bmp) {
        ImageView iv = image;
        if (iv == null || !open) {
            try {
                bmp.recycle();
            } catch (Throwable ignored) {
            }
            return;
        }
        final Bitmap old = (iv.getTag() instanceof Bitmap)
                ? (Bitmap) iv.getTag() : null;
        iv.setImageBitmap(bmp);
        iv.setTag(bmp);
        if (old != null && old != bmp) {
            ui.postDelayed(new Runnable() {
                public void run() {
                    try {
                        old.recycle();
                    } catch (Throwable ignored) {
                    }
                }
            }, 250L);
        }
    }
}
