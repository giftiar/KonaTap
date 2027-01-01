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
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class ThemeSheet {

    private ThemeSheet() {
    }

    public static void open(final Activity a, final Runnable after) {
        final Kona.P p = Kona.cur(a);
        final boolean dark = p.dark;
        final Dialog d = new Dialog(a, R.style.Theme_KonaTap_Dialog);

        LinearLayout root = Kit.vbox(a);
        root.setPadding(0, Kit.dp(a, 16), 0, 0);

        LinearLayout sheet = Kit.vbox(a);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(p.surfaceLowest);
        float r = Kit.dp(a, 26);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        bg.setStroke(Math.max(1, Kit.dp(a, 1)), p.outline);
        sheet.setBackground(bg);
        sheet.setPadding(Kit.dp(a, 16), Kit.dp(a, 12), Kit.dp(a, 16), Kit.dp(a, 20));

        View grab = new View(a);
        grab.setBackground(Kit.gd(2, p.outlineStrong, a));
        LinearLayout.LayoutParams glp = Kit.lp(a, 36, 4);
        glp.gravity = Gravity.CENTER_HORIZONTAL;
        sheet.addView(grab, glp);

        LinearLayout head = Kit.hbox(a);
        head.setPadding(0, Kit.dp(a, 14), 0, Kit.dp(a, 12));

        LinearLayout titles = Kit.vbox(a);
        titles.addView(Kit.text(a, "主题切换", 16f, p.onSurface, true),
                Kit.lp(a, -2, -2));
        titles.addView(Kit.text(a, "", 11.5f, p.onSurfaceVar),
                Kit.lp(a, -2, -2, 0, 2, 0, 0));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2);
        tlp.weight = 1;
        head.addView(titles, tlp);

        LinearLayout seg = Kit.hbox(a);
        seg.setBackground(Kit.gdStroke(999, p.surfaceLow, p.outline, 1, a));
        seg.setPadding(Kit.dp(a, 3), Kit.dp(a, 3), Kit.dp(a, 3), Kit.dp(a, 3));

        seg.addView(segBtn(a, p, "浅色", !dark, d, 1, after), Kit.lp(a, -2, -2));
        seg.addView(segBtn(a, p, "深色", dark, d, 2, after), Kit.lp(a, -2, -2, 2, 0, 0, 0));
        head.addView(seg, Kit.lp(a, -2, -2));
        sheet.addView(head, Kit.lp(a, -1, -2));

        int cur = Kona.index();
        for (int row = 0; row < 5; row++) {
            LinearLayout line = Kit.hbox(a);
            line.setGravity(Gravity.TOP);
            for (int col = 0; col < 2; col++) {
                int i = row * 2 + col;
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2);
                clp.weight = 1;
                if (col == 1) {
                    clp.leftMargin = Kit.dp(a, 9);
                }
                if (row > 0) {
                    clp.topMargin = Kit.dp(a, 9);
                }
                line.addView(themeCard(a, p, i, i == cur, d, after), clp);
            }
            sheet.addView(line, Kit.lp(a, -1, -2));
        }

        root.addView(sheet, Kit.lp(a, -1, -2));
        d.setContentView(root);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setWindowAnimations(R.style.KonaSheetAnim);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.dimAmount = 0.36f;
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setAttributes(lp);
        }
        d.show();
    }

    private static TextView segBtn(final Activity a, Kona.P p, String label,
                                   boolean active, final Dialog d,
                                   final int appearance, final Runnable after) {
        TextView t = Kit.text(a, label, 11.5f,
                active ? p.onPrimary : p.onSurfaceVar, true);
        t.setPadding(Kit.dp(a, 10), Kit.dp(a, 5), Kit.dp(a, 10), Kit.dp(a, 5));
        t.setBackground(active ? Kit.pill(p.primary, 0, 0, a) : Kit.pill(0, 0, 0, a));
        if (!active) {
            Kit.click(t, new Runnable() {
                public void run() {
                    Config.setAppearance(appearance);
                    try {
                        d.dismiss();
                    } catch (Throwable ignored) {
                    }
                    Kit.repaint(a);
                    if (after != null) {
                        after.run();
                    }
                    open(a, after);
                }
            });
        }
        return t;
    }

    private static View themeCard(final Activity a, final Kona.P p, final int idx,
                                  boolean active, final Dialog d, final Runnable after) {
        LinearLayout card = Kit.vbox(a);
        card.setPadding(Kit.dp(a, 12), Kit.dp(a, 11), Kit.dp(a, 12), Kit.dp(a, 11));
        card.setBackground(active
                ? Kit.gdStroke(16, p.surfaceLowest, p.primary, 1.5f, a)
                : Kit.gdStroke(16, p.surfaceLow, p.outline, 1.5f, a));

        LinearLayout top = Kit.hbox(a);
        LinearLayout dots = Kit.hbox(a);
        int[] sw = p.dark ? Kona.SWATCH_DARK[idx] : Kona.SWATCH_LIGHT[idx];
        for (int i = 0; i < sw.length; i++) {
            View dot = new View(a);
            dot.setBackground(Kit.ovalRing(sw[i], 0x40808080, 1, a));
            dots.addView(dot, Kit.lp(a, 16, 16, 0, 0, 4, 0));
        }
        top.addView(dots, Kit.lp(a, -2, -2));
        View sp = new View(a);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, 1);
        slp.weight = 1;
        top.addView(sp, slp);
        TextView num = Kit.text(a, Kona.IDX[idx], 10f, p.onSurfaceVar, true);
        num.setTypeface(android.graphics.Typeface.MONOSPACE);
        num.setAlpha(0.7f);
        top.addView(num, Kit.lp(a, -2, -2));
        card.addView(top, Kit.lp(a, -1, -2));

        card.addView(Kit.text(a, Kona.NAMES[idx], 13f, p.onSurface, true),
                Kit.lp(a, -1, -2, 0, 8, 0, 0));
        card.addView(Kit.text(a, Kona.DESCS[idx], 10.5f, p.onSurfaceVar),
                Kit.lp(a, -1, -2, 0, 2, 0, 0));

        Kit.click(card, new Runnable() {
            public void run() {
                Config.setTheme(idx);
                try {
                    d.dismiss();
                } catch (Throwable ignored) {
                }
                Kit.repaint(a);
                Kit.toast(a, "已切换配色：" + Kona.IDX[idx] + " " + Kona.NAMES[idx]);
                if (after != null) {
                    after.run();
                }
            }
        });
        return card;
    }
}
