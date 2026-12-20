package justkeyboard.config;

import com.badlogic.gdx.Input;
import com.megacrit.cardcrawl.helpers.input.InputAction;
import justkeyboard.panels.ConfigPanel;

public final class KeyBindings {

    public static final int MAX_KEY_CODE = 255;

    private KeyBindings() {
    }

    public static int getPlayKey() {
        return ConfigPanel.play_key;
    }

    public static int getEndTurnKey() {
        return ConfigPanel.end_turn_key;
    }

    /**
     * 配置界面捕获按键时调用。只要求两个 mod 快捷键不占用同一个键，
     * 允许与游戏自带动作键重叠；重叠时由战斗输入补丁优先处理 mod 动作。
     */
    public static boolean isKeyAllowed(int key, boolean playAction) {
        if (key <= 0 || key > MAX_KEY_CODE) {
            return false;
        }

        return playAction ? key != ConfigPanel.end_turn_key : key != ConfigPanel.play_key;
    }

    public static String getKeyName(int key) {
        try {
            String name = new InputAction(key).getKeyString();
            if (name != null && !name.isEmpty()) {
                return name;
            }
        } catch (Exception e) {
            // 忽略并尝试下面的通用名称
        }
        String name = Input.Keys.toString(key);
        return name != null ? name : String.valueOf(key);
    }
}
