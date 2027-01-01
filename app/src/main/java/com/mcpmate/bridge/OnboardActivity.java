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
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OnboardActivity extends Activity {

    private interface Act {
        void run();
    }

    private static final int STEPS = 4;

    private LinearLayout root;
    private int step;
    private boolean agreed;

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            Config.init(this);
        } catch (Throwable t) {
            Log.add("引导页配置失败: " + t);
        }
        agreed = Config.isAgreed();
        buildRoot();
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            render();
        } catch (Throwable t) {
            Log.add("引导页 onResume 失败: " + t);
        }
    }

    private void buildRoot() {
        Kona.P p = Kona.cur(this);
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(p.surface));
        } catch (Throwable ignored) {
        }
        root = Kit.vbox(this);
        root.setPadding(Kit.dp(this, 22), Kit.dp(this, 22),
                Kit.dp(this, 22), Kit.dp(this, 18));
        setContentView(root);
    }

    private void render() {
        if (root == null) {
            return;
        }
        final Kona.P p = Kona.cur(this);
        Kit.bars(this, p);
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(p.surface));
        } catch (Throwable ignored) {
        }
        root.removeAllViews();

        root.addView(bars(p), Kit.lp(this, -1, -2, 0, 0, 0, 18));

        LinearLayout center = Kit.vbox(this);
        center.setGravity(Gravity.CENTER_VERTICAL);
        center.setPadding(0, Kit.dp(this, 8), 0, Kit.dp(this, 22));
        buildStep(p, center);
        root.addView(center,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(actions(p), Kit.lp(this, -1, -2, 0, 12, 0, 0));
    }

    private View bars(Kona.P p) {
        LinearLayout row = Kit.hbox(this);
        LinearLayout seg = Kit.hbox(this);
        for (int i = 0; i < STEPS; i++) {
            View b = new View(this);
            b.setBackground(Kit.gd(2, i <= step ? p.primary : p.surfaceHigh, this));
            LinearLayout.LayoutParams blp =
                    new LinearLayout.LayoutParams(0, Kit.dp(this, 4));
            blp.weight = 1;
            if (i > 0) {
                blp.leftMargin = Kit.dp(this, 6);
            }
            seg.addView(b, blp);
        }
        LinearLayout.LayoutParams slp =
                new LinearLayout.LayoutParams(0, -2);
        slp.weight = 1;
        row.addView(seg, slp);
        return row;
    }

    private void iconBox(LinearLayout parent, Kona.P p, int res, String tag) {
        FrameLayout box = new FrameLayout(this);
        box.setBackground(Kit.gd(22, p.primaryContainer, this));
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setImageTintList(ColorStateList.valueOf(p.onPrimaryContainer));
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(
                Kit.dp(this, 26), Kit.dp(this, 26));
        ilp.gravity = Gravity.CENTER;
        box.addView(iv, ilp);
        parent.addView(box, Kit.lp(this, 68, 68, 0, 0, 0, 22));

        TextView t = Kit.text(this, tag, 11.5f, p.onSurfaceVar, true);
        t.setLetterSpacing(0.03f);
        parent.addView(t, Kit.lp(this, -2, -2, 0, 0, 0, 6));
    }

    private void head(LinearLayout parent, Kona.P p, String title, String desc) {
        TextView h = Kit.text(this, title, 25f, p.onSurface, true);
        h.setLetterSpacing(-0.02f);
        h.setLineSpacing(Kit.dp(this, 5), 1f);
        parent.addView(h, Kit.lp(this, -1, -2, 0, 0, 0, 10));

        TextView d = Kit.text(this, desc, 13.5f, p.onSurfaceVar);
        d.setLineSpacing(Kit.dp(this, 8), 1f);
        parent.addView(d, Kit.lp(this, -1, -2, 0, 0, 0, 22));
    }

    private void buildStep(Kona.P p, LinearLayout c) {
        if (step == 0) {
            iconBox(c, p, R.drawable.ic_shield, "第 1 / " + STEPS + " 步");
            head(c, p, "欢迎使用 KonaTap",
                    "使用前请确认并同意《用户协议 · 免责声明 · 隐私政策》。"
                            + "所有屏幕控制均在本地完成，可通过常驻急停球随时中断。");
            c.addView(agreeBox(p), Kit.lp(this, -1, -2));
        } else if (step == 1) {
            iconBox(c, p, R.drawable.ic_person, "第 2 / " + STEPS + " 步");
            head(c, p, "开启无障碍服务",
                    "KonaTap 需要无障碍服务以读取屏幕内容并执行操作。"
                            + "未开启时无法使用屏幕读取与自动化操作。");
        } else if (step == 2) {
            iconBox(c, p, R.drawable.ic_star, "第 3 / " + STEPS + " 步 · 可选");
            head(c, p, "开启兼容模式",
                    "部分应用或系统可能限制无障碍读取。可开启「KonaTap 兼容模式」"
                            + "提升稳定性；如无需要可跳过。");
        } else {
            iconBox(c, p, R.drawable.ic_vscreen, "第 4 / " + STEPS + " 步 · 虚拟屏需要");
            head(c, p, "授权 Shizuku",
                    "如需在后台独立虚拟屏中运行 AI（不占用当前屏幕），"
                            + "请授权 Shizuku。仅使用标准模式也可先进入控制台。");
        }
    }

    private View agreeBox(final Kona.P p) {
        LinearLayout box = Kit.hbox(this);
        box.setBackground(Kit.gdStroke(16, p.surfaceLow, p.outline, 1, this));
        box.setPadding(Kit.dp(this, 14), Kit.dp(this, 14),
                Kit.dp(this, 14), Kit.dp(this, 14));
        box.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout tick = new FrameLayout(this);
        tick.setBackground(agreed
                ? Kit.gdStroke(4, p.primary, p.primary, 1, this)
                : Kit.gdStroke(4, p.surfaceLowest, p.outlineStrong, 1.5f, this));
        if (agreed) {
            ImageView ck = new ImageView(this);
            ck.setImageResource(R.drawable.ic_check);
            ck.setImageTintList(ColorStateList.valueOf(p.onPrimary));
            FrameLayout.LayoutParams klp = new FrameLayout.LayoutParams(
                    Kit.dp(this, 14), Kit.dp(this, 14));
            klp.gravity = Gravity.CENTER;
            tick.addView(ck, klp);
        }
        box.addView(tick, Kit.lp(this, 18, 18, 0, 0, 11, 0));

        SpannableString ss = new SpannableString("我已阅读并同意用户协议与隐私政策");
        int start = 7;
        ss.setSpan(new ClickableSpan() {
            public void onClick(View w) {
                showTerms();
            }

            public void updateDrawState(TextPaint ds) {
                ds.setColor(p.onSurface);
                ds.setTypeface(Typeface.DEFAULT_BOLD);
                ds.setUnderlineText(true);
            }
        }, start, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        TextView text = Kit.text(this, "", 13f, p.onSurface);
        text.setText(ss);
        text.setMovementMethod(LinkMovementMethod.getInstance());
        text.setHighlightColor(0x00000000);
        text.setLineSpacing(Kit.dp(this, 5), 1f);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2);
        tlp.weight = 1;
        box.addView(text, tlp);

        Kit.click(box, new Runnable() {
            public void run() {
                agreed = !agreed;
                Config.setAgreed(agreed);
                render();
            }
        });
        return box;
    }

    private TextView primary(String label, boolean enabled, final Act act) {
        Kona.P p = Kona.cur(this);
        TextView t = Kit.text(this, label, 14.5f, p.onPrimary, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Kit.rippleBgReturn(Kit.pill(p.primary, 0, 0, this),
                Kit.alphaOf(p.onPrimary, 0.2f)));
        t.setPadding(Kit.dp(this, 18), Kit.dp(this, 14),
                Kit.dp(this, 18), Kit.dp(this, 14));
        t.setAlpha(enabled ? 1f : 0.35f);
        if (enabled) {
            Kit.click(t, new Runnable() {
                public void run() {
                    act.run();
                }
            });
        }
        return t;
    }

    private TextView quiet(String label, final Act act) {
        Kona.P p = Kona.cur(this);
        TextView t = Kit.text(this, label, 13f, p.onSecondaryContainer, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Kit.rippleBgReturn(Kit.pill(p.secondaryContainer, 0, 0, this),
                Kit.alphaOf(p.onSurface, 0.1f)));
        t.setPadding(Kit.dp(this, 16), Kit.dp(this, 12),
                Kit.dp(this, 16), Kit.dp(this, 12));
        Kit.click(t, new Runnable() {
            public void run() {
                act.run();
            }
        });
        return t;
    }

    private View actions(Kona.P p) {
        LinearLayout box = Kit.vbox(this);

        if (step == 0) {
            box.addView(primary("继续", agreed, new Act() {
                public void run() {
                    step = 1;
                    render();
                }
            }), Kit.lp(this, -1, -2));
        } else if (step == 1) {
            final boolean on = a11yOn();
            box.addView(primary(on ? "已开启，继续" : "去开启无障碍", true, new Act() {
                public void run() {
                    if (!a11yOn()) {
                        try {
                            startActivity(new Intent(
                                    Settings.ACTION_ACCESSIBILITY_SETTINGS));
                        } catch (Throwable t) {
                            toast("无法跳转至设置");
                        }
                        toast("请在系统设置中开启「KonaTap」无障碍服务");
                        return;
                    }
                    step = 2;
                    render();
                }
            }), Kit.lp(this, -1, -2));
        } else if (step == 2) {
            final boolean on = compatOn();
            box.addView(primary(on ? "已开启，继续" : "去开启兼容模式", true, new Act() {
                public void run() {
                    if (!compatOn()) {
                        try {
                            startActivity(new Intent(
                                    Settings.ACTION_ACCESSIBILITY_SETTINGS));
                        } catch (Throwable t) {
                            toast("无法跳转至设置");
                        }
                        toast("请在系统设置中开启「KonaTap 兼容模式」");
                        return;
                    }
                    step = 3;
                    render();
                }
            }), Kit.lp(this, -1, -2));
            box.addView(quiet("暂不开启，下一步", new Act() {
                public void run() {
                    step = 3;
                    render();
                }
            }), Kit.lp(this, -1, -2, 0, 9, 0, 0));
        } else {
            final boolean granted = VdMgr.hasPerm();
            box.addView(quiet(granted ? "Shizuku 已授权" : "授权 Shizuku", new Act() {
                public void run() {
                    if (!VdMgr.shizukuAlive()) {
                        toast("Shizuku 未运行，请先启动 Shizuku");
                        return;
                    }
                    if (VdMgr.hasPerm()) {
                        toast("Shizuku 已授权");
                        return;
                    }
                    VdMgr.requestPerm();
                }
            }), Kit.lp(this, -1, -2));
            box.addView(primary("进入控制台", true, new Act() {
                public void run() {
                    finishOnboard();
                }
            }), Kit.lp(this, -1, -2, 0, 9, 0, 0));
        }
        return box;
    }

    private void finishOnboard() {
        Config.setAgreed(true);
        Setup.mark(OnboardActivity.this);
        goMain();
    }

    private void goMain() {
        try {
            startActivity(new Intent(this, MainActivity.class));
        } catch (Throwable ignored) {
        }
        finish();
    }

    private void showTerms() {
        Kona.P p = Kona.cur(this);
        Kit.modal(this, p, "用户协议 · 免责声明 · 隐私政策", Kit.TERMS,
                new String[]{"我已了解"}, new int[]{1},
                new Kit.OnModal() {
                    public void onPick(int i) {
                        agreed = true;
                        Config.setAgreed(true);
                        render();
                    }
                });
    }

    private boolean a11yOn() {
        if (Ui.ready()) {
            return true;
        }
        try {
            String s = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (s == null) {
                return false;
            }
            String full = getPackageName() + "/" + A11ySvc.class.getName();
            for (String one : s.split(":")) {
                String v = one.trim();
                if (v.equalsIgnoreCase(full)) {
                    return true;
                }
                if (v.equalsIgnoreCase(getPackageName() + "/.A11ySvc")) {
                    return true;
                }
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    private boolean compatOn() {
        try {
            return com.google.android.accessibility.selecttospeak.SelectToSpeakService
                    .isEnabled(this);
        } catch (Throwable t) {
            return false;
        }
    }

    private void toast(String s) {
        Kit.toast(this, s);
    }
}
