package com.mcpmate.bridge;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Seg extends FrameLayout {

    public interface OnPick {
        void onPick(int index);
    }

    private final Context ctx;
    private final int n;
    private final LinearLayout row;
    private final LinearLayout[] items;
    private final TextView[] labels;
    private final ImageView[] icons;
    private final GradientDrawable thumb = new GradientDrawable();
    private final PathInterpolator ease = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private int sel;
    private float pos;
    private int fillOn = 0xFF000000;
    private int strokeOn = 0;
    private int textOn = 0xFF000000;
    private int textOff = 0xFF808080;
    private int iconOn = 0xFF000000;
    private int iconOff = 0xFF808080;
    private OnPick pick;
    private ValueAnimator anim;

    public Seg(Context c, String[] names, int[] iconRes, int selected,
               float textSize, int padV) {
        super(c);
        ctx = c;
        n = names == null ? 1 : names.length;
        sel = Math.max(0, Math.min(n - 1, selected));
        pos = sel;

        setPadding(Kit.dp(c, 5), Kit.dp(c, 5), Kit.dp(c, 5), Kit.dp(c, 5));
        setClipToPadding(false);

        thumb.setShape(GradientDrawable.RECTANGLE);
        thumb.setCornerRadius(Kit.dp(c, 15));

        row = Kit.hbox(c);
        items = new LinearLayout[n];
        labels = new TextView[n];
        icons = new ImageView[n];

        for (int i = 0; i < n; i++) {
            final int idx = i;
            LinearLayout it = Kit.hbox(c);
            it.setGravity(Gravity.CENTER);
            it.setPadding(Kit.dp(c, 8), Kit.dp(c, padV), Kit.dp(c, 8), Kit.dp(c, padV));

            if (iconRes != null && i < iconRes.length && iconRes[i] != 0) {
                ImageView iv = new ImageView(c);
                iv.setImageResource(iconRes[i]);
                it.addView(iv, Kit.lp(c, 15, 15, 0, 0, 7, 0));
                icons[i] = iv;
            }

            TextView tv = Kit.text(c, names[i], textSize, textOff, true);
            tv.setGravity(Gravity.CENTER);
            tv.setSingleLine(true);
            it.addView(tv, Kit.lp(c, -2, -2));
            labels[i] = tv;

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2);
            lp.weight = 1f;
            if (i > 0) {
                lp.leftMargin = Kit.dp(c, 4);
            }
            row.addView(it, lp);
            items[i] = it;

            Kit.click(it, new Runnable() {
                public void run() {
                    pick(idx);
                }
            });
        }

        addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        applyColors();
    }

    public void setStyle(int fillOn, int strokeOn, int textOn, int textOff,
                         int iconOn, int iconOff) {
        this.fillOn = fillOn;
        this.strokeOn = strokeOn;
        this.textOn = textOn;
        this.textOff = textOff;
        this.iconOn = iconOn;
        this.iconOff = iconOff;
        applyColors();
        invalidate();
    }

    public void setOnPick(OnPick l) {
        pick = l;
    }

    public int selected() {
        return sel;
    }

    private void pick(final int i) {
        if (i < 0 || i >= n || i == sel) {
            return;
        }
        sel = i;
        final float from = pos;
        final float to = i;
        if (anim != null) {
            anim.cancel();
        }
        if (getWidth() <= 0) {
            pos = to;
            applyColors();
            invalidate();
            if (pick != null) {
                pick.onPick(i);
            }
            return;
        }
        final ValueAnimator a = ValueAnimator.ofFloat(from, to);
        a.setDuration(280);
        a.setInterpolator(ease);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator va) {
                pos = (Float) va.getAnimatedValue();
                applyColors();
                invalidate();
            }
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator which) {
                if (which != a) {
                    return;
                }
                pos = to;
                applyColors();
                invalidate();
                if (pick != null) {
                    pick.onPick(i);
                }
            }
        });
        anim = a;
        a.start();
    }

    private void applyColors() {
        for (int i = 0; i < n; i++) {
            float w = 1f - Math.abs(pos - i);
            if (w < 0f) {
                w = 0f;
            }
            if (w > 1f) {
                w = 1f;
            }
            if (labels[i] != null) {
                labels[i].setTextColor(blend(textOff, textOn, w));
            }
            if (icons[i] != null) {
                icons[i].setImageTintList(
                        ColorStateList.valueOf(blend(iconOff, iconOn, w)));
            }
        }
    }

    private static int blend(int a, int b, float t) {
        if (t <= 0f) {
            return a;
        }
        if (t >= 1f) {
            return b;
        }
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >> 16) & 0xFF;
        int ag = (a >> 8) & 0xFF;
        int ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >> 16) & 0xFF;
        int bg = (b >> 8) & 0xFF;
        int bb = b & 0xFF;
        int ca = Math.round(aa + (ba - aa) * t);
        int cr = Math.round(ar + (br - ar) * t);
        int cg = Math.round(ag + (bg - ag) * t);
        int cb = Math.round(ab + (bb - ab) * t);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (n > 1 && row != null && items[0] != null && items[0].getWidth() > 0) {
            int i0 = (int) Math.floor(pos);
            if (i0 < 0) {
                i0 = 0;
            }
            if (i0 > n - 1) {
                i0 = n - 1;
            }
            int i1 = Math.min(n - 1, i0 + 1);
            float f = pos - i0;
            if (f < 0f) {
                f = 0f;
            }
            if (f > 1f) {
                f = 1f;
            }
            View a = items[i0];
            View b = items[i1];
            int ox = row.getLeft();
            int oy = row.getTop();
            int l = Math.round(a.getLeft() + (b.getLeft() - a.getLeft()) * f) + ox;
            int r = Math.round(a.getRight() + (b.getRight() - a.getRight()) * f) + ox;
            int t = a.getTop() + oy;
            int bt = a.getBottom() + oy;
            thumb.setBounds(l, t, r, bt);
            thumb.setColor(fillOn);
            if (strokeOn != 0) {
                thumb.setStroke(Math.max(1, Kit.dp(ctx, 1)), strokeOn);
            } else {
                thumb.setStroke(0, 0);
            }
            thumb.draw(canvas);
        }
        super.dispatchDraw(canvas);
    }
}
