package com.sr3launcher;

import java.util.ArrayList;
import java.util.List;

/** Описание игр, которые настраиваются общим экраном GameActivity: ключи файла настроек, варианты значений, пресеты. */
final class Games {
    private Games() {}

    /** Один параметр: пишется во все перечисленные ключи (имя с «~» в начале: значение в формате «v, v, v»). */
    static final class Opt {
        final String title, hint, type;
        final String[] names, path, labels, values;
        final boolean q;     // следует пресетам «Минимум…Ультра»
        final int thr;       // для переключателей: с какого уровня пресета включено (5: никогда)
        final boolean isFps; // параметр лимита FPS (для авто-подбора)
        Opt(String title, String hint, String[] names, String[] path, String type, String[] labels, String[] values, boolean q, int thr) {
            this(title, hint, names, path, type, labels, values, q, thr, false);
        }
        Opt(String title, String hint, String[] names, String[] path, String type, String[] labels, String[] values, boolean q, int thr, boolean isFps) {
            this.title = title; this.hint = hint; this.names = names; this.path = path; this.type = type;
            this.labels = labels; this.values = values; this.q = q; this.thr = thr; this.isFps = isFps;
        }
    }

    static final class Group {
        final String title; final Opt[] opts;
        Group(String title, Opt... opts) { this.title = title; this.opts = opts; }
    }

    static final class Spec {
        String id, pkg, name, title, note;
        String[] setup;
        int bg, card, btn2, accent, text, muted;
        int[] presetRes = {540, 720, 900, 1080, 1080};
        String[][] force = new String[0][];
        Group[] groups;
    }

