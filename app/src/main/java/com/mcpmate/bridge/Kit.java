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

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class Kit {

    public static final String TERMS =
            "使用 KonaTap 前请阅读以下条款：\n\n"
                    + "【用户协议】\n"
                    + "1. 本应用提供本地 MCP 服务与屏幕自动化能力。\n"
                    + "2. 请勿将本应用用于任何违法违规用途。\n\n"
                    + "【免责声明】\n"
                    + "1. 本应用完全开源，使用者自行承担使用风险。\n"
                    + "2. AI 自动操作屏幕存在误操作可能（包括误点击、误删除等），"
                    + "用户应对 AI 的操作承担全部责任。\n"
                    + "3. 开发者不对任何数据丢失、资金损失或其他损失承担责任。\n\n"
                    + "【隐私政策】\n"
                    + "1. 本应用不设服务器，纯本地运行，不收集、不上传任何个人数据。\n"
                    + "2. 除用户主动发起的文件下载外，应用不访问互联网。\n"
                    + "3. OCR 完全在本机离线运行，截图仅发送至用户连接的 AI 客户端。\n"
                    + "4. 所有数据仅保存在本机。\n\n"
                    + "点击「我已了解」即表示您已阅读并接受上述全部条款。";

    private Kit() {
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable gd(float radiusDp, int fill, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable gdStroke(float radiusDp, int fill, int stroke,
                                            float strokeDp, Context c) {
        GradientDrawable g = gd(radiusDp, fill, c);
        g.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return g;
    }

    public static GradientDrawable pill(int fill, int stroke, float strokeDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(c, 999));
        if (stroke != 0) {
            g.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        }
        return g;
    }

    public static GradientDrawable oval(int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        return g;
    }

    public static GradientDrawable ovalRing(int fill, int stroke, float strokeDp, Context c) {
        GradientDrawable g = oval(fill);
        g.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return g;
    }

    public static int alphaOf(int color, float k) {
        int a = (int) (Color.alpha(color) * k);
        return (a << 24) | (color & 0xFFFFFF);
    }

    public static TextView text(Context c, String s, float sizeSp, int color) {
        return text(c, s, sizeSp, color, false);
    }

    public static TextView text(Context c, String s, float sizeSp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        t.setIncludeFontPadding(false);
        return t;
    }

    public static LinearLayout vbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout hbox(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout.LayoutParams lp(Context c, float wDp, float hDp) {
        return lp(c, wDp, hDp, 0, 0, 0, 0);
    }

    public static LinearLayout.LayoutParams lp(Context c, float wDp, float hDp,
                                               float l, float t, float r, float b) {
        int w = wDp < 0 ? (int) wDp : dp(c, wDp);
        int h = hDp < 0 ? (int) hDp : dp(c, hDp);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        return p;
    }

    public static void pad(View v, Context c, float l, float t, float r, float b) {
        v.setPadding(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
    }

    public static void shadow(View v, float dpElev) {
        try {
            v.setElevation(dpElev);
        } catch (Throwable ignored) {
        }
    }

    public static Drawable rippleBgReturn(Drawable bg, int rippleColor) {
        try {
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, null);
        } catch (Throwable t) {
            return bg;
        }
    }

    public static void rippleBg(View v, Drawable bg, int rippleColor) {
        try {
            v.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor), bg, null));
        } catch (Throwable t) {
            v.setBackground(bg);
        }
    }

    public static void expand(final View body, final ImageView chev, final boolean open) {
        if (body == null) {
            return;
        }
        int w = 0;
        View parent = body.getParent() instanceof View ? (View) body.getParent() : null;
        if (parent != null) {
            w = parent.getWidth();
        }
        if (w <= 0) {
            w = body.getResources().getDisplayMetrics().widthPixels;
        }
        final android.view.ViewGroup.LayoutParams lp0 = body.getLayoutParams();
        if (lp0 == null) {
            return;
        }
        final int start;
        if (open) {
            body.setVisibility(View.VISIBLE);
            lp0.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
            body.setLayoutParams(lp0);
            body.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            start = 0;
        } else {
            start = Math.max(0, body.getHeight());
        }
        final int end = open ? Math.max(1, body.getMeasuredHeight()) : 0;
        lp0.height = start;
        body.setLayoutParams(lp0);

        final android.view.animation.PathInterpolator ease =
                new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f);
        if (chev != null) {
            chev.animate()
                    .rotation(open ? 180f : 0f)
                    .setDuration(280)
                    .setInterpolator(ease)
                    .start();
        }
        android.animation.ValueAnimator va =
                android.animation.ValueAnimator.ofInt(start, end);
        va.setDuration(280);
        va.setInterpolator(ease);
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                android.view.ViewGroup.LayoutParams lp1 = body.getLayoutParams();
                lp1.height = (Integer) a.getAnimatedValue();
                body.setLayoutParams(lp1);
            }
        });
        va.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator a) {
                android.view.ViewGroup.LayoutParams lp1 = body.getLayoutParams();
                if (open) {
                    lp1.height = android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
                } else {
                    lp1.height = 0;
                    body.setVisibility(View.GONE);
                }
                body.setLayoutParams(lp1);
            }
        });
        va.start();
    }

    public static void click(View v, final Runnable r) {
        v.setClickable(true);
        v.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) {
                if (r != null) {
                    r.run();
                }
            }
        });
    }

    public static View line(Context c, int color) {
        View v = new View(c);
        v.setBackgroundColor(color);
        return v;
    }

    public static void tint(TextView v, Drawable d, int color) {
        try {
            d.setTint(color);
        } catch (Throwable ignored) {
        }
    }

    public static void bars(Activity a, Kona.P p) {
        try {
            Window w = a.getWindow();
            w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            w.setStatusBarColor(p.surface);
            w.setNavigationBarColor(p.surface);
            View dv = w.getDecorView();
            int f = dv.getSystemUiVisibility();
            if (p.dark) {
                f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                if (p.dark) {
                    f &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                } else {
                    f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            dv.setSystemUiVisibility(f);
        } catch (Throwable ignored) {
        }
    }

    public static void repaint(Context c) {
        try {
            if (StopBar.isShown()) {
                StopBar.refresh(c);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (InfoBar.isShown()) {
                InfoBar.hide();
                InfoBar.show(c);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (VdWin.isShowing()) {
                VdWin.refresh(c);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void toast(Context c, String s) {
        if (c == null || s == null) {
            return;
        }
        try {
            Kona.P p = Kona.cur(c);
            LinearLayout box = new LinearLayout(c);
            TextView t = text(c, s, 12f, p.onPrimary);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            box.addView(t, lp(c, -2, -2));
            box.setBackground(pill(p.primary, 0, 0, c));
            box.setPadding(dp(c, 16), dp(c, 9), dp(c, 16), dp(c, 9));
            Toast tt = Toast.makeText(c, s, Toast.LENGTH_SHORT);
            tt.setView(box);
            tt.show();
            return;
        } catch (Throwable ignored) {
        }
        try {
            Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    public interface OnModal {
        void onPick(int index);
    }

    public static void modal(Context c, Kona.P p, String title, String body,
                             String[] labels, int[] kinds, final OnModal cb) {
        try {
            final Dialog d = new Dialog(c, R.style.Theme_KonaTap_Dialog);
            LinearLayout wrap = vbox(c);
            wrap.setGravity(Gravity.CENTER_HORIZONTAL);
            wrap.setPadding(dp(c, 20), dp(c, 20), dp(c, 20), dp(c, 20));

            LinearLayout box = vbox(c);
            box.setBackground(gdStroke(26, p.surfaceLowest, p.outline, 1, c));
            box.setPadding(dp(c, 20), dp(c, 22), dp(c, 20), dp(c, 18));

            TextView h = text(c, title, 17f, p.onSurface, true);
            h.setLineSpacing(dp(c, 4), 1f);
            box.addView(h, lp(c, -1, -2));

            if (body != null && body.length() > 0) {
                TextView b = text(c, body, 13f, p.onSurfaceVar, false);
                b.setLineSpacing(dp(c, 4), 1f);
                box.addView(b, lp(c, -1, -2, 0, 10, 0, 18));
            }

            int sw = c.getResources().getDisplayMetrics().widthPixels;
            int bw = Math.min(dp(c, 340), Math.max(dp(c, 200), sw - dp(c, 40)));
            int inner = bw - dp(c, 40);

            LinearLayout btnBox = vbox(c);
            if (labels != null && labels.length > 0) {
                TextView[] made = new TextView[labels.length];
                int need = 0;
                for (int i = 0; i < labels.length; i++) {
                    final int idx = i;
                    int kind = kinds != null && i < kinds.length ? kinds[i] : 0;
                    TextView btn = text(c, labels[i], 13f,
                            kind == 0 ? p.onSurfaceVar : p.onPrimary, true);
                    btn.setSingleLine(true);
                    btn.setGravity(Gravity.CENTER);
                    btn.setPadding(dp(c, 16), dp(c, 9), dp(c, 16), dp(c, 9));
                    if (kind == 0) {
                        btn.setBackground(pill(0, 0, 0, c));
                    } else if (kind == 1) {
                        btn.setBackground(pill(p.primary, 0, 0, c));
                    } else {
                        btn.setBackground(pill(p.dangerBg, p.dangerBorder, 1, c));
                        btn.setTextColor(p.danger);
                    }
                    click(btn, new Runnable() {
                        public void run() {
                            try {
                                d.dismiss();
                            } catch (Throwable ignored) {
                            }
                            if (cb != null) {
                                cb.onPick(idx);
                            }
                        }
                    });
                    btn.measure(
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                    need += btn.getMeasuredWidth();
                    made[i] = btn;
                }
                need += dp(c, 8) * (labels.length - 1);
                boolean stacked = need > inner;
                if (!stacked) {
                    btnBox.setOrientation(LinearLayout.HORIZONTAL);
                    btnBox.setGravity(Gravity.END);
                }
                for (int i = 0; i < made.length; i++) {
                    if (stacked) {
                        btnBox.addView(made[i], lp(c, -1, -2, 0, i == 0 ? 0 : 8, 0, 0));
                    } else {
                        btnBox.addView(made[i],
                                lp(c, -2, -2, 0, 0, i == made.length - 1 ? 0 : 8, 0));
                    }
                }
            }
            box.addView(btnBox, lp(c, -1, -2));
            wrap.addView(box, new LinearLayout.LayoutParams(bw, -2));
            d.setContentView(wrap);
            Window w = d.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(0x00000000));
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.WRAP_CONTENT);
                w.setGravity(Gravity.CENTER);
                WindowManager.LayoutParams a = w.getAttributes();
                a.dimAmount = 0.48f;
                w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.setAttributes(a);
            }
            d.show();
        } catch (Throwable t) {
        }
    }

    public interface OnOpt {
        void onOpt(int index);
    }

    public static void modalList(Context c, Kona.P p, String title, String body,
                                 String[] labels, String[] subs, String cancel,
                                 final OnOpt cb) {
        try {
            final Dialog d = new Dialog(c, R.style.Theme_KonaTap_Dialog);
            LinearLayout wrap = vbox(c);
            wrap.setGravity(Gravity.CENTER_HORIZONTAL);
            wrap.setPadding(dp(c, 20), dp(c, 20), dp(c, 20), dp(c, 20));

            LinearLayout box = vbox(c);
            box.setBackground(gdStroke(26, p.surfaceLowest, p.outline, 1, c));
            box.setPadding(dp(c, 20), dp(c, 22), dp(c, 20), dp(c, 18));

            TextView h = text(c, title, 17f, p.onSurface, true);
            h.setLineSpacing(dp(c, 4), 1f);
            box.addView(h, lp(c, -1, -2));

            if (body != null && body.length() > 0) {
                TextView b = text(c, body, 13f, p.onSurfaceVar, false);
                b.setLineSpacing(dp(c, 4), 1f);
                box.addView(b, lp(c, -1, -2, 0, 10, 0, 16));
            }

            if (labels != null) {
                for (int i = 0; i < labels.length; i++) {
                    final int idx = i;
                    LinearLayout opt = vbox(c);
                    opt.setBackground(gdStroke(14, p.surfaceLow, p.outline, 1, c));
                    opt.setPadding(dp(c, 13), dp(c, 12), dp(c, 13), dp(c, 12));
                    opt.addView(text(c, labels[i], 13f, p.onSurface, true),
                            lp(c, -1, -2));
                    if (subs != null && i < subs.length && subs[i] != null
                            && subs[i].length() > 0) {
                        TextView s = text(c, subs[i], 11f, p.onSurfaceVar);
                        s.setLineSpacing(dp(c, 3), 1f);
                        opt.addView(s, lp(c, -1, -2, 0, 3, 0, 0));
                    }
                    click(opt, new Runnable() {
                        public void run() {
                            try {
                                d.dismiss();
                            } catch (Throwable ignored) {
                            }
                            if (cb != null) {
                                cb.onOpt(idx);
                            }
                        }
                    });
                    box.addView(opt, lp(c, -1, -2, 0, i == 0 ? 0 : 8, 0, 0));
                }
            }

            if (cancel != null && cancel.length() > 0) {
                TextView cbtn = text(c, cancel, 13f, p.onSurfaceVar, true);
                cbtn.setGravity(Gravity.CENTER);
                cbtn.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
                click(cbtn, new Runnable() {
                    public void run() {
                        try {
                            d.dismiss();
                        } catch (Throwable ignored) {
                        }
                        if (cb != null) {
                            cb.onOpt(-1);
                        }
                    }
                });
                box.addView(cbtn, lp(c, -1, -2, 0, 10, 0, 0));
            }

            int sw = c.getResources().getDisplayMetrics().widthPixels;
            int bw = Math.min(dp(c, 340), Math.max(dp(c, 200), sw - dp(c, 40)));
            wrap.addView(box, new LinearLayout.LayoutParams(bw, -2));
            d.setContentView(wrap);
            Window w = d.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(0x00000000));
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.WRAP_CONTENT);
                w.setGravity(Gravity.CENTER);
                WindowManager.LayoutParams a = w.getAttributes();
                a.dimAmount = 0.48f;
                w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.setAttributes(a);
            }
            d.show();
        } catch (Throwable t) {
        }
    }

    public static void tintInput(EditText e, Kona.P p) {
        if (e == null) {
            return;
        }
        try {
            e.setHighlightColor(alphaOf(p.primary, 0.18f));
        } catch (Throwable ignored) {
        }
        try {
            GradientDrawable g = new GradientDrawable();
            g.setColor(p.primary);
            g.setCornerRadius(dp(e.getContext(), 1));
            g.setSize(Math.max(2, dp(e.getContext(), 2)), dp(e.getContext(), 24));
            e.setTextCursorDrawable(g);
        } catch (Throwable ignored) {
        }
    }

    public static void info(Context c, String title, String body) {
        Kona.P p = Kona.cur(c);
        modal(c, p, title, body, new String[]{"关闭"}, new int[]{1}, null);
    }

    public static class KSwitch extends View {

        public interface OnChange {
            void onChanged(boolean checked);
        }

        private boolean checked;
        private OnChange listener;
        private int trackOff;
        private int trackOn;
        private int thumbOff;
        private int thumbOn;
        private int lineOff;
        private int lineOn;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public KSwitch(Context c, Kona.P p) {
            super(c);
            setPalette(p);
            setClickable(true);
            setFocusable(true);
            setContentDescription("switch");
        }

        public void setPalette(Kona.P p) {
            trackOff = p.surfaceHigh;
            trackOn = p.primary;
            thumbOff = alphaOf(p.onSurfaceVar, 0.7f);
            thumbOn = p.onPrimary;
            lineOff = p.outlineStrong;
            lineOn = p.primary;
            invalidate();
        }

        public void setCheckedSilent(boolean v) {
            if (checked == v) {
                return;
            }
            checked = v;
            invalidate();
        }

        public boolean isChecked() {
            return checked;
        }

        public void setOnChange(OnChange l) {
            listener = l;
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            int w = Kit.dp(getContext(), 48);
            int h = Kit.dp(getContext(), 28);
            setMeasuredDimension(
                    resolveSize(w, wSpec), resolveSize(h, hSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float st = Kit.dp(getContext(), 1.5f);
            RectF r = new RectF(st / 2f, st / 2f, w - st / 2f, h - st / 2f);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(checked ? trackOn : trackOff);
            canvas.drawRoundRect(r, h / 2f, h / 2f, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(st);
            paint.setColor(checked ? lineOn : lineOff);
            canvas.drawRoundRect(r, h / 2f, h / 2f, paint);

            float d = Kit.dp(getContext(), 18);
            float pad = Kit.dp(getContext(), 5);
            float cx = checked ? w - pad - d / 2f : pad + d / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(checked ? thumbOn : thumbOff);
            canvas.drawCircle(cx, h / 2f, d / 2f, paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                return true;
            }
            if (a == MotionEvent.ACTION_UP) {
                checked = !checked;
                invalidate();
                if (listener != null) {
                    listener.onChanged(checked);
                }
                return true;
            }
            return super.onTouchEvent(e);
        }
    }

    public static void separate(LinearLayout box, Context c, int color, float topDp) {
        View v = line(c, color);
        LinearLayout.LayoutParams lp = lp(c, -1, 1, 0, topDp, 0, 0);
        lp.height = Math.max(1, dp(c, 1));
        box.addView(v, lp);
    }

    public static void weight(View v, float w) {
        ViewGroup.LayoutParams p = v.getLayoutParams();
        if (p instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) p).weight = w;
            ((LinearLayout.LayoutParams) p).width = 0;
            v.setLayoutParams(p);
        }
    }
}
