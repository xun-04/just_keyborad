package justkeyboard.patchs;

import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.GameCursor;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import justkeyboard.config.KeyBindings;

import java.lang.reflect.Field;
import java.util.ArrayList;

@SpirePatch(
        clz = AbstractPlayer.class,
        method = "updateInput"
)
public class PlayCardKeyPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(AbstractPlayer __instance) {
        int key = KeyBindings.getPlayKey();
        if (key <= 0 || !Gdx.input.isKeyJustPressed(key)) {
            return SpireReturn.Continue();
        }

        if (!canUsePlayKey(__instance)) {
            return SpireReturn.Continue();
        }

        AbstractCard card = __instance.hoveredCard;
        if (card == null || ClickCardPatch.isCardQueued(card)) {
            return SpireReturn.Continue();
        }

        if (card.target == AbstractCard.CardTarget.ENEMY || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY) {
            ArrayList<AbstractMonster> monsters = ClickCardPatch.getAvailableMonsters();
            if (monsters.isEmpty()) {
                return SpireReturn.Return();
            }
            if (monsters.size() > 1) {
                enterMouseTargetMode(__instance, card);
                return SpireReturn.Return();
            }
            ClickCardPatch.playCard(__instance, monsters.get(0));
            return SpireReturn.Return();
        }

        ClickCardPatch.playCard(__instance, null);
        return SpireReturn.Return();
    }

    private static boolean canUsePlayKey(AbstractPlayer player) {
        if (player != AbstractDungeon.player) {
            return false;
        }
        if (AbstractDungeon.isScreenUp) {
            return false;
        }
        if (player.endTurnQueued || player.isDraggingCard || player.inSingleTargetMode || player.viewingRelics) {
            return false;
        }
        if (AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return false;
        }
        if (AbstractDungeon.overlayMenu == null || AbstractDungeon.overlayMenu.endTurnButton == null) {
            return false;
        }
        return AbstractDungeon.overlayMenu.endTurnButton.enabled && !AbstractDungeon.actionManager.turnHasEnded;
    }

    private static void enterMouseTargetMode(AbstractPlayer player, AbstractCard card) {
        player.hoveredCard = card;
        card.setAngle(0.0f, false);
        card.untip();
        player.hand.refreshHandLayout();

        player.inSingleTargetMode = true;
        player.isInKeyboardMode = false;
        player.isDraggingCard = false;
        player.isHoveringDropZone = false;

        card.target_x = Settings.WIDTH / 2.0f;
        card.target_y = (AbstractCard.IMG_HEIGHT * 0.75f) / 2.5f;
        card.targetDrawScale = 0.7f;
        GameCursor.hidden = true;

        setTargetModeFields(player, InputHelper.mX, InputHelper.mY);
    }

    private static void setTargetModeFields(AbstractPlayer player, float x, float y) {
        try {
            Field arrowX = AbstractPlayer.class.getDeclaredField("arrowX");
            Field arrowY = AbstractPlayer.class.getDeclaredField("arrowY");
            Field hoverStartLine = AbstractPlayer.class.getDeclaredField("hoverStartLine");
            Field hoveredMonster = AbstractPlayer.class.getDeclaredField("hoveredMonster");
            arrowX.setAccessible(true);
            arrowY.setAccessible(true);
            hoverStartLine.setAccessible(true);
            hoveredMonster.setAccessible(true);
            arrowX.setFloat(player, x);
            arrowY.setFloat(player, y);
            hoverStartLine.setFloat(player, y + 140.0f * Settings.scale);
            hoveredMonster.set(player, null);
        } catch (Exception ignored) {
        }
    }
}
