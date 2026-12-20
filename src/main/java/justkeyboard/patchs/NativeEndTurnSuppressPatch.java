package justkeyboard.patchs;

import com.badlogic.gdx.Input;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.helpers.input.InputAction;
import com.megacrit.cardcrawl.helpers.input.InputActionSet;
import com.megacrit.cardcrawl.ui.buttons.EndTurnButton;
import justkeyboard.config.KeyBindings;

/**
 * 游戏原生的键盘结束回合键如果与 mod 的出牌键相同（例如玩家把原生 End Turn
 * 设为空格），出牌时会第二次触发结束回合。这里在该按钮 update 期间临时禁用
 * 这个原生键盘动作，鼠标点击和 mod 的结束回合键不受影响。
 */
@SpirePatch(
        clz = EndTurnButton.class,
        method = "update"
)
public class NativeEndTurnSuppressPatch {

    private static final int NO_SAVED_KEY = Integer.MIN_VALUE;
    private static int savedEndTurnKey = NO_SAVED_KEY;

    @SpirePrefixPatch
    public static void Prefix(EndTurnButton __instance) {
        InputAction endTurn = InputActionSet.endTurn;
        if (endTurn != null && endTurn.getKey() == KeyBindings.getPlayKey()) {
            savedEndTurnKey = endTurn.getKey();
            endTurn.remap(Input.Keys.UNKNOWN);
        }
    }

    @SpirePostfixPatch
    public static void Postfix(EndTurnButton __instance) {
        if (savedEndTurnKey != NO_SAVED_KEY) {
            if (InputActionSet.endTurn != null) {
                InputActionSet.endTurn.remap(savedEndTurnKey);
            }
            savedEndTurnKey = NO_SAVED_KEY;
        }
    }
}
