package justkeyboard.patchs;

import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.controller.CInputHelper;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;

@SpirePatch(
        clz = AbstractPlayer.class,
        method = "clickAndDragCards"
)
public class ClickCardPatch {

    public static final Logger logger = LogManager.getLogger(ClickCardPatch.class.getName());

    @SpireInsertPatch(
            rlocs = {28, 15}
    )
    public static void Insert(AbstractPlayer __instance) {
        // 保留原生数字键选牌，并与鼠标点击共用同一套自动出牌规则
        AbstractCard hotkeyCard = null;
        try {
            hotkeyCard = InputHelper.getCardSelectedByHotkey(__instance.hand);
        } catch (Throwable ignored) { }

        boolean clickTriggered = (InputHelper.justClickedLeft || CInputHelper.isJustPressed(0));
        boolean hotkeyTriggered = (hotkeyCard != null);

        if (((clickTriggered && __instance.hoveredCard != null) || hotkeyTriggered) && !AbstractDungeon.isScreenUp) {
            AbstractCard clickedCard = hotkeyTriggered ? hotkeyCard : __instance.hoveredCard;

            if (hotkeyTriggered) {
                __instance.hoveredCard = clickedCard;
                logger.info("热键选择了卡牌: {}", clickedCard);
            } else if (clickTriggered) {
                logger.info("点击了卡牌: {}", clickedCard);
            }

            ArrayList<AbstractMonster> availableMonsters = getAvailableMonsters();
            logger.info("怪物: {}", availableMonsters);

            if (canAutoPlay(clickedCard, availableMonsters, hotkeyTriggered)) {
                playCard(__instance, getTargetMonster(clickedCard, availableMonsters));
            } else if (hotkeyTriggered) {
                // 数字键仅选中但不自动出牌：保持选中，交由原生鼠标/键盘操作
                return;
            }
        }
    }

    static ArrayList<AbstractMonster> getAvailableMonsters() {
        ArrayList<AbstractMonster> availableMonsters = new ArrayList<>();
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (!m.escaped && !m.isDead && !m.halfDead) {
                availableMonsters.add(m);
            }
        }
        return availableMonsters;
    }

    static boolean canAutoPlay(AbstractCard card, ArrayList<AbstractMonster> monsters, boolean keyboard) {
        if (needsTarget(card) && monsters.isEmpty()) {
            return false;
        }

        switch (card.target) {
            case ENEMY:
                return monsters.size() == 1;
            case ALL_ENEMY:
                return true;
            case SELF:
                return true;
            case NONE:
                return true;
            case SELF_AND_ENEMY:
                return !keyboard || monsters.size() == 1;
            default:
                return false;
        }
    }

    static AbstractMonster getTargetMonster(AbstractCard card, ArrayList<AbstractMonster> monsters) {
        if (needsTarget(card) && !monsters.isEmpty()) {
            return monsters.get(0);
        }
        return null;
    }

    static boolean needsTarget(AbstractCard card) {
        return card.target == AbstractCard.CardTarget.ENEMY || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY;
    }

    static void playCard(AbstractPlayer player, AbstractMonster target) {
        try {
            Field field = AbstractPlayer.class.getDeclaredField("hoveredMonster");
            field.setAccessible(true);
            field.set(player, target);

            Method playCardMethod = AbstractPlayer.class.getDeclaredMethod("playCard");
            playCardMethod.setAccessible(true);
            playCardMethod.invoke(player);
        } catch (NoSuchMethodException e) {
            logger.error("找不到playCard方法", e);
        } catch (IllegalAccessException e) {
            logger.error("无法访问playCard方法", e);
        } catch (InvocationTargetException e) {
            logger.error("调用playCard方法失败", e);
        } catch (NoSuchFieldException e) {
            logger.error("找不到hoveredMonster字段", e);
        }
    }

    static boolean isCardQueued(AbstractCard card) {
        for (CardQueueItem item : AbstractDungeon.actionManager.cardQueue) {
            if (item.card == card) {
                return true;
            }
        }
        return false;
    }
}
