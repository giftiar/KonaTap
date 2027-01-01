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
import android.content.res.Configuration;

public final class Kona {

    public static final class P {
        public int primary;
        public int onPrimary;
        public int primaryContainer;
        public int onPrimaryContainer;
        public int secondary;
        public int secondaryContainer;
        public int onSecondaryContainer;
        public int surface;
        public int surfaceLowest;
        public int surfaceLow;
        public int surfaceHigh;
        public int onSurface;
        public int onSurfaceVar;
        public int outline;
        public int outlineStrong;
        public int ok;
        public int okBg;
        public int warn;
        public int warnBg;
        public int err;
        public int errBg;
        public int danger;
        public int dangerBg;
        public int dangerBorder;
        public boolean dark;
    }

    public static final String[] IDS = {
            "pure", "swiss", "titanium", "ink", "alabaster",
            "carbon", "obsidian", "frost", "concrete", "phantom"
    };

    public static final String[] NAMES = {
            "纯粹极简", "瑞士国际", "银雾钛灰", "水墨宣纸", "素白石膏",
            "碳黑矩阵", "极夜曜石", "霜雪青灰", "骨白水泥", "幻影深灰"
    };

    public static final String[] DESCS = {
            "绝对黑白 · 锐利现代", "经典冷灰 · 克制秩序", "柔和冷银 · 工业质感",
            "素白宣纸 · 浓墨点缀", "极浅灰底 · 柔和扁平", "哑光深灰 · 舒适护眼",
            "极致对比 · 锋利边界", "微青灰白 · 清冷通透", "复古建筑 · 温润沉稳",
            "低调高级 · 柔和边界"
    };

    public static final String[] IDX = {
            "01", "02", "03", "04", "05", "06", "07", "08", "09", "10"
    };

    public static final int[][] SWATCH_LIGHT = {
            {0xFFFFFFFF, 0xFFF4F4F4, 0xFF000000},
            {0xFFFFFFFF, 0xFFE4E4E7, 0xFF18181B},
            {0xFFFFFFFF, 0xFFE2E7EC, 0xFF1E242B},
            {0xFFFDFCF9, 0xFFE9E8E4, 0xFF141413},
            {0xFFFAFAFA, 0xFFEAEAEA, 0xFF2E2E2E},
            {0xFFF7F7F7, 0xFFE0E0E0, 0xFF262626},
            {0xFFFFFFFF, 0xFFE5E5E5, 0xFF050505},
            {0xFFFFFFFF, 0xFFE2E8F0, 0xFF0F172A},
            {0xFFFAFAF9, 0xFFE7E5E4, 0xFF292524},
            {0xFFFFFFFF, 0xFFE6E6E6, 0xFF373737}
    };

    public static final int[][] SWATCH_DARK = {
            {0xFF000000, 0xFF141414, 0xFFFFFFFF},
            {0xFF09090B, 0xFF27272A, 0xFFF4F4F5},
            {0xFF0F141A, 0xFF252E38, 0xFFE2E7EC},
            {0xFF121210, 0xFF292927, 0xFFEBEAE6},
            {0xFF1E1E1E, 0xFF303030, 0xFFD4D4D4},
            {0xFF141414, 0xFF2E2E2E, 0xFFE0E0E0},
            {0xFF000000, 0xFF262626, 0xFFFFFFFF},
            {0xFF0B1120, 0xFF1E293B, 0xFFF1F5F9},
            {0xFF141210, 0xFF292524, 0xFFE7E5E4},
            {0xFF171717, 0xFF2E2E2E, 0xFFD4D4D4}
    };