    static String hexD(double d) {
        long b = Double.doubleToLongBits(d);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) sb.append(String.format("%02x", (b >> (8 * i)) & 0xff));
        return sb.toString();
    }

    private static String[] a(String... s) { return s; }

    private static Opt ladder(String title, String hint, String[] names, String[] path, String[] labels, String[] values) {
        return new Opt(title, hint, names, path, "string", labels, values, true, 0);
    }

    private static Opt toggle(String title, String hint, String[] names, String[] path, int thr) {
        return new Opt(title, hint, names, path, "integer",
            Lang.isRu() ? a("Выкл.", "Вкл.") : a("Off", "On"), a("0", "1"), thr < 5, thr);
    }

    private static Opt fixed(String title, String hint, String[] names, String[] path, String type, String[] labels, String[] values) {
        return new Opt(title, hint, names, path, type, labels, values, false, 5);
    }

    private static Opt fpsOpt(String[] names) {
        return new Opt(Lang.t("Лимит FPS", "FPS limit"), "", names, null, "integer",
            a("30", "60", "90", "120"), a("30", "60", "90", "120"), false, 5, true);
    }

    private static String[] prof(String base) { return a(base, base + "_battery", base + "_graphics"); }

    private static Spec base(String id, String pkg, String name, String title, String vendor, String game,
                             int bg, int card, int btn2, int accent) {
        Spec s = new Spec();
        s.id = id; s.pkg = pkg; s.name = name; s.title = title;
        s.setup = a("HKEY_CURRENT_USER", "Software", vendor, game, "Setup");
        s.bg = bg; s.card = card; s.btn2 = btn2; s.accent = accent;
        s.text = 0xFFEFF2F5; s.muted = 0xFF93A0AB;
        return s;
    }

    private static String[] lLow4() { return Lang.isRu() ? a("Минимум", "Низкое", "Среднее", "Высокое") : a("Minimum", "Low", "Medium", "High"); }
    private static String[] lNum4() { return Lang.isRu() ? a("Минимум", "Низко", "Средне", "Высоко") : a("Minimum", "Low", "Medium", "High"); }
    private static String[] lOff4() { return Lang.isRu() ? a("Выкл.", "Низкое", "Среднее", "Высокое") : a("Off", "Low", "Medium", "High"); }
    private static String[] lLmh() { return Lang.isRu() ? a("Низкое", "Среднее", "Высокое") : a("Low", "Medium", "High"); }

    private static List<Spec> all;
    private static Boolean builtRu;

    static void reset() {
        all = null;
        builtRu = null;
    }

    static List<Spec> all() {
        boolean ru = Lang.isRu();
        if (all != null && builtRu != null && builtRu == ru) return all;
        String[] L_LOW4 = lLow4();
        String[] L_OFF4 = lOff4();
        String[] L_LMH = lLmh();
        List<Spec> l = new ArrayList<Spec>();

        // ---- GRID Autosport
        Spec g = base("gas", "com.feralinteractive.gridautosport_edition_android", "GRID Autosport", "GRID AUTOSPORT",
            "Feral Interactive", "GRID Autosport", 0xFF14110A, 0xFF211C12, 0xFF37301F, 0xFFFFB020);
        g.force = new String[][] {{"gfxconfig_preset_name", "custom"}, {"gfxconfig_high_preset_name", "custom"}};
        g.note = Lang.t(
            "Пишется в профили «обычный» и «высокий» (gfxconfig_ и gfxconfig_high_). Профиль энергосбережения не трогаем.",
            "Written to normal and high profiles (gfxconfig_ and gfxconfig_high_). Battery saver profile is left untouched.");
        g.groups = new Group[] {
            new Group(Lang.t("Графика", "Graphics"),
                ladder(Lang.t("Тени", "Shadows"), "", a("gfxconfig_shadows", "gfxconfig_high_shadows"), null, L_LOW4, a("ultralow", "low", "medium", "high")),
                ladder(Lang.t("Текстуры", "Textures"), "", a("gfxconfig_textures", "gfxconfig_high_textures"), null, L_LMH, a("low", "medium", "high")),
                ladder(Lang.t("Вода", "Water"), "", a("gfxconfig_water", "gfxconfig_high_water"), null, L_LMH, a("low", "medium", "high")),
                ladder(Lang.t("Частицы", "Particles"), "", a("gfxconfig_particles", "gfxconfig_high_particles"), null, L_OFF4, a("off", "low", "medium", "high")),
                ladder(Lang.t("Толпа", "Crowd"), "", a("gfxconfig_crowd", "gfxconfig_high_crowd"), null, L_LOW4, a("ultralow", "low", "medium", "high")),
                ladder(Lang.t("Отражения на машинах", "Car reflections"), "", a("gfxconfig_car_reflection", "gfxconfig_high_car_reflection"), null, L_LMH, a("low", "medium", "high")),
                ladder(Lang.t("Затенение углов (AO)", "Ambient occlusion (AO)"), Lang.t("Чем выше, тем темнее картинка", "Higher values make the image darker"),
                    a("gfxconfig_dynamic_ambient_occ", "gfxconfig_high_dynamic_ambient_occ"), null, L_LOW4, a("ultralow", "low", "medium", "high")),
                ladder(Lang.t("Фильтрация текстур", "Texture filtering"), "", a("gfxconfig_anisotropic_filtering", "gfxconfig_high_anisotropic_filtering"), null, L_OFF4, a("off", "low", "medium", "high")),
                new Opt(Lang.t("Масштаб рендера", "Render scale"), Lang.t("Процент от выбранного разрешения", "Percentage of selected resolution"),
                    a("gfxconfig_window_scale", "gfxconfig_high_window_scale"), null, "integer",
                    a("60%", "70%", "80%", "90%", "100%"), a("60", "70", "80", "90", "100"), true, 0),
                toggle(Lang.t("Сглаживание FXAA", "FXAA anti-aliasing"), "", a("FeralUseFXAA"), null, 1)),
            new Group(Lang.t("Динамическое разрешение", "Dynamic resolution"),
                toggle(Lang.t("Включено", "Enabled"), Lang.t("Разрешение подстраивается под нагрузку", "Resolution adjusts automatically under load"), a("Enable"), a("DynamicResolutionScaling"), 5),
                new Opt(Lang.t("Минимальный масштаб", "Minimum scale"), Lang.t("Ниже этого DRS не опускает", "DRS will not drop below this"), a("MinScaling"), a("DynamicResolutionScaling"), "binary",
                    a("50%", "60%", "70%", "80%", "90%", "100%"),
                    a(hexD(0.5), hexD(0.6), hexD(0.7), hexD(0.8), hexD(0.9), hexD(1.0)), true, 0)),
            new Group(Lang.t("Частота кадров", "Frame rate"),
                fpsOpt(a("gfxconfig_max_fps", "gfxconfig_high_max_fps")))
        };
        l.add(g);

        // ---- Hitman: Blood Money
        Spec b = base("bm", "com.feralinteractive.hitmanbloodmoney_android", "Hitman: Blood Money", "HITMAN: BLOOD MONEY",
            "Feral Interactive", "Hitman Blood Money", 0xFF0E0B0B, 0xFF1D1416, 0xFF32222A, 0xFFE04848);
        b.note = Lang.t(
            "В файле игры немного графических параметров: тени, апскейлер и FXAA. Основной рычаг: разрешение.",
            "This game exposes few graphics options in its config file: shadows, upscaler, and FXAA. Resolution has the biggest impact.");
        String[] sh = a("512", "1024", "1536", "2048");
        String[] shl = a("512", "1024", "1536", "2048");
        b.groups = new Group[] {
            new Group(Lang.t("Графика", "Graphics"),
                new Opt(Lang.t("Разрешение теней", "Shadow resolution"), "", a("ShadowResolution"), null, "integer", shl, sh, true, 0),
                new Opt(Lang.t("Тени от солнца", "Sun shadows"), Lang.t("Записывается и в профили энергосбережения/производительности", "Also written to battery/performance profiles"),
                    a("DirectionalShadowResolution", "~DirectionalShadowResolution_battery", "~DirectionalShadowResolution_graphics", "~DirectionalShadowResolution_perf", "~DirectionalShadowResolution_plus"),
                    null, "integer", shl, sh, true, 0),
                toggle(Lang.t("Апскейлер", "Upscaler"), Lang.t("Рисует в меньшем разрешении и растягивает", "Renders at a lower resolution and scales up"), a("UseUpscaler"), null, 5),
                fixed(Lang.t("Сглаживание FXAA", "FXAA anti-aliasing"), Lang.t("Значения 1…3 не проверены", "Values 1-3 are untested"),
                    a("~FXAAPreset_battery", "~FXAAPreset_graphics", "~FXAAPreset_perf", "~FXAAPreset_plus"), null, "string",
                    a(Lang.t("Выкл.", "Off"), "1", "2", "3"), a("0", "1", "2", "3")))
        };
        l.add(b);

        // ---- XCOM 2
        Spec x = base("xc", "com.feralinteractive.xcom2_android", "XCOM 2 Collection", "XCOM 2 COLLECTION",
            "Feral Interactive", "XCOM 2", 0xFF0A1416, 0xFF122428, 0xFF1D3A3F, 0xFF3FD2C7);
        x.note = Lang.t(
            "Параметры пишутся во все три профиля игры (обычный, батарея, графика). Максимальные значения (3) проверены не везде.",
            "Options are written to all three game profiles (normal, battery, graphics). Max values (3) are not tested everywhere.");
        x.groups = new Group[] {
            new Group(Lang.t("Графика", "Graphics"),
                ladder2(Lang.t("Качество теней", "Shadow quality"), "GFXShadowQuality"),
                ladder2(Lang.t("Текстуры", "Textures"), "GFXTextureDetail"),
                ladder2(Lang.t("Фильтрация текстур", "Texture filtering"), "GFXTextureFiltering"),
                ladder2(Lang.t("Дальность прорисовки", "Draw distance"), "GFXMaxDrawDistance"),
                ladder2(Lang.t("Эффекты", "Effects"), "GFXEffects"),
                toggle2(Lang.t("Затенение углов (AO)", "Ambient occlusion (AO)"), "GFXAmbientOcclusion", 3),
                toggle2(Lang.t("Свечение (Bloom)", "Bloom"), "GFXBloom", 2),
                toggle2(Lang.t("Следы и декали", "Decals"), "GFXDecals", 1),
                toggle2(Lang.t("Глубина резкости", "Depth of field"), "GFXDepthOfField", 4),
                toggle2(Lang.t("Грязь на объективе", "Dirty lens"), "GFXDirtyLens", 5),
                toggle2(Lang.t("Отражения в экране (SSR)", "Screen-space reflections (SSR)"), "GFXScreenSpaceReflections", 4),
                toggle2(Lang.t("Подповерхностное рассеяние", "Subsurface scattering"), "GFXSubsurfaceScattering", 3),
                toggle2(Lang.t("Сглаживание FXAA", "FXAA anti-aliasing"), "GFXFXAA", 1),
                new Opt(Lang.t("Масштаб разрешения", "Resolution scale"),
                    Lang.t("Умножается на выбранное разрешение; 100% = без масштабирования", "Multiplied by selected resolution; 100% = no scaling"),
                    a("GameResolutionScaleNumerator"), null, "integer",
                    a("50%", "60%", "70%", "80%", "90%", "100%"), a("5000", "6000", "7000", "8000", "9000", "10000"), true, 0)),
            new Group(Lang.t("Частота кадров", "Frame rate"),
                fpsOpt(prof("NonIdleFPS")))
        };
        l.add(x);

        // ---- Tropico
        Spec t = base("tp", "com.feralinteractive.tropico3", "Tropico", "TROPICO",
            "Haemimont Games", "Tropico 3: Gold Edition", 0xFF0B1410, 0xFF13241B, 0xFF1F3B2D, 0xFF4FC36A);
        String[] gfx = a("GFX");
        t.note = Lang.t(
            "Значения «Среднее» и «Низкое» у некоторых параметров игра может не знать, тогда оставит ближайшее.",
            "The game may not recognize Medium or Low for some options and will fall back to the nearest supported value.");
        t.groups = new Group[] {
            new Group(Lang.t("Графика", "Graphics"),
                ladder(Lang.t("Тени", "Shadows"), "", a("ShadowQuality"), gfx, L_LMH, a("Low", "Medium", "High")),
                ladder(Lang.t("Текстуры", "Textures"), "", a("TextureLevel"), gfx, L_LMH, a("Low", "Medium", "High")),
                ladder(Lang.t("Дальность прорисовки", "Draw distance"), "", a("ViewDistance"), gfx, L_LMH, a("Low", "Medium", "High")),
                ladder(Lang.t("Вода", "Water"), "", a("WaterQuality"), gfx, L_LMH, a("Low", "Medium", "High")),
                ladder(Lang.t("Ландшафт", "Terrain"), "", a("TerrainQuality"), gfx, L_LMH, a("Low", "Medium", "High")),
                ladder(Lang.t("Трава", "Grass"), "", a("GrassQuality"), gfx, L_OFF4, a("Off", "Low", "Medium", "High")),
                ladder(Lang.t("Фильтрация текстур", "Texture filtering"), "", a("Anisotropy"), gfx, L_OFF4, a("Off", "Low", "Medium", "High")))
        };
        l.add(t);

        all = l;
        builtRu = ru;
        return l;
    }

    private static Opt ladder2(String title, String key) {
        return new Opt(title, "", prof(key), null, "integer", lNum4(), a("0", "1", "2", "3"), true, 0);
    }

    private static Opt toggle2(String title, String key, int thr) {
        return toggle(title, "", prof(key), null, thr);
    }

    static Spec byId(String id) {
        for (Spec s : all()) if (s.id.equals(id)) return s;
        return null;
    }
}
