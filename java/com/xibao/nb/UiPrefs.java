package com.xibao.nb;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;

/**
 * 外观偏好：主题色（预设 / 自定义 / 跟随壁纸）、全局字体大小、
 * 自定义字体（TTF/OTF 导入）、下载文件名去表情开关。
 * 全部存 dyp_pref，与 MainActivity 共用同一份 SharedPreferences。
 */
final class UiPrefs {
    private UiPrefs(){}

    static final String SP = "dyp_pref";
    static final int BRAND = 0xFF2EE6A8;

    static final String KEY_ACCENT_MODE = "accent_mode";   // preset / wallpaper / custom
    static final String KEY_ACCENT_COLOR = "accent_color"; // preset/custom 的颜色值
    static final String KEY_FONT_SCALE = "font_scale";     // 0.85 ~ 1.30
    static final String KEY_FONT_NAME = "font_name";       // 导入字体显示名，空=系统默认
    // ===== 析宝 D 风格主题：跟随系统（默认）/ 浅色 / 深色 =====
    static final String KEY_THEME_MODE = "theme_mode"; // follow / light / dark
    static final String[] THEME_NAMES = {"跟随系统","浅色","深色"};
    // bg1,bg2,surface,alt,stroke,text,sub,hint,accent
    static final int[] PAL_DARK = {
        0xFF0D1626,0xFF0A101D,0xFF16233A,0xFF1B2B47,0xFF2A3D5F,
        0xFFF2F6FF,0xFFA9B8D0,0xFF7186A6,0xFF2EE6A8};
    static final int[] PAL_LIGHT = {
        0xFFEDF3FB,0xFFE1ECFA,0xFFFFFFFF,0xFFEEF4FC,0xFFD7E3F2,
        0xFF10233F,0xFF54677F,0xFF93A5BB,0xFF0DBE8B};
    static String themeMode(Context ctx){
        String m = prefs(ctx).getString(KEY_THEME_MODE, "follow");
        if("light".equals(m) || "dark".equals(m)) return m;
        return "follow";
    }
    static void setThemeMode(Context ctx, String mode){
        prefs(ctx).edit().putString(KEY_THEME_MODE, mode).apply();
    }
    static boolean systemDark(Context ctx){
        try{
            int mode = ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }catch(Throwable t){ return false; }
    }
    /** 当前实际生效是否深色（跟随系统时看系统） */
    static boolean themeDark(Context ctx){
        String m = themeMode(ctx);
        if("dark".equals(m)) return true;
        if("light".equals(m)) return false;
        return systemDark(ctx);
    }
    static int themeIndex(Context ctx){
        String m = themeMode(ctx);
        return "light".equals(m) ? 1 : ("dark".equals(m) ? 2 : 0);
    }
    static void setTheme(Context ctx, int i){
        setThemeMode(ctx, i == 1 ? "light" : (i == 2 ? "dark" : "follow"));
    }
    static int[] palette(Context ctx){ return themeDark(ctx) ? PAL_DARK : PAL_LIGHT; }
    static final String KEY_STRIP_EMOJI = "strip_emoji_name"; // 文件名去表情，默认开

    /** 预设主题色：名称 + 颜色 */
    static final String[] ACCENT_NAMES = {
        "薄荷绿（默认）", "电光蓝", "葡萄紫", "活力橙", "樱花粉", "湖水青", "珊瑚红", "高级灰"
    };
    static final int[] ACCENT_COLORS = {
        0xFF2EE6A8, 0xFF2F7CF6, 0xFF7C4DFF, 0xFFFF7A1A,
        0xFFFF5C8A, 0xFF00A8A8, 0xFFFE2C55, 0xFF5B6472
    };

    private static SharedPreferences prefs(Context ctx){
        return ctx.getSharedPreferences(SP, Context.MODE_PRIVATE);
    }

    // ================= 主题色 =================
    static String accentMode(Context ctx){
        return prefs(ctx).getString(KEY_ACCENT_MODE, "preset");
    }

    static void setAccentPreset(Context ctx, int color){
        prefs(ctx).edit().putString(KEY_ACCENT_MODE, "preset")
                .putInt(KEY_ACCENT_COLOR, color).apply();
    }

    static void setAccentCustom(Context ctx, int color){
        prefs(ctx).edit().putString(KEY_ACCENT_MODE, "custom")
                .putInt(KEY_ACCENT_COLOR, color).apply();
    }

    static void setAccentWallpaper(Context ctx){
        prefs(ctx).edit().putString(KEY_ACCENT_MODE, "wallpaper").apply();
    }

    /** 当前生效的主题色。跟随壁纸：Android 12+ 用系统动态取色，
     *  Android 8.1+ 用 WallpaperColors 主色，再不行回落薄荷绿。 */
    static int accentColor(Context ctx){
        try{
            String mode = accentMode(ctx);
            if("wallpaper".equals(mode)){
                int c = wallpaperColor(ctx);
                if(c != 0) return c;
                return BRAND;
            }
            return prefs(ctx).getInt(KEY_ACCENT_COLOR, BRAND);
        }catch(Throwable t){ return BRAND; }
    }

    /** 主题色的半透明版（选中态底色等），alpha 0~255。 */
    static int accentSoft(Context ctx, int alpha){
        int c = accentColor(ctx);
        return (alpha << 24) | (c & 0x00FFFFFF);
    }

