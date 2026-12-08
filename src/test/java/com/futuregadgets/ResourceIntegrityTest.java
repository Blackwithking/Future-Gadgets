package com.futuregadgets;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 资源完整性测试(纯文件断言,不启动 MC 运行时)。
 *
 * 锚点:语言文件中的 {@code gadget.futuregadgets.<id>} 键集合就是道具 id 清单,
 * 而语言文件由 datagen 从 GadgetType 枚举生成,因此枚举的完整性会传导到本测试。
 * 断言每个道具 id 在模型/贴图/配方/双语言中都有对应文件与键,漏一项即失败。
 */
class ResourceIntegrityTest {
    private static final Path GENERATED_LANG =
            Path.of("src", "generated", "resources", "assets", "futuregadgets", "lang");
    private static final Path GENERATED_MODELS =
            Path.of("src", "generated", "resources", "assets", "futuregadgets", "models", "item");
    private static final Path TEXTURES =
            Path.of("src", "main", "resources", "assets", "futuregadgets", "textures", "item");
    private static final Path RECIPES =
            Path.of("src", "main", "resources", "data", "futuregadgets", "recipes");

    private static JsonObject loadLang(String locale) throws IOException {
        Path file = GENERATED_LANG.resolve(locale + ".json");
        assertTrue(Files.isRegularFile(file), "语言文件缺失: " + file);
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    /** 从 gadget.* 键提取道具 id 清单(即注册表事实源)。 */
    private static Set<String> gadgetIds(JsonObject lang) {
        Set<String> ids = new TreeSet<>();
        for (Map.Entry<String, JsonElement> entry : lang.entrySet()) {
            String key = entry.getKey();
            String prefix = "gadget.futuregadgets.";
            if (key.startsWith(prefix)) {
                ids.add(key.substring(prefix.length()));
            }
        }
        return ids;
    }

    @Test
    void langKeySetsMatch() throws IOException {
        JsonObject en = loadLang("en_us");
        JsonObject zh = loadLang("zh_cn");
        Set<String> enKeys = new TreeSet<>(en.keySet());
        Set<String> zhKeys = new TreeSet<>(zh.keySet());
        assertEquals(enKeys, zhKeys, "双语语言文件的键集合必须完全一致");
        assertFalse(enKeys.isEmpty(), "语言文件不应为空");
    }

    @Test
    void everyGadgetHasCompleteResources() throws IOException {
        JsonObject en = loadLang("en_us");
        JsonObject zh = loadLang("zh_cn");
        Set<String> ids = gadgetIds(en);
        assertFalse(ids.isEmpty(), "未从语言文件解析到任何道具 id");

        List<String> problems = new ArrayList<>();
        for (String id : ids) {
            String itemKey = "item.futuregadgets." + id;
            String usageKey = "tooltip.futuregadgets." + id + ".usage";
            if (!en.has(itemKey) || !zh.has(itemKey)) {
                problems.add("缺少物品名键: " + itemKey);
            }
            if (!en.has(usageKey) || !zh.has(usageKey)) {
                problems.add("缺少用法提示键: " + usageKey);
            }
            if (!Files.isRegularFile(GENERATED_MODELS.resolve(id + ".json"))) {
                problems.add("缺少生成模型: " + id + ".json");
            }
            if (!Files.isRegularFile(TEXTURES.resolve(id + ".png"))) {
                problems.add("缺少贴图: " + id + ".png");
            }
            if (!Files.isRegularFile(RECIPES.resolve(id + ".json"))) {
                problems.add("缺少配方: " + id + ".json");
            }
        }
        assertTrue(problems.isEmpty(), "资源完整性检查失败:\n" + String.join("\n", problems));
    }

    @Test
    void chineseTranslationsPresent() throws IOException {
        JsonObject en = loadLang("en_us");
        JsonObject zh = loadLang("zh_cn");
        List<String> problems = new ArrayList<>();
        for (String id : gadgetIds(en)) {
            String itemKey = "item.futuregadgets." + id;
            if (!zh.has(itemKey)) {
                continue;
            }
            String zhValue = zh.get(itemKey).getAsString();
            String enValue = en.has(itemKey) ? en.get(itemKey).getAsString() : "";
            if (zhValue.isBlank()) {
                problems.add("中文物品名为空: " + id);
            } else if (zhValue.equals(enValue)) {
                problems.add("中文物品名未翻译(与英文相同): " + id);
            }
        }
        assertTrue(problems.isEmpty(), "中文翻译检查失败:\n" + String.join("\n", problems));
        // 粗查:中文物品名应包含非 ASCII 字符(防止写入 mojibake 或占位)。
        for (String id : gadgetIds(en)) {
            String zhValue = zh.get("item.futuregadgets." + id).getAsString();
            assertNotEquals(zhValue.chars().allMatch(c -> c < 128), true,
                    "中文物品名疑似未翻译: " + id + " = " + zhValue);
        }
    }
}
