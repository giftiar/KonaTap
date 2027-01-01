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
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class SettingsActivity extends Activity {

    private interface Act {
        void run();
    }

    private static final int REQ_TREE = 8802;

    private ScrollView scroll;
    private LinearLayout box;
    private Kona.P p;
    private boolean debugOpen;
    private LinearLayout debugBody;
    private ImageView debugChev;
    private final String[] draft = new String[4];
    private String vdList = "";
    private View warnBox;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            Config.init(this);
        } catch (Throwable ignored) {
        }
        draft[0] = Config.getToken();
        draft[1] = String.valueOf(Config.getPortLocal());
        draft[2] = String.valueOf(Config.getPortLan());
        draft[3] = String.valueOf(Config.getInterval());
        buildRoot();
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (box != null) {
                render();
            }
        } catch (Throwable ignored) {
        }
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
        p = Kona.cur(this);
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
        p = Kona.cur(this);
        Kit.bars(this, p);
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(p.surface));
        } catch (Throwable ignored) {
        }
        final int sy = scroll.getScrollY();
        box.removeAllViews();
        try {
            box.addView(header(), Kit.lp(this, -1, -2));

            box.addView(section("工作模式"), Kit.lp(this, -1, -2, 0, 6, 0, 8));
            box.addView(modeGroup(), Kit.lp(this, -1, -2));

            box.addView(section("基本"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(tokenGroup(), Kit.lp(this, -1, -2));

            box.addView(section("网络"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(netGroup(), Kit.lp(this, -1, -2));

            box.addView(section("外观"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(appearanceGroup(), Kit.lp(this, -1, -2));

            box.addView(section("识别与显示"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(recogGroup(), Kit.lp(this, -1, -2));

            box.addView(section("下载"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(dlGroup(), Kit.lp(this, -1, -2));

            box.addView(section("系统权限"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(permGroup(), Kit.lp(this, -1, -2));

            box.addView(section("高级"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(debugGroup(), Kit.lp(this, -1, -2));

            box.addView(section("其他"), Kit.lp(this, -1, -2, 0, 18, 0, 8));
            box.addView(otherGroup(), Kit.lp(this, -1, -2));

            box.addView(legalFooter(), Kit.lp(this, -1, -2, 0, 6, 0, 12));
        } catch (Throwable t) {
            Log.add("设置渲染异常: " + t);
        }
        scroll.post(new Runnable() {
            public void run() {
                scroll.scrollTo(0, sy);
            }
        });
    }

    private TextView section(String s) {
        TextView t = Kit.text(this, s, 11.5f, p.onSurfaceVar, true);
        t.setPadding(Kit.dp(this, 4), 0, Kit.dp(this, 4), 0);
        t.setLetterSpacing(0.03f);
        return t;
    }

    private View header() {
        LinearLayout row = Kit.hbox(this);
        row.setPadding(Kit.dp(this, 2), Kit.dp(this, 8),
                Kit.dp(this, 2), Kit.dp(this, 16));

        FrameLayout back = new FrameLayout(this);
        Kit.click(back, new Runnable() {
            public void run() {
                finish();
            }
        });
        ImageView bi = new ImageView(this);
        bi.setImageResource(R.drawable.ic_arrow_left);
        bi.setImageTintList(ColorStateList.valueOf(p.onSurface));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                Kit.dp(this, 18), Kit.dp(this, 18));
        blp.gravity = Gravity.CENTER;
        back.addView(bi, blp);
        row.addView(back, Kit.lp(this, 40, 40, 0, 0, 10, 0));

        row.addView(Kit.text(this, "设置", 21f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        return row;
    }

    private LinearLayout card() {
        LinearLayout c = Kit.vbox(this);
        c.setBackground(Kit.gdStroke(20, p.surfaceLowest, p.outline, 1, this));
        return c;
    }

    private void cut(LinearLayout c) {
        c.addView(Kit.line(this, p.outline), Kit.lp(this, -1, 1, 15, 0, 15, 0));
    }

    private LinearLayout row(String title, String sub, View right) {
        LinearLayout r = Kit.hbox(this);
        r.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));

        LinearLayout meta = Kit.vbox(this);
        meta.addView(Kit.text(this, title, 13.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        if (sub != null && sub.length() > 0) {
            TextView s = Kit.text(this, sub, 11.5f, p.onSurfaceVar);
            s.setLineSpacing(Kit.dp(this, 3), 1f);
            meta.addView(s, Kit.lp(this, -2, -2, 0, 2, 0, 0));
        }
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2);
        mlp.weight = 1;
        r.addView(meta, mlp);
        if (right != null) {
            r.addView(right, Kit.lp(this, -2, -2, 12, 0, 0, 0));
        }
        return r;
    }

    private View rowButton(String title, String sub, String chev, final Act act) {
        LinearLayout r = row(title, sub, null);
        ImageView iv = new ImageView(this);
        iv.setImageResource(R.drawable.ic_chev_right);
        iv.setImageTintList(ColorStateList.valueOf(
                Kit.alphaOf(p.onSurfaceVar, 0.6f)));
        r.addView(iv, Kit.lp(this, 15, 15, 12, 0, 0, 0));
        Kit.click(r, new Runnable() {
            public void run() {
                act.run();
            }
        });
        return r;
    }

    private TextView pill(String label, boolean done, final Act act) {
        TextView t = Kit.text(this, label, 11.5f,
                done ? p.ok : p.onPrimaryContainer, true);
        t.setBackground(Kit.pill(done ? p.okBg : p.primaryContainer, 0, 0, this));
        t.setPadding(Kit.dp(this, 12), Kit.dp(this, 6),
                Kit.dp(this, 12), Kit.dp(this, 6));
        if (act != null) {
            Kit.click(t, new Runnable() {
                public void run() {
                    act.run();
                }
            });
        }
        return t;
    }

    private View switchFor(boolean checked, final Act changed) {
        Kit.KSwitch sw = new Kit.KSwitch(this, p);
        sw.setCheckedSilent(checked);
        sw.setOnChange(new Kit.KSwitch.OnChange() {
            public void onChanged(boolean v) {
                changed.run();
            }
        });
        return sw;
    }

    private void selectCardStyle(LinearLayout c, boolean on) {
        if (on) {
            c.setBackground(Kit.gdStroke(14, p.primaryContainer, p.outline, 1, this));
        } else {
            c.setBackground(Kit.gdStroke(14, p.surfaceLow, p.outline, 1.5f, this));
        }
    }

    private View modeCard(String name, String desc, final boolean vd) {
        boolean on = vd == Config.isVdMode();
        LinearLayout c = Kit.vbox(this);
        c.setPadding(Kit.dp(this, 12), Kit.dp(this, 12),
                Kit.dp(this, 12), Kit.dp(this, 12));
        selectCardStyle(c, on);

        int fg = on ? p.onPrimaryContainer : p.onSurface;
        LinearLayout head = Kit.hbox(this);
        head.addView(Kit.text(this, name, 13f, fg, true), Kit.lp(this, -2, -2));
        View sp = new View(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, -2);
        slp.weight = 1;
        head.addView(sp, slp);

        FrameLayout ring = new FrameLayout(this);
        ring.setBackground(Kit.ovalRing(0, on ? p.onPrimaryContainer : p.outlineStrong,
                2, this));
        if (on) {
            View dot = new View(this);
            dot.setBackground(Kit.oval(p.onPrimaryContainer));
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                    Kit.dp(this, 8), Kit.dp(this, 8));
            dlp.gravity = Gravity.CENTER;
            ring.addView(dot, dlp);
        }
        head.addView(ring, Kit.lp(this, 16, 16));
        c.addView(head, Kit.lp(this, -1, -2));

        TextView d = Kit.text(this, desc, 11f, on ? p.onPrimaryContainer : p.onSurfaceVar);
        d.setAlpha(0.78f);
        d.setLineSpacing(Kit.dp(this, 3), 1f);
        c.addView(d, Kit.lp(this, -1, -2, 0, 6, 0, 0));

        Kit.click(c, new Runnable() {
            public void run() {
                if (vd == Config.isVdMode()) {
                    return;
                }
                Config.setVdMode(vd);
                try {
                    BridgeService.applyMode(SettingsActivity.this);
                } catch (Throwable ignored) {
                }
                if (vd && !Ui.ready()) {
                    Kit.toast(SettingsActivity.this,
                            "虚拟屏模式需要无障碍服务，请先开启后再启动服务");
                } else {
                    Kit.toast(SettingsActivity.this, "已切换，MCP 客户端需重新连接");
                }
                render();
            }
        });
        return c;
    }

    private View modeGroup() {
        LinearLayout c = card();

        LinearLayout grid = Kit.hbox(this);
        grid.setGravity(Gravity.TOP);
        grid.setPadding(Kit.dp(this, 12), Kit.dp(this, 12),
                Kit.dp(this, 12), Kit.dp(this, 12));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2);
        l1.weight = 1;
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, -2);
        l2.weight = 1;
        l2.leftMargin = Kit.dp(this, 9);
        grid.addView(modeCard("普通模式", "使用无障碍操作当前屏幕", false), l1);
        grid.addView(modeCard("虚拟屏模式", "独立虚拟屏运行，需 Shizuku", true), l2);
        c.addView(grid, Kit.lp(this, -1, -2));

        cut(c);

        final boolean granted = VdMgr.hasPerm();
        TextView btn = Kit.text(this, granted ? "已授权" : "授权 Shizuku", 11.5f,
                granted ? p.ok : p.onPrimaryContainer, true);
        btn.setBackground(Kit.pill(granted ? p.okBg : p.primaryContainer, 0, 0, this));
        btn.setPadding(Kit.dp(this, 12), Kit.dp(this, 6),
                Kit.dp(this, 12), Kit.dp(this, 6));
        Kit.click(btn, new Runnable() {
            public void run() {
                if (!VdMgr.shizukuAlive()) {
                    Kit.toast(SettingsActivity.this, "Shizuku 未运行，请先启动 Shizuku");
                    return;
                }
                if (VdMgr.hasPerm()) {
                    Kit.toast(SettingsActivity.this, "Shizuku 已授权");
                    return;
                }
                VdMgr.requestPerm();
                Kit.toast(SettingsActivity.this, "已显示授权对话框");
            }
        });
        c.addView(row("Shizuku 授权", "虚拟屏模式运行前需要授权", btn), Kit.lp(this, -1, -2));
        return c;
    }

    private EditText input(final int which, int inputType, boolean mono, int gravity) {
        EditText e = new EditText(this);
        e.setBackground(Kit.gdStroke(12, p.surfaceLow, p.outlineStrong, 1, this));
        e.setTextColor(p.onSurface);
        e.setTextSize(12.5f);
        e.setHintTextColor(p.onSurfaceVar);
        e.setInputType(inputType);
        e.setSingleLine(true);
        e.setIncludeFontPadding(false);
        if (mono) {
            e.setTypeface(android.graphics.Typeface.MONOSPACE);
        }
        e.setGravity(gravity | Gravity.CENTER_VERTICAL);
        e.setPadding(Kit.dp(this, 11), 0, Kit.dp(this, 11), 0);
        Kit.tintInput(e, p);
        e.setText(draft[which] == null ? "" : draft[which]);
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void afterTextChanged(Editable s) {
                draft[which] = s == null ? "" : s.toString();
                if (which == 0) {
                    refreshWarn();
                }
            }
        });
        return e;
    }

    private void refreshWarn() {
        if (warnBox == null) {
            return;
        }
        boolean on = Config.isLan() && (draft[0] == null || draft[0].trim().length() == 0);
        warnBox.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    private View tokenGroup() {
        LinearLayout c = card();
        LinearLayout box1 = Kit.vbox(this);
        box1.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));

        box1.addView(Kit.text(this, "访问令牌（留空 = 不验证）", 11f, p.onSurfaceVar, true),
                Kit.lp(this, -2, -2, 2, 0, 0, 5));

        LinearLayout line = Kit.hbox(this);
        EditText e = input(0, InputType.TYPE_CLASS_TEXT, true, Gravity.START);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, Kit.dp(this, 38));
        elp.weight = 1;
        line.addView(e, elp);

        TextView gen = Kit.text(this, "随机生成令牌", 12f, p.onSecondaryContainer, true);
        gen.setBackground(Kit.gd(11, p.secondaryContainer, this));
        gen.setPadding(Kit.dp(this, 13), 0, Kit.dp(this, 13), 0);
        gen.setGravity(Gravity.CENTER);
        Kit.click(gen, new Runnable() {
            public void run() {
                draft[0] = Config.randomToken();
                render();
                Kit.toast(SettingsActivity.this, "已生成随机访问令牌");
            }
        });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-2, Kit.dp(this, 38));
        glp.leftMargin = Kit.dp(this, 8);
        line.addView(gen, glp);

        box1.addView(line, Kit.lp(this, -1, -2));
        c.addView(box1, Kit.lp(this, -1, -2));
        return c;
    }

    private View fieldCol(String label, final int which) {
        LinearLayout col = Kit.vbox(this);
        TextView l = Kit.text(this, label, 11f, p.onSurfaceVar, true);
        l.setPadding(Kit.dp(this, 2), 0, 0, 0);
        col.addView(l, Kit.lp(this, -1, -2, 0, 0, 0, 5));
        EditText e = input(which, InputType.TYPE_CLASS_NUMBER, true, Gravity.START);
        col.addView(e, Kit.lp(this, -1, 38));
        return col;
    }

    private View netGroup() {
        LinearLayout c = card();

        LinearLayout grid = Kit.hbox(this);
        grid.setGravity(Gravity.TOP);
        grid.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2);
        l1.weight = 1;
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, -2);
        l2.weight = 1;
        l2.leftMargin = Kit.dp(this, 10);
        grid.addView(fieldCol("本机端口（0=关闭）", 1), l1);
        grid.addView(fieldCol("局域网端口（0=关闭）", 2), l2);
        c.addView(grid, Kit.lp(this, -1, -2));
        cut(c);

        c.addView(row("允许局域网访问", "同局域网设备可通过 IP 连接",
                switchFor(Config.isLan(), new Act() {
                    public void run() {
                        Config.setLan(!Config.isLan());
                        render();
                    }
                })), Kit.lp(this, -1, -2));

        LinearLayout w = Kit.hbox(this);
        w.setBackground(Kit.gd(11, p.warnBg, this));
        w.setPadding(Kit.dp(this, 11), Kit.dp(this, 9),
                Kit.dp(this, 11), Kit.dp(this, 9));
        w.setGravity(Gravity.TOP);
        ImageView wi = new ImageView(this);
        wi.setImageResource(R.drawable.ic_warn);
        wi.setImageTintList(ColorStateList.valueOf(p.warn));
        LinearLayout.LayoutParams wilp = Kit.lp(this, 14, 14, 0, 2, 7, 0);
        w.addView(wi, wilp);
        TextView wt = Kit.text(this,
                "访问令牌为空且已启用局域网访问，存在未授权访问风险，请生成访问令牌。",
                11.5f, p.warn);
        wt.setLineSpacing(Kit.dp(this, 3), 1f);
        LinearLayout.LayoutParams wtlp = new LinearLayout.LayoutParams(0, -2);
        wtlp.weight = 1;
        w.addView(wt, wtlp);
        warnBox = w;
        LinearLayout.LayoutParams wlp = Kit.lp(this, -1, -2, 15, 12, 15, 12);
        c.addView(w, wlp);
        refreshWarn();

        LinearLayout iv = Kit.hbox(this);
        iv.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        LinearLayout im = Kit.vbox(this);
        im.addView(Kit.text(this, "操作间隔（ms）", 13.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        im.addView(Kit.text(this, "0 = 无限制", 11.5f, p.onSurfaceVar),
                Kit.lp(this, -2, -2, 0, 2, 0, 0));
        LinearLayout.LayoutParams imlp = new LinearLayout.LayoutParams(0, -2);
        imlp.weight = 1;
        iv.addView(im, imlp);
        EditText ie = input(3, InputType.TYPE_CLASS_NUMBER, true, Gravity.END);
        iv.addView(ie, Kit.lp(this, 96, 34));
        c.addView(iv, Kit.lp(this, -1, -2));

        LinearLayout saveRow = Kit.vbox(this);
        saveRow.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        TextView sb = Kit.text(this, "保存并应用", 13f, p.onSecondaryContainer, true);
        sb.setGravity(Gravity.CENTER);
        sb.setBackground(Kit.rippleBgReturn(Kit.gd(14, p.secondaryContainer, this),
                Kit.alphaOf(p.onSurface, 0.1f)));
        sb.setPadding(0, Kit.dp(this, 11), 0, Kit.dp(this, 11));
        Kit.click(sb, new Runnable() {
            public void run() {
                save();
            }
        });
        saveRow.addView(sb, Kit.lp(this, -1, -2));
        c.addView(saveRow, Kit.lp(this, -1, -2));
        return c;
    }

    private View appearanceGroup() {
        LinearLayout c = card();
        LinearLayout col = Kit.vbox(this);
        col.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        col.addView(Kit.text(this, "深浅模式", 13.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));

        Seg seg = new Seg(this, new String[]{"跟随系统", "浅色", "深色"},
                null, Config.getAppearance(), 12.5f, 10);
        seg.setBackground(Kit.gdStroke(20, p.surfaceLow, p.outline, 1, this));
        seg.setStyle(p.primary, 0, p.onPrimary, p.onSurfaceVar, 0, 0);
        seg.setOnPick(new Seg.OnPick() {
            public void onPick(int i) {
                Config.setAppearance(i);
                Kit.repaint(SettingsActivity.this);
                render();
            }
        });
        col.addView(seg, Kit.lp(this, -1, -2, 0, 10, 0, 0));
        c.addView(col, Kit.lp(this, -1, -2));
        return c;
    }

    private View dlGroup() {
        LinearLayout c = card();
        boolean custom = Down.customTree();
        boolean ok = !custom || Down.hasTreePermission(this);

        String title = "下载路径";
        String sub;
        if (custom) {
            sub = ok ? Down.dirText(this)
                    : "权限已失效，请重新选择：" + Down.dirText(this);
        } else {
            sub = Down.FULL_PATH;
        }

        TextView btn = pill("选择", false, new Act() {
            public void run() {
                pickDir();
            }
        });
        c.addView(row(title, sub, btn), Kit.lp(this, -1, -2));

        if (custom) {
            cut(c);
            c.addView(rowButton("恢复默认路径",
                    "Download/" + Down.DIR + "/", "",
                    new Act() {
                        public void run() {
                            Config.setDownloadTree("");
                            Config.setDownloadLabel("");
                            Kit.toast(SettingsActivity.this, "已恢复默认下载路径");
                            render();
                        }
                    }), Kit.lp(this, -1, -2));
        }
        return c;
    }

    private void pickDir() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, REQ_TREE);
        } catch (Throwable t) {
            Kit.toast(this, "无法跳转至系统文件管理器");
        }
    }

    private String treeLabel(Uri tree) {
        Cursor c = null;
        try {
            String docId = DocumentsContract.getTreeDocumentId(tree);
            Uri doc = DocumentsContract.buildDocumentUriUsingTree(tree, docId);
            c = getContentResolver().query(doc,
                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},
                    null, null, null);
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && n.length() > 0) {
                    return n;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                try {
                    c.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return uriText(tree);
    }

    private String uriText(Uri tree) {
        try {
            String s = tree.toString();
            int i = s.lastIndexOf("%3A");
            if (i >= 0) {
                return Uri.decode(s.substring(i + 3));
            }
            return s;
        } catch (Throwable t) {
            return "";
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_TREE) {
            return;
        }
        if (res != RESULT_OK || data == null || data.getData() == null) {
            Kit.toast(this, "已取消");
            return;
        }
        Uri uri = data.getData();
        String prevTree = Config.getDownloadTree();
        String prevLabel = Config.getDownloadLabel();
        boolean ok = false;
        try {
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            ok = true;
        } catch (Throwable t) {
            ok = false;
        }

        Config.setDownloadTree(uri.toString());
        Config.setDownloadLabel(treeLabel(uri));
        if (!ok || !Down.hasTreePermission(this)) {
            Config.setDownloadTree(prevTree);
            Config.setDownloadLabel(prevLabel);
            Kit.modal(this, p, "无目录写入权限",
                    "KonaTap 未获得该目录的读写权限，无法写入文件。"
                            + "请重新选择目录，或恢复默认路径。",
                    new String[]{"取消", "重新选择"}, new int[]{0, 1},
                    new Kit.OnModal() {
                        public void onPick(int i) {
                            if (i == 1) {
                                pickDir();
                            } else {
                                render();
                            }
                        }
                    });
            return;
        }
        Kit.toast(this, "下载路径已更新");
        render();
    }

    private View recogGroup() {
        LinearLayout c = card();
        c.addView(row("OCR 后附上图片", "关闭后仅返回文字位置列表，可节省 token",
                switchFor(Config.isOcrImageOn(), new Act() {
                    public void run() {
                        Config.setOcrImageOn(!Config.isOcrImageOn());
                        render();
                    }
                })), Kit.lp(this, -1, -2));
        cut(c);
        c.addView(row("虚拟屏动作后报告屏幕差异", "动作后额外识别屏幕，速度较慢但可显示变化",
                switchFor(Config.isDiffOn(), new Act() {
                    public void run() {
                        Config.setDiffOn(!Config.isDiffOn());
                        render();
                    }
                })), Kit.lp(this, -1, -2));
        cut(c);
        c.addView(row("普通模式显示状态卡片", "在屏幕上悬浮显示运行日志卡片",
                switchFor(Config.isInfoOn(), new Act() {
                    public void run() {
                        boolean on = !Config.isInfoOn();
                        Config.setInfoOn(on);
                        try {
                            if (!Config.isVdMode()) {
                                if (on) {
                                    InfoBar.show(SettingsActivity.this);
                                } else {
                                    InfoBar.hide();
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        render();
                    }
                })), Kit.lp(this, -1, -2));
        return c;
    }

    private View permGroup() {
        LinearLayout c = card();
        c.addView(rowButton("忽略电池优化（保活）", "降低后台被系统休眠或回收的概率", "",
                new Act() {
                    public void run() {
                        openBattery();
                    }
                }), Kit.lp(this, -1, -2));
        cut(c);
        c.addView(rowButton("后台弹出界面（部分 ROM）", "部分机型建议开启", "",
                new Act() {
                    public void run() {
                        openAppDetail("请在「其他权限」中开启「后台弹出界面」");
                    }
                }), Kit.lp(this, -1, -2));
        cut(c);
        c.addView(rowButton("授予所有文件访问权限", "用于读写截图与导出诊断资料", "",
                new Act() {
                    public void run() {
                        openStorage();
                    }
                }), Kit.lp(this, -1, -2));
        return c;
    }

    private void subLabel(LinearLayout c, String s) {
        TextView t = Kit.text(this, s, 10.5f, p.onSurfaceVar, true);
        t.setLetterSpacing(0.05f);
        t.setPadding(Kit.dp(this, 15), Kit.dp(this, 10),
                Kit.dp(this, 15), Kit.dp(this, 4));
        c.addView(t, Kit.lp(this, -1, -2));
    }

    private View miniRow(LinearLayout parent, String title, String btnLabel, final Act act) {
        LinearLayout r = Kit.hbox(this);
        r.setPadding(Kit.dp(this, 15), Kit.dp(this, 9),
                Kit.dp(this, 15), Kit.dp(this, 9));
        TextView t = Kit.text(this, title, 12.5f, p.onSurface, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2);
        tlp.weight = 1;
        r.addView(t, tlp);
        TextView b = pill(btnLabel, false, act);
        r.addView(b, Kit.lp(this, -2, -2));
        parent.addView(r, Kit.lp(this, -1, -2));
        return r;
    }

    private View debugGroup() {
        LinearLayout c = card();

        LinearLayout head = Kit.hbox(this);
        head.setPadding(Kit.dp(this, 15), Kit.dp(this, 13),
                Kit.dp(this, 15), Kit.dp(this, 13));
        LinearLayout meta = Kit.vbox(this);
        meta.addView(Kit.text(this, "高级与调试工具", 13.5f, p.onSurface, true),
                Kit.lp(this, -2, -2));
        TextView ds = Kit.text(this, "虚拟屏管理、连接测试、自检与诊断日志",
                11.5f, p.onSurfaceVar);
        meta.addView(ds, Kit.lp(this, -2, -2, 0, 2, 0, 0));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2);
        mlp.weight = 1;
        head.addView(meta, mlp);
        ImageView chev = new ImageView(this);
        chev.setImageResource(R.drawable.ic_chev_down);
        chev.setImageTintList(ColorStateList.valueOf(
                Kit.alphaOf(p.onSurfaceVar, 0.6f)));
        chev.setRotation(debugOpen ? 180f : 0f);
        head.addView(chev, Kit.lp(this, 15, 15));
        debugChev = chev;
        Kit.click(head, new Runnable() {
            public void run() {
                debugOpen = !debugOpen;
                Kit.expand(debugBody, debugChev, debugOpen);
            }
        });
        c.addView(head, Kit.lp(this, -1, -2));

        LinearLayout body = Kit.vbox(this);
        debugBody = body;
        c.addView(body, Kit.lp(this, -1, -2));

        cut(body);
        subLabel(body, "虚拟屏管理");

        LinearLayout btnRow = Kit.hbox(this);
        btnRow.setPadding(Kit.dp(this, 15), Kit.dp(this, 12),
                Kit.dp(this, 15), Kit.dp(this, 12));
        TextView b1 = Kit.text(this, "刷新虚拟屏列表", 12f, p.onSecondaryContainer, true);
        b1.setGravity(Gravity.CENTER);
        b1.setBackground(Kit.gd(14, p.secondaryContainer, this));
        b1.setPadding(0, Kit.dp(this, 10), 0, Kit.dp(this, 10));
        Kit.click(b1, new Runnable() {
            public void run() {
                refreshVdList();
            }
        });
        TextView b2 = Kit.text(this, "⚠ 清理本应用虚拟屏", 12f, p.danger, true);
        b2.setGravity(Gravity.CENTER);
        b2.setBackground(Kit.gdStroke(14, p.dangerBg, p.dangerBorder, 1, this));
        b2.setPadding(0, Kit.dp(this, 10), 0, Kit.dp(this, 10));
        Kit.click(b2, new Runnable() {
            public void run() {
                confirmKillVd();
            }
        });
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2);
        l1.weight = 1;
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, -2);
        l2.weight = 1;
        l2.leftMargin = Kit.dp(this, 8);
        btnRow.addView(b1, l1);
        btnRow.addView(b2, l2);
        body.addView(btnRow, Kit.lp(this, -1, -2));

        TextView list = Kit.text(this,
                vdList.length() == 0 ? "点击「刷新虚拟屏列表」查询当前实例" : vdList,
                11.5f, p.onSurfaceVar);
        list.setBackground(Kit.gd(10, p.surfaceLow, this));
        list.setPadding(Kit.dp(this, 10), Kit.dp(this, 8),
                Kit.dp(this, 10), Kit.dp(this, 8));
        list.setTypeface(android.graphics.Typeface.MONOSPACE);
        body.addView(list, Kit.lp(this, -1, -2, 15, 0, 15, 12));

        subLabel(body, "操作");
        miniRow(body, "测试本机连接", "测试", new Act() {
            public void run() {
                testConn();
            }
        });
        miniRow(body, "解除急停 / 暂停状态", "解除", new Act() {
            public void run() {
                StopBar.setPaused(SettingsActivity.this, false, false);
                Kit.toast(SettingsActivity.this, "已解除急停状态");
                render();
            }
        });
        miniRow(body, "本机能力自检", "开始自检", new Act() {
            public void run() {
                if (Config.isVdMode()) {
                    showText("虚拟屏自检", vdSelfTest());
                } else {
                    showText("本机能力自检", Ui.selfTest());
                }
            }
        });

        subLabel(body, "诊断");
        miniRow(body, "导出诊断包", "导出", new Act() {
            public void run() {
                Kit.toast(SettingsActivity.this, "正在生成诊断包…");
                new Thread(new Runnable() {
                    public void run() {
                        final String r = Diag.build(SettingsActivity.this);
                        runOnUiThread(new Runnable() {
                            public void run() {
                                showText("诊断包", r + "\n\n请将该 zip 文件发送给开发者。");
                            }
                        });
                    }
                }, "diag").start();
            }
        });
        miniRow(body, "清除崩溃记录", "清除", new Act() {
            public void run() {
                try {
                    java.io.File f = App.crashFile(SettingsActivity.this);
                    if (f.exists() && f.delete()) {
                        Kit.toast(SettingsActivity.this, "崩溃记录已清除");
                    } else {
                        Kit.toast(SettingsActivity.this, "没有崩溃记录");
                    }
                } catch (Throwable t) {
                    Kit.toast(SettingsActivity.this, "清除失败 " + t);
                }
            }
        });
        if (!debugOpen) {
            body.setVisibility(View.GONE);
        }
        return c;
    }

    private View otherGroup() {
        LinearLayout c = card();
        c.addView(rowButton("重新运行主引导设置", "重新完成基础授权与初始化步骤", "",
                new Act() {
                    public void run() {
                        try {
                            startActivity(new Intent(SettingsActivity.this,
                                    OnboardActivity.class));
                        } catch (Throwable ignored) {
                        }
                    }
                }), Kit.lp(this, -1, -2));
        cut(c);
        c.addView(rowButton("关于 KonaTap", null, "",
                new Act() {
                    public void run() {
                        showAbout();
                    }
                }), Kit.lp(this, -1, -2));
        return c;
    }

    private View legalFooter() {
        TextView t = Kit.text(this, "用户协议 · 免责声明 · 隐私政策", 12f, p.primary, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Kit.dp(this, 4), Kit.dp(this, 6),
                Kit.dp(this, 4), Kit.dp(this, 6));
        Kit.click(t, new Runnable() {
            public void run() {
                showTerms();
            }
        });
        return t;
    }

    private void showTerms() {
        Kit.modal(this, p, "用户协议 · 免责声明 · 隐私政策", Kit.TERMS,
                new String[]{"我已了解"}, new int[]{1}, null);
    }

    private void refreshVdList() {
        Kit.toast(this, "查询中…");
        new Thread(new Runnable() {
            public void run() {
                final String r = VdMgr.listDisplays();
                runOnUiThread(new Runnable() {
                    public void run() {
                        vdList = r;
                        render();
                    }
                });
            }
        }, "vd-list").start();
    }

    private void confirmKillVd() {
        if (!VdMgr.ready()) {
            Kit.toast(this, "虚拟屏服务未连接");
            return;
        }
        Kit.modal(this, p, "清理本应用虚拟屏",
                "仅清理 KonaTap 创建的虚拟屏和孤儿进程。"
                        + "不会操作其他应用的虚拟屏。\n\n"
                        + "如当前有 AI 任务运行，该任务将被中断。",
                new String[]{"取消", "确认清理"}, new int[]{0, 2},
                new Kit.OnModal() {
                    public void onPick(int i) {
                        if (i == 1) {
                            doKillVd();
                        }
                    }
                });
    }

    private void doKillVd() {
        new Thread(new Runnable() {
            public void run() {
                final String r = VdMgr.killAllDisplays();
                final String list = VdMgr.listDisplays();
                runOnUiThread(new Runnable() {
                    public void run() {
                        vdList = r + "\n---\n" + list;
                        render();
                        Kit.toast(SettingsActivity.this, "清理完成");
                    }
                });
            }
        }, "vd-kill").start();
    }

    private void save() {
        String token = draft[0] == null ? "" : draft[0].trim();
        int pl = num(draft[1], -1);
        int pw = num(draft[2], -1);
        int ivl = num(draft[3], -1);

        if (pl < 0 || pl > 65535 || pw < 0 || pw > 65535) {
            Kit.toast(this, "端口须为 0–65535 的整数");
            return;
        }
        if (ivl < 0 || ivl > 60000) {
            Kit.toast(this, "间隔须为 0–60000 毫秒");
            return;
        }
        if (Config.isLan() && pw > 0 && pw == pl) {
            Kit.toast(this, "局域网端口不得与本机端口相同，否则将跳过局域网监听");
            return;
        }

        boolean portChanged = pl != Config.getPortLocal()
                || pw != Config.getPortLan();

        Config.setToken(token);
        Config.setPortLocal(pl);
        Config.setPortLan(pw);
        Config.setInterval(ivl);

        if (BridgeService.running) {
            if (portChanged) {
                BridgeService.stop(this);
                BridgeService.start(this);
                Kit.toast(this, "已保存，服务已重启");
            } else {
                Kit.toast(this, "已保存");
            }
        } else {
            Kit.toast(this, portChanged
                    ? "已保存，服务未运行，改动将在下次启动时生效" : "已保存");
        }
        render();
    }

    private String vdSelfTest() {
        StringBuilder b = new StringBuilder();
        b.append("mode: virtual_display\n");
        b.append("shizuku_alive: ").append(VdMgr.shizukuAlive()).append('\n');
        b.append("shizuku_perm: ").append(VdMgr.hasPerm()).append('\n');
        b.append("service_ready: ").append(VdMgr.ready()).append('\n');
        String lc = VdMgr.lastCreate();
        if (lc.length() > 0) {
            b.append("last_create: ").append(lc).append('\n');
        }
        String st = VdTools.state(this);
        int nl = st.indexOf('\n');
        b.append("state: ").append(nl > 0 ? st.substring(0, nl) : st).append('\n');
        if (VdMgr.ready()) {
            b.append("\n--- info ---\n").append(VdMgr.info());
        }
        b.append("\nnote: 虚拟屏模式需要两个权限：Shizuku 负责建屏和输入，")
                .append("无障碍服务负责读节点树。\n");
        return b.toString();
    }

    private void testConn() {
        Kit.toast(this, "正在测试…");
        final android.os.Handler h = new android.os.Handler(
                android.os.Looper.getMainLooper());
        Thread th = new Thread(new Runnable() {
            public void run() {
                final String r = HttpSrv.testLocalBlocking();
                final String lan = Config.isLan() ? HttpSrv.testLanBlocking() : null;
                h.post(new Runnable() {
                    public void run() {
                        showText("连接测试", lan == null ? r : r + "\n\n" + lan);
                    }
                });
            }
        }, "mcp-testconn");
        th.setDaemon(true);
        th.start();
    }

    private void openStorage() {
        try {
            if (Down.allFilesOk()) {
                Kit.toast(this, "已拥有所有文件访问权限");
                return;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                Intent i = new Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
                Kit.toast(this, "请开启「允许管理所有文件」");
            } else {
                Kit.toast(this, "当前系统无需此权限");
            }
        } catch (Throwable t) {
            Kit.toast(this, "无法跳转至权限页，请前往系统设置授权");
        }
    }

    private void openBattery() {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Throwable t) {
            try {
                startActivity(new Intent(
                        Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Throwable t2) {
                Kit.toast(this, "无法跳转至电池设置");
            }
        }
    }

    private void openAppDetail(String tip) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
            Kit.toast(this, tip);
        } catch (Throwable t) {
            Kit.toast(this, "无法跳转至应用详情");
        }
    }

    private void showAbout() {
        Kit.modal(this, p, "关于 KonaTap",
                "版本 " + Mcp.VERSION_TEXT + "\n"
                        + "OCR：ML Kit 中文离线识别\n"
                        + "协议：MCP " + Mcp.PROTOCOL_TEXT + "\n"
                        + "开源协议：GPL-3.0\n"
                        + "@giftiar",
                new String[]{"关闭", "GitHub"}, new int[]{1, 1},
                new Kit.OnModal() {
                    public void onPick(int i) {
                        if (i == 1) {
                            openLink("https://github.com/giftiar/KonaTap");
                        }
                    }
                });
    }

    private void openLink(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Throwable t) {
            Kit.toast(this, "无法打开浏览器");
        }
    }

    private void showText(String title, String body) {
        Kit.modal(this, p, title, body, new String[]{"关闭"}, new int[]{1}, null);
    }

    private int num(String s, int def) {
        if (s == null || s.length() == 0) {
            return def;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (Throwable t) {
            return def;
        }
    }
}