    private static int wallpaperColor(Context ctx){
        // Android 12+：Material You 系统取色（跟随壁纸）
        if(Build.VERSION.SDK_INT >= 31){
            try{
                boolean dark = (ctx.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
                int id = dark ? android.R.color.system_accent1_300
                              : android.R.color.system_accent1_600;
                return ctx.getResources().getColor(id, null);
            }catch(Throwable t){}
        }
        // Android 8.1+：壁纸主色
        if(Build.VERSION.SDK_INT >= 27){
            try{
                android.app.WallpaperManager wm =
                        (android.app.WallpaperManager) ctx.getSystemService(Context.WALLPAPER_SERVICE);
                if(wm != null){
                    android.app.WallpaperColors wc =
                            wm.getWallpaperColors(android.app.WallpaperManager.FLAG_SYSTEM);
                    if(wc != null && wc.getPrimaryColor() != null){
                        int c = wc.getPrimaryColor().toArgb();
                        // 太浅/太灰的主色不适合做强调色，压暗并提饱和
                        float[] hsv = new float[3];
                        Color.colorToHSV(c, hsv);
                        if(hsv[1] < 0.25f) hsv[1] = 0.25f;
                        if(hsv[2] > 0.85f) hsv[2] = 0.85f;
                        if(hsv[2] < 0.35f) hsv[2] = 0.35f;
                        return Color.HSVToColor(hsv);
                    }
                }
            }catch(Throwable t){}
        }
        return 0;
    }

    static String accentLabel(Context ctx){
        String mode = accentMode(ctx);
        if("wallpaper".equals(mode)) return "跟随壁纸 · 系统取色";
        int c = accentColor(ctx);
        for(int i = 0; i < ACCENT_COLORS.length; i++){
            if(ACCENT_COLORS[i] == c) return ACCENT_NAMES[i];
        }
        return String.format("自定义 #%06X", c & 0xFFFFFF);
    }

    // ================= 字体大小 =================
    static float fontScale(Context ctx){
        float v = prefs(ctx).getFloat(KEY_FONT_SCALE, 1.0f);
        if(v < 0.8f) v = 0.8f;
        if(v > 1.4f) v = 1.4f;
        return v;
    }

    static void setFontScale(Context ctx, float v){
        prefs(ctx).edit().putFloat(KEY_FONT_SCALE, v).apply();
    }

    /** attachBaseContext 里调用：按用户设置缩放全局字号（sp 全部生效）。 */
    static Context wrapFontScale(Context base){
        try{
            float scale = fontScale(base);
            if(Math.abs(scale - 1.0f) < 0.001f) return base;
            Configuration cfg = new Configuration(base.getResources().getConfiguration());
            cfg.fontScale = base.getResources().getConfiguration().fontScale * scale;
            return base.createConfigurationContext(cfg);
        }catch(Throwable t){ return base; }
    }

    // ================= 自定义字体 =================
    static File fontFile(Context ctx){
        File ttf = new File(ctx.getFilesDir(), "custom_font.ttf");
        if(ttf.exists()) return ttf;
        File otf = new File(ctx.getFilesDir(), "custom_font.otf");
        if(otf.exists()) return otf;
        return null;
    }

    static String fontName(Context ctx){
        return prefs(ctx).getString(KEY_FONT_NAME, "");
    }

    static void setFontName(Context ctx, String name){
        prefs(ctx).edit().putString(KEY_FONT_NAME, name == null ? "" : name).apply();
        cachedTypeface = null;
        cachedPath = null;
    }

    private static Typeface cachedTypeface;
    private static String cachedPath;

    /** 当前自定义字体，null = 用系统默认。 */
    static Typeface typeface(Context ctx){
        try{
            File f = fontFile(ctx);
            if(f == null) return null;
            if(cachedTypeface != null && f.getAbsolutePath().equals(cachedPath)
                    && f.lastModified() == cachedMtime){
                return cachedTypeface;
            }
            Typeface tf = Typeface.createFromFile(f);
            cachedTypeface = tf;
            cachedPath = f.getAbsolutePath();
            cachedMtime = f.lastModified();
            return tf;
        }catch(Throwable t){ return null; }
    }
    private static long cachedMtime;

    /** 把自定义字体刷到整棵视图树（保留原有粗细样式）。 */
    static void applyFontTree(Context ctx, View root){
        Typeface tf = typeface(ctx);
        if(tf == null || root == null) return;
        applyFontTree(tf, root);
    }

    private static void applyFontTree(Typeface tf, View v){
        try{
            if(v instanceof TextView){
                TextView tv = (TextView) v;
                int style = Typeface.NORMAL;
                try{
                    if(tv.getTypeface() != null) style = tv.getTypeface().getStyle();
                }catch(Throwable t){}
                tv.setTypeface(Typeface.create(tf, style));
            }
            if(v instanceof ViewGroup){
                ViewGroup g = (ViewGroup) v;
                for(int i = 0; i < g.getChildCount(); i++){
                    applyFontTree(tf, g.getChildAt(i));
                }
            }
        }catch(Throwable t){}
    }

    // ================= 文件名去表情 =================
    /** safeFileTitle 是静态方法读不到 prefs，用这个静态开关同步。 */
    static volatile boolean stripEmojiInName = true;

    static boolean stripEmoji(Context ctx){
        return prefs(ctx).getBoolean(KEY_STRIP_EMOJI, true);
    }

    static void setStripEmoji(Context ctx, boolean on){
        prefs(ctx).edit().putBoolean(KEY_STRIP_EMOJI, on).apply();
        stripEmojiInName = on;
    }

    static void init(Context ctx){
        stripEmojiInName = stripEmoji(ctx);
    }
}
