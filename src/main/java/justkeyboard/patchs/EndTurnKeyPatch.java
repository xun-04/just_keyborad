package justkeyboard.patchs;

import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import justkeyboard.config.KeyBindings;

@SpirePatch(
        clz = AbstractPlayer.class,
        method = "updateInput"
)
public class EndTurnKeyPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(AbstractPlayer __instance) {
        int key = KeyBindings.getEndTurnKey();
        if (key <= 0 || !Gdx.input.isKeyJustPressed(key)) {
            return SpireReturn.Continue();
        }
        if (__instance != AbstractDungeon.player || AbstractDungeon.isScreenUp) {
            return SpireReturn.Continue();
        }
        if (AbstractDungeon.overlayMenu == null || AbstractDungeon.overlayMenu.endTurnButton == null
                || !AbstractDungeon.overlayMenu.endTurnButton.enabled) {
            return SpireReturn.Continue();
        }

        // 先于原生输入处理结束回合，避免结束回合键同时被游戏当作确认键使用。
        AbstractDungeon.overlayMenu.endTurnButton.disable(true);
        return SpireReturn.Return();
    }
}
