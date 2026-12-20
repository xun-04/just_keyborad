package justkeyboard.subscribes;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import justkeyboard.panels.ConfigPanel;

@SpireInitializer
public class PostInitializeSubscribe implements
        PostInitializeSubscriber
{
    public PostInitializeSubscribe() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new PostInitializeSubscribe();
    }

    @Override
    public void receivePostInitialize() {
        Texture badgeTexture = ImageMaster.loadImage("justkeyboardResources/images/badge.png");
        BaseMod.registerModBadge(badgeTexture, "按键出牌", "xunxun+deepseek", "鼠标放在需要出的牌上，按一下快捷键就出牌/结束回合。", new ConfigPanel());
    }
}
