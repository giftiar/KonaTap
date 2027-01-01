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
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class InfoBar {

    public static final String MARK = "MCP 状态卡片";

    private static final int CARD_W_DP = 180;
    private static final int SHADOW_DP = 6;
    private static final int ROW_MAX = 5;
    private static final int ROW_H_DP = 20;
    private static final int ROW_GAP_DP = 6;

    private static WindowManager wm;
    private static FrameLayout root;
    private static LinearLayout card;
    private static LinearLayout panel;
    private static TextView textTv;
    private static TextView countTv;
    private static ImageView chev;
    private static View barFill;
    private static View barRest;

    private static volatile boolean shown;
    private static volatile boolean expanded;
    private static volatile boolean panelAnimating;
    private static WindowManager.LayoutParams lp;

    public static boolean isShown() {
        return shown;
    }

    public static synchronized void show(Context ctx) {
        if (shown) {
            render(ctx);
            return;
        }
        try {
            if (!Settings.canDrawOverlays(ctx)) {
                Log.add("状态卡片未显示：缺少悬浮窗权限");
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            final Context app = ctx.getApplicationContext();
            wm = (WindowManager) app.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) {
                return;
            }
            final Kona.P p = Kona.cur(app);

            root = new FrameLayout(app);
            root.setPadding(Kit.dp(app, SHADOW_DP), Kit.dp(app, SHADOW_DP),
                    Kit.dp(app, SHADOW_DP), Kit.dp(app, SHADOW_DP));

            card = Kit.vbox(app);
            card.setBackground(Kit.gdStroke(14, p.surfaceLowest, p.outlineStrong, 1, app));
            card.setPadding(Kit.dp(app, 13), Kit.dp(app, 11),
                    Kit.dp(app, 13), Kit.dp(app, 11));
            Kit.shadow(card, 2);

            LinearLayout head = Kit.hbox(app);
            textTv = Kit.text(app, "", 10f, p.onSurface, true);
            textTv.setSingleLine(true);
            textTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2);
            tlp.weight = 1;
            head.addView(textTv, tlp);

            countTv = Kit.text(app, "", 10f, p.onSurfaceVar, true);
            countTv.setPadding(Kit.dp(app, 6), 0, Kit.dp(app, 4), 0);
            head.addView(countTv, Kit.lp(app, -2, -2));

            chev = new ImageView(app);
            chev.setImageResource(R.drawable.ic_chev_down);
            chev.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
            chev.setAlpha(0.55f);
            head.addView(chev, Kit.lp(app, 12, 12));
            card.addView(head, Kit.lp(app, -1, -2));

            LinearLayout bar = Kit.hbox(app);
            bar.setPadding(0, Kit.dp(app, 7), 0, 0);
            barFill = new View(app);
            barFill.setBackground(Kit.gd(2, p.primary, app));
            barRest = new View(app);
            barRest.setBackground(Kit.gd(2, p.outline, app));
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, Kit.dp(app, 3));
            flp.weight = 1f;
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, Kit.dp(app, 3));
            rlp.weight = 0f;
            bar.addView(barFill, flp);
            bar.addView(barRest, rlp);
            card.addView(bar, Kit.lp(app, -1, -2));

            panel = Kit.vbox(app);
            panel.setPadding(0, Kit.dp(app, 10), 0, 0);
            panel.setVisibility(View.GONE);
            card.addView(panel, Kit.lp(app, -1, -2));

            root.addView(card, new FrameLayout.LayoutParams(-1, -2));

            final int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
            int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;

            lp = new WindowManager.LayoutParams(
                    Kit.dp(app, CARD_W_DP + SHADOW_DP * 2),
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type, flags, PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            int[] sz = StopBar.realSize(app);
            lp.x = Math.max(0, sz[0] - lp.width - Kit.dp(app, 8));
            lp.y = Kit.dp(app, 120);

            card.setOnTouchListener(new View.OnTouchListener() {
                float downX;
                float downY;
                int startX;
                int startY;
                boolean moved;

                public boolean onTouch(View v, MotionEvent e) {
                    int act = e.getActionMasked();
                    if (act == MotionEvent.ACTION_DOWN) {
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = lp.x;
                        startY = lp.y;
                        moved = false;
                        return true;
                    }
                    if (act == MotionEvent.ACTION_MOVE) {
                        int dx = (int) (e.getRawX() - downX);
                        int dy = (int) (e.getRawY() - downY);
                        if (!moved && (Math.abs(dx) > Kit.dp(app, 8)
                                || Math.abs(dy) > Kit.dp(app, 8))) {
                            moved = true;
                        }
                        if (moved) {
                            int[] s = StopBar.realSize(app);
                            lp.x = clamp(startX + dx, 0, Math.max(0, s[0] - lp.width));
                            lp.y = clamp(startY + dy, 0, Math.max(0, s[1] - Kit.dp(app, 60)));
                            try {
                                wm.updateViewLayout(root, lp);
                            } catch (Throwable ignored) {
                            }
                        }
                        return true;
                    }
                    if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                        if (!moved) {
                            expanded = !expanded;
                            if (expanded) {
                                paint(app);
                                animPanel();
                            } else {
                                animPanel();
                            }
                        }
                        return true;
                    }
                    return true;
                }
            });

            wm.addView(root, lp);
            shown = true;
            expanded = false;
            panelAnimating = false;
            paint(app);
        } catch (Throwable t) {
            Log.add("状态卡片创建失败: " + t);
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

    public static void render(final Context ctx) {
        if (!shown) {
            return;
        }
        final Context app = ctx == null
                ? (card == null ? null : card.getContext()) : ctx;
        if (app == null) {
            return;
        }
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    new Runnable() {
                        public void run() {
                            paint(app);
                        }
                    });
        } catch (Throwable ignored) {
        }
    }

    private static void paint(Context app) {
        if (card == null || panel == null) {
            return;
        }
        try {
            Kona.P p = Kona.cur(app);
            card.setBackground(Kit.gdStroke(14, p.surfaceLowest, p.outlineStrong, 1, app));
            if (textTv != null) {
                textTv.setTextColor(p.onSurface);
            }
            if (countTv != null) {
                countTv.setTextColor(p.onSurfaceVar);
            }
            if (barFill != null) {
                barFill.setBackground(Kit.gd(2, p.primary, app));
            }
            if (barRest != null) {
                barRest.setBackground(Kit.gd(2, p.outline, app));
            }
            if (chev != null) {
                chev.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
                if (!panelAnimating) {
                    chev.setRotation(expanded ? 180f : 0f);
                }
            }

            List<Log.Card> cs = Log.cardList(ROW_MAX);
            int n = cs.size();

            String step = Log.progressText();
            String ps = Log.progressStep();
            String head;
            if (step != null && step.length() > 0) {
                head = (ps != null && ps.length() > 0) ? ps + " " + step : step;
            } else if (n > 0) {
                head = cs.get(0).title;
            } else {
                head = "等待 AI 报告步骤";
            }
            if (textTv != null) {
                textTv.setText(head);
            }

            if (countTv != null) {
                if (Config.isPaused()) {
                    countTv.setText("已暂停");
                } else {
                    countTv.setText(n + "/" + ROW_MAX);
                }
            }

            float frac = Math.max(0f, Math.min(1f, n / (float) ROW_MAX));
            if (barFill != null && barRest != null) {
                LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) barFill.getLayoutParams();
                LinearLayout.LayoutParams rlp = (LinearLayout.LayoutParams) barRest.getLayoutParams();
                flp.weight = Math.max(0.0001f, frac);
                rlp.weight = Math.max(0.0001f, 1f - frac);
                barFill.setLayoutParams(flp);
                barRest.setLayoutParams(rlp);
            }

            if (!panelAnimating) {
                panel.setVisibility(expanded ? View.VISIBLE : View.GONE);
                LinearLayout.LayoutParams plp0 =
                        (LinearLayout.LayoutParams) panel.getLayoutParams();
                int want = expanded ? panelHeight(app) : 0;
                if (plp0.height != want) {
                    plp0.height = want;
                    panel.setLayoutParams(plp0);
                }
            }
            if (expanded) {
                fillPanel(app, p, cs, step, ps);
            }
            try {
                card.requestLayout();
                if (wm != null && root != null && lp != null) {
                    wm.updateViewLayout(root, lp);
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static void animPanel() {
        if (panel == null || card == null) {
            return;
        }
        final int cardW = card.getWidth();
        if (cardW <= 0) {
            return;
        }
        final boolean open = expanded;
        final LinearLayout.LayoutParams plp =
                (LinearLayout.LayoutParams) panel.getLayoutParams();
        final int start;
        if (open) {
            panel.setVisibility(View.VISIBLE);
            plp.height = 0;
            panel.setLayoutParams(plp);
            start = 0;
        } else {
            start = Math.max(0, panel.getHeight());
        }
        final int end = open ? panelHeight(panel.getContext()) : 0;

        final android.view.animation.PathInterpolator ease =
                new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f);

        if (chev != null) {
            chev.animate()
                    .rotation(open ? 180f : 0f)
                    .setDuration(280)
                    .setInterpolator(ease)
                    .start();
        }

        panelAnimating = true;
        android.animation.ValueAnimator va =
                android.animation.ValueAnimator.ofInt(start, end);
        va.setDuration(280);
        va.setInterpolator(ease);
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                if (panel == null) {
                    return;
                }
                LinearLayout.LayoutParams lp2 =
                        (LinearLayout.LayoutParams) panel.getLayoutParams();
                lp2.height = (Integer) a.getAnimatedValue();
                panel.setLayoutParams(lp2);
            }
        });
        va.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator a) {
                panelAnimating = false;
                if (panel == null) {
                    return;
                }
                LinearLayout.LayoutParams lp2 =
                        (LinearLayout.LayoutParams) panel.getLayoutParams();
                if (open) {
                    lp2.height = panelHeight(panel.getContext());
                } else {
                    lp2.height = 0;
                    panel.setVisibility(View.GONE);
                }
                panel.setLayoutParams(lp2);
                try {
                    if (wm != null && root != null && lp != null) {
                        wm.updateViewLayout(root, lp);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
        va.start();
    }

    private static int panelHeight(Context c) {
        int rowH = Kit.dp(c, ROW_H_DP);
        int gap = Kit.dp(c, ROW_GAP_DP);
        return Kit.dp(c, 10) + ROW_MAX * rowH + (ROW_MAX - 1) * gap;
    }

    private static final class Row {
        final String text;
        final int kind;

        Row(String t, int k) {
            text = t;
            kind = k;
        }
    }

    private static int[] parseStep(String s) {
        if (s == null) {
            return null;
        }
        int i = s.indexOf('/');
        if (i <= 0 || i >= s.length() - 1) {
            return null;
        }
        try {
            int a = Integer.parseInt(s.substring(0, i).trim());
            int b = Integer.parseInt(s.substring(i + 1).trim());
            if (a < 0 || b < a || b > 99) {
                return null;
            }
            return new int[]{a, b};
        } catch (Throwable t) {
            return null;
        }
    }

    private static void fillPanel(Context app, Kona.P p, List<Log.Card> cs,
                                  String step, String ps) {
        panel.removeAllViews();
        panel.setClipChildren(true);

        List<String> done = new java.util.ArrayList<String>();
        for (int i = cs.size() - 1; i >= 0; i--) {
            String t = cs.get(i).title;
            done.add(t == null ? "" : t);
        }

        boolean hasProg = step != null && step.length() > 0;
        String curText = null;
        if (hasProg) {
            curText = (ps != null && ps.length() > 0) ? ps + " " + step : step;
        } else if (!done.isEmpty()) {
            curText = done.remove(done.size() - 1);
        }

        List<Row> all = new java.util.ArrayList<Row>();
        for (int i = 0; i < done.size(); i++) {
            all.add(new Row(done.get(i), 2));
        }
        int curIdx = -1;
        if (curText != null) {
            curIdx = all.size();
            all.add(new Row(curText, 1));
        }
        int[] pro = hasProg ? parseStep(ps) : null;
        if (pro != null) {
            for (int k = pro[0] + 1; k <= pro[1]; k++) {
                all.add(new Row("步骤 " + k, 0));
            }
        }
        if (all.isEmpty()) {
            all.add(new Row("尚无操作记录", 0));
        }

        int rows = ROW_MAX;
        int start = 0;
        if (all.size() > rows) {
            int c = curIdx < 0 ? all.size() - 1 : curIdx;
            start = c - (rows - 1) / 2;
            if (start < 0) {
                start = 0;
            }
            if (start + rows > all.size()) {
                start = all.size() - rows;
            }
        }
        int end = Math.min(all.size(), start + rows);

        int rowH = Kit.dp(app, ROW_H_DP);
        int gap = Kit.dp(app, ROW_GAP_DP);
        for (int i = start; i < end; i++) {
            Row r = all.get(i);
            LinearLayout row = Kit.hbox(app);
            row.setGravity(Gravity.CENTER_VERTICAL);

            View dot = new View(app);
            if (r.kind == 0) {
                dot.setBackground(Kit.ovalRing(0x00000000, p.onSurfaceVar, 1.5f, app));
                dot.setAlpha(0.55f);
            } else if (r.kind == 1) {
                dot.setBackground(Kit.oval(p.primary));
            } else {
                dot.setBackground(Kit.oval(p.onSurfaceVar));
            }
            row.addView(dot, Kit.lp(app, 7, 7, 0, 0, 8, 0));

            TextView t = Kit.text(app, r.text, 9.5f,
                    r.kind == 1 ? p.onSurface : p.onSurfaceVar, r.kind == 1);
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            if (r.kind == 2) {
                t.setAlpha(0.48f);
            } else if (r.kind == 0) {
                t.setAlpha(0.55f);
            }
            LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(0, -2);
            tlp2.weight = 1;
            row.addView(t, tlp2);

            LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(-1, rowH);
            if (i > start) {
                rlp2.topMargin = gap;
            }
            panel.addView(row, rlp2);
        }
    }

    public static synchronized void hide() {
        try {
            if (wm != null && root != null) {
                wm.removeView(root);
            }
        } catch (Throwable ignored) {
        }
        root = null;
        card = null;
        panel = null;
        textTv = null;
        countTv = null;
        chev = null;
        barFill = null;
        barRest = null;
        wm = null;
        shown = false;
        expanded = false;
        panelAnimating = false;
    }
}
