package justkeyboard.panels;

import basemod.EasyConfigPanel;
import basemod.ModLabel;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.localization.UIStrings;
import justkeyboard.config.KeyBindings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ConfigPanel extends EasyConfigPanel {

    private static final Logger logger = LogManager.getLogger(ConfigPanel.class.getName());

    public static int play_key = Input.Keys.SPACE;
    public static int end_turn_key = Input.Keys.E;

    public ConfigPanel() {
        super("justkeyboard", getUIStrings(), "config");

        if (play_key <= 0 || play_key > KeyBindings.MAX_KEY_CODE) {
            play_key = Input.Keys.SPACE;
        }
        if (end_turn_key <= 0 || end_turn_key > KeyBindings.MAX_KEY_CODE) {
            end_turn_key = Input.Keys.E;
        }

        Map<String, String> text = getUIStrings().TEXT_DICT;
        addUIElement("play_key", new ModLabel(text.get("keybind_section"), 395.0f, 0.0f,
                Settings.CREAM_COLOR, FontHelper.charDescFont, this, label -> { }), 50.0f);
        addUIElement("play_key", new KeyBindButton(text.get("play_key"), text.get("press_key"), text.get("key_conflict"),
                this, 395.0f, true, () -> play_key, key -> {
                    play_key = key;
                    saveKeyBindings();
                }), 50.0f);
        addUIElement("end_turn_key", new KeyBindButton(text.get("end_turn_key"), text.get("press_key"), text.get("key_conflict"),
                this, 395.0f, false, () -> end_turn_key, key -> {
                    end_turn_key = key;
                    saveKeyBindings();
                }), 50.0f);
        addUIElement("end_turn_key", new ModLabel(text.get("keybind_hint"), 395.0f, 0.0f,
                Settings.CREAM_COLOR, FontHelper.charDescFont, this, label -> { }), 30.0f);
    }

    private void saveKeyBindings() {
        try {
            save();
        } catch (RuntimeException e) {
            logger.error("保存快捷键配置失败", e);
        }
    }

    @Override
    public void update() {
        super.update();
        if (!isUp) {
            KeyBindButton.cancelCapture();
        }
    }

    private static UIStrings getUIStrings() {
        String langPackDir = "justkeyboardResources" + File.separator + "localization" + File.separator + Settings.language.toString().toLowerCase();
        String uiPath = langPackDir + File.separator + "ui.json";
        Gson gson = new Gson();
        Type uiType = (new TypeToken<Map<String, UIStrings>>() {
        }).getType();
        Map<String, UIStrings> ui = gson.fromJson(loadJson(uiPath), uiType);
        return ui.get("justkeyboard:Config");
    }

    private static String loadJson(String jsonPath) {
        return Gdx.files.internal(jsonPath).readString(String.valueOf(StandardCharsets.UTF_8));
    }

}
