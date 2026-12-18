package com.local.gittoolbox;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

public class I18nBundleTest {
    private static final Map<String, Locale> LOCALES = new LinkedHashMap<>();

    static {
        LOCALES.put("zh_CN", Locale.SIMPLIFIED_CHINESE);
        LOCALES.put("zh_TW", Locale.TRADITIONAL_CHINESE);
        LOCALES.put("ja", Locale.JAPANESE);
        LOCALES.put("ko", Locale.KOREAN);
        LOCALES.put("ru", Locale.forLanguageTag("ru"));
        LOCALES.put("es", Locale.forLanguageTag("es"));
        LOCALES.put("pt", Locale.forLanguageTag("pt"));
    }

    @Test
    public void allBundlesHaveSameKeysAndNonBlankValuesAsEnglish() {
        ResourceBundle en = ResourceBundle.getBundle(GitToolBoxBundle.BUNDLE, Locale.ENGLISH);
        TreeSet<String> enKeys = new TreeSet<>(en.keySet());
        for (String key : enKeys) {
            assertFalse("blank en value for " + key, en.getString(key).isBlank());
        }
        for (Map.Entry<String, Locale> entry : LOCALES.entrySet()) {
            ResourceBundle bundle = ResourceBundle.getBundle(GitToolBoxBundle.BUNDLE, entry.getValue());
            assertEquals("keys for " + entry.getKey(), enKeys, new TreeSet<>(bundle.keySet()));
            for (String key : enKeys) {
                assertFalse("blank " + entry.getKey() + " value for " + key, bundle.getString(key).isBlank());
            }
        }
    }

    @Test
    public void bundlesAreLocalized() {
        ResourceBundle en = ResourceBundle.getBundle(GitToolBoxBundle.BUNDLE, Locale.ENGLISH);
        assertEquals("just now", en.getString("date.justNow"));
        assertEquals("Fetch All Repositories", en.getString("action.LocalGitToolBox.FetchAll.text"));

        String[][] expectations = {
                {"zh_CN", "just_now", "刚刚", "action", "获取所有仓库"},
                {"zh_TW", "just_now", "剛剛", "action", "取得所有儲存庫"},
                {"ja", "just_now", "たった今", "action", "すべてのリポジトリを取得"},
                {"ko", "just_now", "방금 전", "action", "모든 저장소 가져오기"},
                {"ru", "just_now", "только что", "action", "Получить все репозитории"},
                {"es", "just_now", "ahora mismo", "action", "Obtener todos los repositorios"},
                {"pt", "just_now", "agora mesmo", "action", "Buscar todos os repositórios"},
        };
        for (String[] row : expectations) {
            String tag = row[0];
            ResourceBundle bundle = ResourceBundle.getBundle(GitToolBoxBundle.BUNDLE, LOCALES.get(tag));
            assertEquals(tag + " date.justNow", row[2], bundle.getString("date.justNow"));
            assertEquals(tag + " FetchAll", row[4], bundle.getString("action.LocalGitToolBox.FetchAll.text"));
            assertNotEquals(tag + " date.justNow must differ from English",
                    en.getString("date.justNow"), bundle.getString("date.justNow"));
            assertNotEquals(tag + " FetchAll must differ from English",
                    en.getString("action.LocalGitToolBox.FetchAll.text"),
                    bundle.getString("action.LocalGitToolBox.FetchAll.text"));
            assertNotEquals(tag + " settings.inlineBlame must differ from English",
                    en.getString("settings.inlineBlame"), bundle.getString("settings.inlineBlame"));
            assertNotEquals(tag + " blame.unknownAuthor must differ from English",
                    en.getString("blame.unknownAuthor"), bundle.getString("blame.unknownAuthor"));
        }
    }
}
