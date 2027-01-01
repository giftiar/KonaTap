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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;

public class MainActivity extends Activity {

    private interface Act {
        void run();
    }

    private ScrollView scroll;
    private LinearLayout box;
    private boolean loading;
    private String lastSig;
    private boolean readinessOpen = true;
    private boolean logOpen = false;
    private LinearLayout logBody;
    private ImageView logChev;
    private LinearLayout readyBody;
    private ImageView readyChev;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            Config.init(this);
        } catch (Throwable ignored) {
        }
        try {
            if (!Setup.done(this)) {
                goOnboard();
                return;
            }
            buildRoot();
            render();
            enforce();
        } catch (Throwable t) {
            Log.add("启动异常: " + t);
            Kit.toast(this, "启动异常: " + t);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (box == null) {
                return;
            }
            if (sig().equals(lastSig)) {
                return;
            }
            render();
        } catch (Throwable t) {
            Log.add("onResume 异常: " + t);
        }
    }

    private String sig() {
        return Kona.index() + "|" + Config.getAppearance()
                + "|" + (BridgeService.running ? 1 : 0)
                + "|" + (Config.isPaused() ? 1 : 0)
                + "|" + (Config.isVdMode() ? 1 : 0)
                + "|" + Config.getToken()
                + "|" + Config.getPortLocal() + "|" + Config.getPortLan()
                + "|" + (Config.isLan() ? 1 : 0)
                + "|" + (Ui.ready() ? 1 : 0)
                + "|" + (VdMgr.hasPerm() ? 1 : 0)
                + "|" + (compatOn() ? 1 : 0);
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        try {
            if (box != null) {
                render();
            }
        } catch (Throwable ignored) {
        }
    }

    private void buildRoot() {
        Kona.P p = Kona.cur(this);
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(p.surface));
        } catch (Throwable ignored) {
        }
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        box = Kit.vbox(this);
        box.setPadding(Kit.dp(this, 18), Kit.dp(this, 8),
                Kit.dp(this, 18), Kit.dp(this, 88));
        scroll.addView(box, new FrameLayout.LayoutParams(-1, -2));
        setContentView(scroll);
    }

    private void render() {
        if (box == null) {
            return;
        }
        Kona.P p = Kona.cur(this);
        Kit.bars(this, p);
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(p.surface));
        } catch (Throwable ignored) {
        }
        final int sy = scroll.getScrollY();
        box.removeAllViews();
        try {
            box.addView(header(p), Kit.lp(this, -1, -2));
            box.addView(heroCard(p), Kit.lp(this, -1, -2, 0, 20, 0, 0));
            box.addView(section(p, "运行模式"), Kit.lp(this, -1, -2, 0, 20, 0, 8));
            box.addView(modeSwitch(p), Kit.lp(this, -1, -2));
            box.addView(readiness(p), Kit.lp(this, -1, -2, 0, 14, 0, 0));
            box.addView(section(p, "连接"), Kit.lp(this, -1, -2, 0, 22, 0, 8));
            box.addView(connCard(p), Kit.lp(this, -1, -2));
            box.addView(section(p, "运行日志"), Kit.lp(this, -1, -2, 0, 22, 0, 8));
            box.addView(logCard(p), Kit.lp(this, -1, -2));
        } catch (Throwable t) {
            Log.add("渲染异常: " + t);
        }
        lastSig = sig();
        scroll.post(new Runnable() {
            public void run() {
                scroll.scrollTo(0, sy);
            }
        });
    }

    private void later(final int ms) {
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                    new Runnable() {
                        public void run() {
                            render();
                        }
                    }, ms);
        } catch (Throwable ignored) {
        }
    }

    private TextView section(Kona.P p, String s) {
        TextView t = Kit.text(this, s, 11.5f, p.onSurfaceVar, true);
        t.setPadding(Kit.dp(this, 4), 0, Kit.dp(this, 4), 0);
        t.setLetterSpacing(0.03f);
        return t;
    }

    private View iconButton(int res, Kona.P p, boolean surface, final Act act) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable bg = surface
                ? Kit.ovalRing(p.surfaceLowest, p.outline, 1, this)
                : Kit.oval(0x00000000);
        Kit.rippleBg(f, bg, Kit.alphaOf(p.onSurface, 0.08f));
        if (surface) {
            Kit.shadow(f, 1);
        }
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setImageTintList(ColorStateList.valueOf(p.onSurface));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Kit.dp(this, 18), Kit.dp(this, 18));
        lp.gravity = Gravity.CENTER;
        f.addView(iv, lp);
        Kit.click(f, new Runnable() {
            public void run() {
                act.run();
            }
        });
        return f;
    }

    private View header(Kona.P p) {
        LinearLayout row = Kit.hbox(this);

        LinearLayout brand = Kit.hbox(this);
        FrameLayout mark = new FrameLayout(this);
        mark.setBackground(Kit.gd(12, p.primary, this));
        ImageView mi = new ImageView(this);
        mi.setImageResource(R.drawable.ic_brand);
        mi.setImageTintList(ColorStateList.valueOf(p.onPrimary));
        FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(
                Kit.dp(this, 20), Kit.dp(this, 20));
        mlp.gravity = Gravity.CENTER;
        mark.addView(mi, mlp);
        brand.addView(mark, Kit.lp(this, 38, 38, 0, 0, 11, 0));

        brand.addView(Kit.text(this, Config.getName(), 21f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        brand.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, -2);
        blp.weight = 1;
        row.addView(brand, blp);

        row.addView(iconButton(R.drawable.ic_theme, p, true, new Act() {
            public void run() {
                ThemeSheet.open(MainActivity.this, new Runnable() {
                    public void run() {
                        render();
                    }
                });
            }
        }), Kit.lp(this, 40, 40, 0, 0, 8, 0));

        row.addView(iconButton(R.drawable.ic_gear, p, true, new Act() {
            public void run() {
                try {
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                } catch (Throwable t) {
                    Kit.toast(MainActivity.this, "无法跳转至设置");
                }
            }
        }), Kit.lp(this, 40, 40));

        row.setPadding(Kit.dp(this, 2), Kit.dp(this, 8), Kit.dp(this, 2), Kit.dp(this, 18));
        return row;
    }

    private View heroCard(Kona.P p) {
        boolean running = BridgeService.running;
        boolean paused = Config.isPaused();

        LinearLayout card = Kit.vbox(this);
        card.setBackground(Kit.gdStroke(28, p.surfaceLowest, p.outline, 1, this));
        card.setPadding(Kit.dp(this, 20), Kit.dp(this, 22),
                Kit.dp(this, 20), Kit.dp(this, 18));
        Kit.shadow(card, 1);

        LinearLayout st = Kit.hbox(this);
        View dot = new View(this);
        GradientDrawable d;
        if (running && !paused) {
            d = Kit.ovalRing(p.primary, p.primaryContainer, 3, this);
        } else if (running) {
            d = Kit.ovalRing(p.onSurfaceVar, p.surfaceHigh, 3, this);
        } else {
            d = Kit.oval(Kit.alphaOf(p.onSurfaceVar, 0.32f));
        }
        dot.setBackground(d);
        st.addView(dot, Kit.lp(this, 14, 14, 0, 0, 10, 0));

        String status;
        String title;
        String hint;
        if (!running) {
            status = "MCP 服务未启动";
            title = "已停止";
            hint = "开启右侧开关以启动本地 MCP 服务";
        } else if (paused) {
            status = "急停拦截中";
            title = "已暂停";
            hint = "AI 非只读操作已拦截，点击悬浮急停球或通知恢复";
        } else {
            status = "MCP 服务运行中";
            title = "运行中";
            hint = Config.isVdMode()
                    ? "虚拟屏已就绪"
                    : "无障碍已就绪 · 等待 AI 发起操作";
        }

        st.addView(Kit.text(this, status, 12.5f,
                        running && !paused ? p.onSurface : p.onSurfaceVar, true),
                Kit.lp(this, -2, -2));
        card.addView(st, Kit.lp(this, -1, -2));

        card.addView(Kit.text(this, title, 25f, p.onSurface, true),
                Kit.lp(this, -1, -2, 0, 14, 0, 6));

        TextView h = Kit.text(this, hint, 12.5f, p.onSurfaceVar);
        h.setLineSpacing(Kit.dp(this, 4), 1f);
        card.addView(h, Kit.lp(this, -1, -2, 0, 0, 0, 16));

        card.addView(Kit.line(this, p.outline), Kit.lp(this, -1, 1, 0, 0, 0, 14));

        LinearLayout swRow = Kit.hbox(this);
        TextView lbl = Kit.text(this, "启用本地 MCP 服务", 13.5f, p.onSurface, true);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, -2);
        llp.weight = 1;
        swRow.addView(lbl, llp);

        Kit.KSwitch sw = new Kit.KSwitch(this, p);
        sw.setCheckedSilent(running);
        sw.setOnChange(new Kit.KSwitch.OnChange() {
            public void onChanged(boolean checked) {
                if (loading) {
                    return;
                }
                onToggleService(checked);
            }
        });
        swRow.addView(sw, Kit.lp(this, 48, 28));
        card.addView(swRow, Kit.lp(this, -1, -2));
        return card;
    }

    private void onToggleService(boolean on) {
        if (!on) {
            Config.setEnabled(false);
            try {
                BridgeService.stop(this);
            } catch (Throwable ignored) {
            }
            later(300);
            return;
        }
        if (!Ui.ready()) {
            Config.setEnabled(false);
            askA11y();
            render();
            return;
        }
        if (!StopBar.canDraw(this)) {
            Config.setEnabled(false);
            askOverlay();
            render();
            return;
        }
        Config.setEnabled(true);
        if (Config.isVdMode()) {
            askOrient();
        } else {
            try {
                BridgeService.start(this);
            } catch (Throwable t) {
                Log.add("启动服务异常: " + t);
            }
        }
        later(400);
    }

    private void askA11y() {
        Kona.P p = Kona.cur(this);
        String body = Config.isVdMode()
                ? "KonaTap需要Shizuku权限负责创建虚拟屏和操作，无障碍服务负责读取节点。"
                : "KonaTap 需要无障碍服务以读取屏幕内容并执行操作。";
        Kit.modal(this, p, "请开启无障碍权限", body,
                new String[]{"取消", "去开启"}, new int[]{0, 1},
                new Kit.OnModal() {
                    public void onPick(int i) {
                        if (i == 1) {
                            openA11y();
                        }
                    }
                });
    }

    private void askOverlay() {
        Kona.P p = Kona.cur(this);
        Kit.modal(this, p, "请开启显示在其他应用上层权限",
                "急停悬浮球是必需的紧急停止入口，未开启时无法使用本应用。",
                new String[]{"取消", "去授权"}, new int[]{0, 1},
                new Kit.OnModal() {
                    public void onPick(int i) {
                        if (i == 1) {
                            openOverlay();
                        } else {
                            finishAffinity();
                        }
                    }
                });
    }

    private View modeSwitch(Kona.P p) {
        Seg seg = new Seg(this, new String[]{"标准模式", "虚拟屏模式"},
                new int[]{R.drawable.ic_phone, R.drawable.ic_vscreen},
                Config.isVdMode() ? 1 : 0, 13.5f, 13);
        seg.setBackground(Kit.gdStroke(20, p.surfaceLow, p.outline, 1, this));
        seg.setStyle(p.primaryContainer, p.outline, p.onPrimaryContainer,
                p.onSurfaceVar, p.onPrimaryContainer, p.onSurfaceVar);
        seg.setOnPick(new Seg.OnPick() {
            public void onPick(int i) {
                boolean vd = i == 1;
                if (vd == Config.isVdMode()) {
                    return;
                }
                Config.setVdMode(vd);
                try {
                    BridgeService.applyMode(MainActivity.this);
                } catch (Throwable ignored) {
                }
                Kit.toast(MainActivity.this, "已切换，MCP 服务需重启");
                render();
            }
        });
        return seg;
    }

    private boolean compatOn() {
        try {
            return com.google.android.accessibility.selecttospeak.SelectToSpeakService
                    .isEnabled(this);
        } catch (Throwable t) {
            return false;
        }
    }

    private View readiness(Kona.P p) {
        boolean a11y = Ui.ready();
        boolean sh = VdMgr.hasPerm();
        boolean ready = a11y && (!Config.isVdMode() || sh);

        LinearLayout card = Kit.vbox(this);
        card.setBackground(Kit.gdStroke(20, p.surfaceLowest, p.outline, 1, this));

        LinearLayout head = Kit.hbox(this);
        head.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));

        ImageView sh1 = new ImageView(this);
        sh1.setImageResource(R.drawable.ic_shield);
        sh1.setImageTintList(ColorStateList.valueOf(p.onSurface));
        head.addView(sh1, Kit.lp(this, 15, 15, 0, 0, 9, 0));
        head.addView(Kit.text(this, "运行环境", 13f, p.onSurface, true),
                Kit.lp(this, -2, -2, 0, 0, 9, 0));

        TextView badge = Kit.text(this, ready ? "已就绪" : "需授权", 11f,
                ready ? p.ok : p.warn, true);
        badge.setBackground(Kit.pill(ready ? p.okBg : p.warnBg, 0, 0, this));
        badge.setPadding(Kit.dp(this, 8), Kit.dp(this, 3),
                Kit.dp(this, 8), Kit.dp(this, 3));
        head.addView(badge, Kit.lp(this, -2, -2));

        View sp = new View(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, 1);
        slp.weight = 1;
        head.addView(sp, slp);

        ImageView chev = new ImageView(this);
        chev.setImageResource(R.drawable.ic_chev_down);
        chev.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
        chev.setRotation(readinessOpen ? 180f : 0f);
        head.addView(chev, Kit.lp(this, 15, 15));
        readyChev = chev;

        Kit.click(head, new Runnable() {
            public void run() {
                readinessOpen = !readinessOpen;
                Kit.expand(readyBody, readyChev, readinessOpen);
            }
        });
        card.addView(head, Kit.lp(this, -1, -2));

        LinearLayout list = Kit.vbox(this);
        list.setPadding(Kit.dp(this, 12), 0, Kit.dp(this, 12), Kit.dp(this, 12));
        list.addView(permRow(p, "无障碍服务", "读取节点树与执行点击",
                a11y, "去开启", "已开启", new Runnable() {
                    public void run() {
                        openA11y();
                    }
                }), Kit.lp(this, -1, -2));
        list.addView(permRow(p, "兼容模式", "「KonaTap 兼容模式」辅助",
                compatOn(), "去开启", "已开启", new Runnable() {
                    public void run() {
                        openA11y();
                        Kit.toast(MainActivity.this, "请开启「KonaTap 兼容模式」");
                    }
                }), Kit.lp(this, -1, -2, 0, 6, 0, 0));
        list.addView(permRow(p, "Shizuku 授权", "虚拟屏建屏与注入必需",
                sh, "授权", "已授权", new Runnable() {
                    public void run() {
                        if (!VdMgr.shizukuAlive()) {
                            Kit.toast(MainActivity.this, "Shizuku 未运行，请先启动 Shizuku");
                            return;
                        }
                        if (VdMgr.hasPerm()) {
                            Kit.toast(MainActivity.this, "Shizuku 已授权");
                            return;
                        }
                        VdMgr.requestPerm();
                    }
                }), Kit.lp(this, -1, -2, 0, 6, 0, 0));
        readyBody = list;
        card.addView(list, Kit.lp(this, -1, -2));
        if (!readinessOpen) {
            list.setVisibility(View.GONE);
        }
        return card;
    }

    private View permRow(Kona.P p, String name, String desc, boolean granted,
                         String off, String on, final Runnable act) {
        LinearLayout row = Kit.hbox(this);
        row.setBackground(Kit.gd(14, p.surfaceLow, this));
        row.setPadding(Kit.dp(this, 11), Kit.dp(this, 10),
                Kit.dp(this, 11), Kit.dp(this, 10));

        LinearLayout info = Kit.vbox(this);
        info.addView(Kit.text(this, name, 12.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        TextView ds = Kit.text(this, desc, 11f, p.onSurfaceVar);
        ds.setLineSpacing(Kit.dp(this, 3), 1f);
        info.addView(ds, Kit.lp(this, -2, -2, 0, 2, 0, 0));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2);
        ilp.weight = 1;
        row.addView(info, ilp);

        TextView btn = Kit.text(this, granted ? on : off, 11.5f,
                granted ? p.ok : p.onPrimary, true);
        btn.setBackground(Kit.pill(granted ? p.okBg : p.primary, 0, 0, this));
        btn.setPadding(Kit.dp(this, 12), Kit.dp(this, 6),
                Kit.dp(this, 12), Kit.dp(this, 6));
        if (!granted) {
            Kit.click(btn, act);
        }
        row.addView(btn, Kit.lp(this, -2, -2));
        return row;
    }

    private void connRow(LinearLayout card, Kona.P p, String k, String v, boolean last) {
        LinearLayout row = Kit.hbox(this);
        row.setPadding(Kit.dp(this, 15), Kit.dp(this, 11),
                Kit.dp(this, 15), Kit.dp(this, 11));
        row.addView(Kit.text(this, k, 12.5f, p.onSurfaceVar),
                Kit.lp(this, -2, -2, 0, 0, 12, 0));
        TextView tv = Kit.text(this, v, 11.5f, p.onSurface);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, -2);
        vlp.weight = 1;
        tv.setGravity(Gravity.END);
        row.addView(tv, vlp);
        card.addView(row, Kit.lp(this, -1, -2));
        if (!last) {
            card.addView(Kit.line(this, p.outline), Kit.lp(this, -1, 1, 15, 0, 15, 0));
        }
    }

    private String localValue() {
        int cfg = Config.getPortLocal();
        if (cfg <= 0) {
            return "已关闭";
        }
        int act = HttpSrv.actualLocalPort();
        if (act > 0) {
            return "http://127.0.0.1:" + act + "/mcp";
        }
        if (!BridgeService.running) {
            return "服务未启动 · 端口 " + cfg;
        }
        return "未监听 · 端口 " + cfg;
    }

    private String lanValue() {
        if (!Config.isLan()) {
            return "未开启";
        }
        int cfg = Config.getPortLan();
        if (cfg <= 0) {
            return "已关闭";
        }
        String ip = Net.wifiIp();
        if (ip.length() == 0) {
            return "未连局域网";
        }
        int act = HttpSrv.actualLanPort();
        if (act > 0) {
            return "http://" + ip + ":" + act + "/mcp";
        }
        if (cfg == Config.getPortLocal()) {
            return "端口与本机端口冲突 · 未监听";
        }
        if (!BridgeService.running) {
            return "服务未启动 · " + ip + ":" + cfg;
        }
        return "未监听 · " + ip + ":" + cfg;
    }

    private View connCard(Kona.P p) {
        LinearLayout card = Kit.vbox(this);
        card.setBackground(Kit.gdStroke(20, p.surfaceLowest, p.outline, 1, this));

        connRow(card, p, "本机", localValue(), false);
        connRow(card, p, "局域网", lanValue(), false);
        String tk = Config.getToken();
        connRow(card, p, "令牌", tk.length() == 0 ? "不验证" : tk, true);

        LinearLayout save = Kit.vbox(this);
        save.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        TextView btn = Kit.text(this, "复制地址和令牌", 13f, p.onSecondaryContainer, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(Kit.rippleBgReturn(Kit.gd(14, p.secondaryContainer, this),
                Kit.alphaOf(p.onSurface, 0.1f)));
        btn.setPadding(Kit.dp(this, 12), Kit.dp(this, 11),
                Kit.dp(this, 12), Kit.dp(this, 11));
        Kit.click(btn, new Runnable() {
            public void run() {
                copy();
            }
        });
        save.addView(btn, Kit.lp(this, -1, -2));
        card.addView(save, Kit.lp(this, -1, -2));
        return card;
    }

    private View logCard(Kona.P p) {
        LinearLayout card = Kit.vbox(this);
        card.setBackground(Kit.gdStroke(20, p.surfaceLowest, p.outline, 1, this));

        LinearLayout head = Kit.hbox(this);
        head.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        LinearLayout info = Kit.vbox(this);
        info.addView(Kit.text(this, "运行日志", 13.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        info.addView(Kit.text(this, "点击展开查看最近记录", 11.5f, p.onSurfaceVar),
                Kit.lp(this, -2, -2, 0, 2, 0, 0));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2);
        ilp.weight = 1;
        head.addView(info, ilp);
        ImageView chev = new ImageView(this);
        chev.setImageResource(R.drawable.ic_chev_down);
        chev.setImageTintList(ColorStateList.valueOf(p.onSurfaceVar));
        chev.setRotation(logOpen ? 180f : 0f);
        head.addView(chev, Kit.lp(this, 15, 15));
        logChev = chev;
        Kit.click(head, new Runnable() {
            public void run() {
                toggleLog();
            }
        });
        card.addView(head, Kit.lp(this, -1, -2));

        LinearLayout body = Kit.vbox(this);
        body.setClipChildren(true);
        body.addView(Kit.line(this, p.outline), Kit.lp(this, -1, 1));

        String txt = Log.dump().trim();
        if (txt.length() == 0) {
            txt = "暂无日志";
        }
        String[] lines = txt.split("\n");
        StringBuilder sb = new StringBuilder();
        int max = Math.min(lines.length, 30);
        for (int i = 0; i < max; i++) {
            sb.append(lines[i]);
            if (i < max - 1) {
                sb.append('\n');
            }
        }
        TextView tv = Kit.text(this, sb.toString(), 10.5f, p.onSurfaceVar);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setLineSpacing(Kit.dp(this, 3), 1f);
        tv.setPadding(Kit.dp(this, 15), Kit.dp(this, 10),
                Kit.dp(this, 15), Kit.dp(this, 12));
        body.addView(tv, Kit.lp(this, -1, -2));

        File f = App.crashFile(this);
        if (f.exists()) {
            TextView crash = Kit.text(this,
                    "上次崩溃信息:\n" + App.read(f), 10.5f, p.danger);
            crash.setTypeface(android.graphics.Typeface.MONOSPACE);
            crash.setPadding(Kit.dp(this, 15), 0,
                    Kit.dp(this, 15), Kit.dp(this, 12));
            body.addView(crash, Kit.lp(this, -1, -2));
        }

        logBody = body;
        card.addView(body, Kit.lp(this, -1, -2));
        if (!logOpen) {
            body.setVisibility(View.GONE);
        }
        return card;
    }

    private void toggleLog() {
        if (logBody == null) {
            return;
        }
        logOpen = !logOpen;
        Kit.expand(logBody, logChev, logOpen);
    }

    private void enforce() {
        try {
            StopBar.setSmall(Config.isVdMode());
        } catch (Throwable ignored) {
        }
        if (!StopBar.canDraw(this)) {
            return;
        }
        if (Config.isVdMode()) {
            try {
                InfoBar.hide();
            } catch (Throwable ignored) {
            }
            if (!VdMgr.shizukuAlive()) {
                Log.add("Shizuku 未运行");
            } else if (!VdMgr.hasPerm()) {
                VdMgr.requestPerm();
            }
            return;
        }
        if (Config.isInfoOn()) {
            try {
                InfoBar.show(this);
            } catch (Throwable ignored) {
            }
        }
    }

    private void askOrient() {
        try {
            final int[] s = VdMgr.autoSize(this);
            Kona.P p = Kona.cur(this);
            Kit.modalList(this, p, "创建屏幕类型",
                    "请按照打开的应用选择屏幕类型。创建虚拟屏后，"
                            + "可通过小窗右上角旋转按钮切换方向。",
                    new String[]{"竖屏　" + s[0] + " × " + s[1],
                            "横屏　" + s[1] + " × " + s[0]},
                    new String[]{"普通应用、聊天、浏览器",
                            "横屏应用、游戏、TV 版"},
                    "取消",
                    new Kit.OnOpt() {
                        public void onOpt(int i) {
                            if (i < 0) {
                                Config.setEnabled(false);
                                render();
                                return;
                            }
                            Config.setVdOrient(i == 0 ? 0 : 1);
                            try {
                                BridgeService.start(MainActivity.this);
                            } catch (Throwable t) {
                                Log.add("启动服务异常: " + t);
                            }
                            later(400);
                        }
                    });
        } catch (Throwable t) {
            try {
                BridgeService.start(this);
            } catch (Throwable ignored) {
            }
            later(400);
        }
    }

    private void openA11y() {
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            Kit.toast(this, "请在系统设置中开启「KonaTap」无障碍服务");
        } catch (Throwable t) {
            Kit.toast(this, "无法跳转至无障碍设置");
        }
    }

    private void openOverlay() {
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
            Kit.toast(this, "请授予「显示在其他应用上层」权限");
        } catch (Throwable t) {
            Kit.toast(this, "无法跳转至显示在其他应用上层设置");
        }
    }

    private void copy() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm == null) {
                return;
            }
            String s = "本机: " + Net.urlLocal() + "\n局域网: " + Net.urlLan();
            String tk = Config.getToken();
            if (tk.length() > 0) {
                s = s + "\n令牌: " + tk;
            }
            cm.setPrimaryClip(ClipData.newPlainText("mcp", s));
            Kit.toast(this, "已复制到剪贴板");
        } catch (Throwable t) {
            Kit.toast(this, "复制失败");
        }
    }

    private void goOnboard() {
        try {
            startActivity(new Intent(MainActivity.this, OnboardActivity.class));
        } catch (Throwable t) {
            Log.add("无法打开引导页: " + t);
        }
        finish();
    }
}