    private static int c(int rgb) {
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    private static int a(double alpha, int rgb) {
        return (((int) Math.round(alpha * 255.0)) << 24) | (rgb & 0xFFFFFF);
    }

    private static P mk(boolean dark,
                        int primary, int onPrimary, int primaryContainer, int onPrimaryContainer,
                        int secondary, int secondaryContainer, int onSecondaryContainer,
                        int surface, int surfaceLowest, int surfaceLow, int surfaceHigh,
                        int onSurface, int onSurfaceVar, int outline, int outlineStrong,
                        int ok, int okBg, int warn, int warnBg, int err, int errBg) {
        P p = new P();
        p.dark = dark;
        p.primary = primary;
        p.onPrimary = onPrimary;
        p.primaryContainer = primaryContainer;
        p.onPrimaryContainer = onPrimaryContainer;
        p.secondary = secondary;
        p.secondaryContainer = secondaryContainer;
        p.onSecondaryContainer = onSecondaryContainer;
        p.surface = surface;
        p.surfaceLowest = surfaceLowest;
        p.surfaceLow = surfaceLow;
        p.surfaceHigh = surfaceHigh;
        p.onSurface = onSurface;
        p.onSurfaceVar = onSurfaceVar;
        p.outline = outline;
        p.outlineStrong = outlineStrong;
        p.ok = ok;
        p.okBg = okBg;
        p.warn = warn;
        p.warnBg = warnBg;
        p.err = err;
        p.errBg = errBg;
        if (dark) {
            p.danger = c(0xF87171);
            p.dangerBg = a(0.14, 0xF87171);
            p.dangerBorder = a(0.40, 0xF87171);
        } else {
            p.danger = c(0xC0392B);
            p.dangerBg = a(0.10, 0xC0392B);
            p.dangerBorder = a(0.36, 0xC0392B);
        }
        return p;
    }

    private static final P[] LIGHT = {
            mk(false, c(0x000000), c(0xFFFFFF), c(0xEFEFEF), c(0x000000),
                    c(0x525252), c(0xF5F5F5), c(0x171717),
                    c(0xFAFAFA), c(0xFFFFFF), c(0xF4F4F4), c(0xE5E5E5),
                    c(0x0A0A0A), c(0x666666), a(0.07, 0x000000), a(0.14, 0x000000),
                    c(0x000000), c(0xEFEFEF), c(0x404040), c(0xF2F2F2), c(0x000000), c(0xE5E5E5)),
            mk(false, c(0x18181B), c(0xFAFAFA), c(0xE4E4E7), c(0x18181B),
                    c(0x52525B), c(0xF4F4F5), c(0x27272A),
                    c(0xF4F4F5), c(0xFFFFFF), c(0xEBEBEF), c(0xDEDEE3),
                    c(0x09090B), c(0x71717A), a(0.08, 0x18181B), a(0.16, 0x18181B),
                    c(0x18181B), c(0xE4E4E7), c(0x3F3F46), c(0xEAEAEF), c(0x09090B), c(0xD4D4D8)),
            mk(false, c(0x1E242B), c(0xF8FAFC), c(0xE2E7EC), c(0x1E242B),
                    c(0x4D5966), c(0xEEF1F4), c(0x2B333C),
                    c(0xF1F3F6), c(0xFFFFFF), c(0xE7EBF0), c(0xD8DFE6),
                    c(0x14191F), c(0x5E6B78), a(0.08, 0x1E242B), a(0.15, 0x1E242B),
                    c(0x1E242B), c(0xE2E7EC), c(0x3B4652), c(0xE8ECF0), c(0x14191F), c(0xD5DCE3)),
            mk(false, c(0x141413), c(0xFBFBF9), c(0xE9E8E4), c(0x141413),
                    c(0x595854), c(0xF2F1EE), c(0x2C2B29),
                    c(0xF7F6F2), c(0xFDFCF9), c(0xEFEEE9), c(0xE2E1DC),
                    c(0x1A1A18), c(0x6B6A65), a(0.08, 0x141413), a(0.14, 0x141413),
                    c(0x141413), c(0xE9E8E4), c(0x474642), c(0xEDECE7), c(0x141413), c(0xDFDED9)),
            mk(false, c(0x2E2E2E), c(0xFFFFFF), c(0xEAEAEA), c(0x212121),
                    c(0x6E6E6E), c(0xF2F2F2), c(0x333333),
                    c(0xF3F3F3), c(0xFAFAFA), c(0xEAEAEA), c(0xDEDEDE),
                    c(0x212121), c(0x757575), a(0.05, 0x000000), a(0.11, 0x000000),
                    c(0x2E2E2E), c(0xE8E8E8), c(0x555555), c(0xECECEC), c(0x212121), c(0xDDDDDD)),
            mk(false, c(0x262626), c(0xF5F5F5), c(0xE0E0E0), c(0x1A1A1A),
                    c(0x595959), c(0xEAEAEA), c(0x262626),
                    c(0xEDEDED), c(0xF7F7F7), c(0xE3E3E3), c(0xD6D6D6),
                    c(0x1A1A1A), c(0x595959), a(0.09, 0x000000), a(0.18, 0x000000),
                    c(0x262626), c(0xDFDFDF), c(0x474747), c(0xE3E3E3), c(0x171717), c(0xD4D4D4)),
            mk(false, c(0x050505), c(0xFFFFFF), c(0x050505), c(0xFFFFFF),
                    c(0x333333), c(0xEFEFEF), c(0x050505),
                    c(0xFFFFFF), c(0xFFFFFF), c(0xF5F5F5), c(0xE5E5E5),
                    c(0x050505), c(0x525252), a(0.14, 0x000000), a(0.28, 0x000000),
                    c(0x050505), c(0xE5E5E5), c(0x262626), c(0xEAEAEA), c(0x000000), c(0xD9D9D9)),
            mk(false, c(0x0F172A), c(0xF8FAFC), c(0xE2E8F0), c(0x0F172A),
                    c(0x475569), c(0xF1F5F9), c(0x1E293B),
                    c(0xF8FAFC), c(0xFFFFFF), c(0xF1F5F9), c(0xE2E8F0),
                    c(0x0F172A), c(0x64748B), a(0.08, 0x0F172A), a(0.16, 0x0F172A),
                    c(0x0F172A), c(0xE2E8F0), c(0x334155), c(0xEAEFF5), c(0x0F172A), c(0xCBD5E1)),
            mk(false, c(0x292524), c(0xFAFAF9), c(0xE7E5E4), c(0x1C1917),
                    c(0x57534E), c(0xF5F5F4), c(0x292524),
                    c(0xF5F5F4), c(0xFAFAF9), c(0xECEAE8), c(0xDFDDD9),
                    c(0x1C1917), c(0x78716C), a(0.08, 0x1C1917), a(0.15, 0x1C1917),
                    c(0x292524), c(0xE7E5E4), c(0x44403C), c(0xEDECEA), c(0x1C1917), c(0xD6D3D1)),
            mk(false, c(0x373737), c(0xFFFFFF), c(0xE6E6E6), c(0x262626),
                    c(0x737373), c(0xF0F0F0), c(0x373737),
                    c(0xFAFAFA), c(0xFFFFFF), c(0xF2F2F2), c(0xE5E5E5),
                    c(0x262626), c(0x737373), a(0.06, 0x000000), a(0.12, 0x000000),
                    c(0x373737), c(0xE8E8E8), c(0x525252), c(0xEFEFEF), c(0x262626), c(0xDEDEDE))
    };

    private static final P[] DARK = {
            mk(true, c(0xFFFFFF), c(0x000000), c(0x222222), c(0xFFFFFF),
                    c(0xA3A3A3), c(0x1A1A1A), c(0xE5E5E5),
                    c(0x000000), c(0x0D0D0D), c(0x141414), c(0x262626),
                    c(0xFFFFFF), c(0x8C8C8C), a(0.10, 0xFFFFFF), a(0.18, 0xFFFFFF),
                    c(0xFFFFFF), a(0.12, 0xFFFFFF), c(0xCCCCCC), a(0.08, 0xFFFFFF),
                    c(0xFFFFFF), a(0.16, 0xFFFFFF)),
            mk(true, c(0xF4F4F5), c(0x09090B), c(0x27272A), c(0xFAFAFA),
                    c(0xA1A1AA), c(0x1E1E22), c(0xE4E4E7),
                    c(0x09090B), c(0x121215), c(0x18181B), c(0x27272A),
                    c(0xFAFAFA), c(0xA1A1AA), a(0.08, 0xFFFFFF), a(0.15, 0xFFFFFF),
                    c(0xFAFAFA), a(0.12, 0xF4F4F5), c(0xD4D4D8), a(0.08, 0xF4F4F5),
                    c(0xFFFFFF), a(0.16, 0xF4F4F5)),
            mk(true, c(0xE2E7EC), c(0x11161C), c(0x252E38), c(0xF1F5F9),
                    c(0x94A3B8), c(0x1D252E), c(0xCBD5E1),
                    c(0x0F141A), c(0x161C24), c(0x1C232D), c(0x28313D),
                    c(0xE9EEF2), c(0x8B99A8), a(0.08, 0xE2E8F0), a(0.16, 0xE2E8F0),
                    c(0xE2E7EC), a(0.12, 0xE2E8F0), c(0xCBD5E1), a(0.08, 0xE2E8F0),
                    c(0xFFFFFF), a(0.16, 0xE2E8F0)),
            mk(true, c(0xEBEAE6), c(0x141413), c(0x292927), c(0xF3F2EE),
                    c(0xA6A5A0), c(0x21211F), c(0xDAD9D4),
                    c(0x121210), c(0x191917), c(0x20201E), c(0x2D2D2A),
                    c(0xECEBE7), c(0x9B9A94), a(0.08, 0xEBEAE6), a(0.15, 0xEBEAE6),
                    c(0xEBEAE6), a(0.12, 0xEBEAE6), c(0xCBCAC4), a(0.08, 0xEBEAE6),
                    c(0xFFFFFF), a(0.16, 0xEBEAE6)),
            mk(true, c(0xD4D4D4), c(0x1F1F1F), c(0x303030), c(0xEAEAEA),
                    c(0x9E9E9E), c(0x292929), c(0xD4D4D4),
                    c(0x1E1E1E), c(0x262626), c(0x2C2C2C), c(0x383838),
                    c(0xE5E5E5), c(0x9E9E9E), a(0.06, 0xFFFFFF), a(0.12, 0xFFFFFF),
                    c(0xE0E0E0), a(0.10, 0xFFFFFF), c(0xBDBDBD), a(0.07, 0xFFFFFF),
                    c(0xF5F5F5), a(0.14, 0xFFFFFF)),
            mk(true, c(0xE0E0E0), c(0x141414), c(0x2E2E2E), c(0xF0F0F0),
                    c(0xA0A0A0), c(0x242424), c(0xD6D6D6),
                    c(0x141414), c(0x1C1C1C), c(0x222222), c(0x2E2E2E),
                    c(0xE6E6E6), c(0x8F8F8F), a(0.07, 0xFFFFFF), a(0.14, 0xFFFFFF),
                    c(0xE0E0E0), a(0.11, 0xFFFFFF), c(0xB8B8B8), a(0.07, 0xFFFFFF),
                    c(0xF5F5F5), a(0.15, 0xFFFFFF)),
            mk(true, c(0xFFFFFF), c(0x000000), c(0xFFFFFF), c(0x000000),
                    c(0xCCCCCC), c(0x1F1F1F), c(0xFFFFFF),
                    c(0x000000), c(0x0A0A0A), c(0x141414), c(0x262626),
                    c(0xFFFFFF), c(0xA3A3A3), a(0.16, 0xFFFFFF), a(0.30, 0xFFFFFF),
                    c(0xFFFFFF), a(0.18, 0xFFFFFF), c(0xE5E5E5), a(0.12, 0xFFFFFF),
                    c(0xFFFFFF), a(0.22, 0xFFFFFF)),
            mk(true, c(0xF1F5F9), c(0x0F172A), c(0x1E293B), c(0xF8FAFC),
                    c(0x94A3B8), c(0x17202E), c(0xE2E8F0),
                    c(0x0B1120), c(0x111827), c(0x182235), c(0x26334A),
                    c(0xF8FAFC), c(0x94A3B8), a(0.08, 0xF1F5F9), a(0.16, 0xF1F5F9),
                    c(0xF8FAFC), a(0.12, 0xF1F5F9), c(0xCBD5E1), a(0.08, 0xF1F5F9),
                    c(0xFFFFFF), a(0.16, 0xF1F5F9)),
            mk(true, c(0xE7E5E4), c(0x1C1917), c(0x292524), c(0xF5F5F4),
                    c(0xA8A29E), c(0x221F1E), c(0xE7E5E4),
                    c(0x141210), c(0x1C1917), c(0x24211E), c(0x322E2B),
                    c(0xF5F5F4), c(0xA8A29E), a(0.08, 0xF5F5F4), a(0.15, 0xF5F5F4),
                    c(0xF5F5F4), a(0.12, 0xF5F5F4), c(0xD6D3D1), a(0.08, 0xF5F5F4),
                    c(0xFFFFFF), a(0.16, 0xF5F5F4)),
            mk(true, c(0xD4D4D4), c(0x171717), c(0x2E2E2E), c(0xE5E5E5),
                    c(0x8A8A8A), c(0x222222), c(0xD4D4D4),
                    c(0x171717), c(0x202020), c(0x262626), c(0x333333),
                    c(0xE5E5E5), c(0x8A8A8A), a(0.07, 0xFFFFFF), a(0.13, 0xFFFFFF),
                    c(0xE5E5E5), a(0.10, 0xFFFFFF), c(0xB5B5B5), a(0.07, 0xFFFFFF),
                    c(0xF5F5F5), a(0.14, 0xFFFFFF))
    };

    private Kona() {
    }

    public static int count() {
        return NAMES.length;
    }

    public static int index() {
        int i = Config.getTheme();
        if (i < 0 || i >= NAMES.length) {
            i = 0;
        }
        return i;
    }

    public static boolean isDark(Context c) {
        int a = Config.getAppearance();
        if (a == 2) {
            return true;
        }
        if (a == 1) {
            return false;
        }
        try {
            int m = c.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return m == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }

    public static P of(int idx, boolean dark) {
        if (idx < 0 || idx >= NAMES.length) {
            idx = 0;
        }
        return dark ? DARK[idx] : LIGHT[idx];
    }

    public static P cur(Context c) {
        return of(index(), isDark(c));
    }
}
