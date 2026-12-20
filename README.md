# 按键出牌 (JustKeyboard)

《杀戮尖塔》（Slay the Spire 1）Mod：鼠标放在需要出的牌上，按一下快捷键就出牌 / 结束回合。

| 项目 | 内容 |
| --- | --- |
| Mod 名称 | 按键出牌 |
| Mod ID | `justkeyboard` |
| 版本 | 0.1.2 |
| 作者 | xunxun+deepseek |
| 原版 | 河童 - Just Click / 点击打牌 |
| 适用游戏 | Slay the Spire 1（PC） |
| 前置 | ModTheSpire、BaseMod |

## 功能

- 鼠标悬停在手牌上，按出牌键直接打出，不需要拖动。
- 按结束回合键结束回合。
- 保留原版 Just Click 的鼠标左键点击自动出牌。
- 出牌键和结束回合键都可以在游戏内设置面板里修改。
- 处理与游戏原生按键的冲突，避免按下出牌键时误结束回合。
- 自动出牌的目标条件固定启用，设置面板只保留两个键位。

## 操作

| 操作 | 默认键 | 说明 |
| --- | --- | --- |
| 出牌 | 空格 | 鼠标悬停在手牌上按一下；没有悬停卡牌时不会出牌 |
| 结束回合 | E | 战斗中且结束回合按钮可用时生效 |
| 点击出牌 | 鼠标左键 | 原版点击自动出牌逻辑保留；需要选择敌人的牌在多个敌人时不会自动打出 |

出牌键只在战斗界面、当前玩家可正常操作手牌时生效（例如没有打开其他面板、没有拖牌或正在指向目标）。

### 自动出牌的目标规则

出牌键：

- 不需要选择敌人的牌：直接打出。
- 需要选择敌人的牌：
  - 场上只有一个可选敌人时，自动选择该敌人并打出；
  - 场上有多个敌人时，进入游戏的鼠标选敌模式，由你选择目标；
  - 场上没有可选敌人时，不打出。

鼠标左键点击：

- 需要选择敌人的牌只在场上只有一个可选敌人时自动打出；有多个敌人时不会自动选择目标，由你手动选择。

## 设置快捷键

1. 在游戏主菜单点击“按键出牌”的 Mod 徽章，打开设置面板。
2. 点击“出牌键”或“结束回合键”。
3. 按下新的按键；按 `Esc` 取消。
4. 修改会自动保存。

两个 Mod 快捷键不能使用同一个键；允许与游戏原生按键重叠。与原生按键重叠时的行为见下一节。

Windows 下配置保存在 `%LOCALAPPDATA%\ModTheSpire\justkeyboard\config.properties`。

## 与游戏原生按键的冲突

- 如果游戏原生的“结束回合”键和 Mod 的出牌键相同（例如都是空格），战斗中这个键会优先作为出牌键使用，原生键盘结束回合会被临时屏蔽，避免出牌时把回合结束掉。结束回合请用 Mod 的结束回合键（默认 E）或鼠标点击结束回合按钮。
- 如果游戏原生的“确认”键和 Mod 的结束回合键相同（例如都是 E），战斗界面中会优先结束回合；在菜单或其他界面中，`E` 仍然是游戏原生的确认键。
- 游戏按钮上的按键提示仍由游戏自己的设置决定，可能和 Mod 按键不一致。需要的话，可以在游戏设置里把原生“结束回合”键改成与 Mod 两个快捷键都不相同的键。

## 安装

1. 为 Slay the Spire 1 安装 **ModTheSpire** 和 **BaseMod**。
2. 将 `按键出牌.jar` 放入游戏目录的 `Mods` 文件夹。
3. 通过 ModTheSpire 启动游戏，在 Mod 列表中确认“按键出牌”已启用。

如果还没有 jar，可以按“从源码构建”一节自行构建。

不要和旧版 Just Click / 点击打牌同时启用，避免两套输入处理重复生效。

## 从源码构建

需要 JDK 8 或更高版本（项目按 Java 8 编译）、Maven，以及本地已安装的 Slay the Spire、ModTheSpire 和 BaseMod。

1. 修改 `pom.xml` 中的 `Steam.path`，指向你电脑上的 `steamapps` 目录。项目当前填写的是：

   ```xml
   <Steam.path>F:/SteamLibrary/steamapps</Steam.path>
   ```

2. 在项目根目录运行：

   ```bash
   mvn clean package
   ```

3. 构建产物为 `target/按键出牌.jar`；打包后插件会尝试将它复制到游戏的 `Mods` 目录。

## 项目结构

```text
justkeyboard/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/
    ├── java/justkeyboard/
    │   ├── config/KeyBindings.java
    │   ├── panels/ConfigPanel.java
    │   ├── panels/KeyBindButton.java
    │   ├── patchs/ClickCardPatch.java
    │   ├── patchs/PlayCardKeyPatch.java
    │   ├── patchs/EndTurnKeyPatch.java
    │   ├── patchs/NativeEndTurnSuppressPatch.java
    │   └── subscribes/PostInitializeSubscribe.java
    └── resources/
        ├── ModTheSpire.json
        └── justkeyboardResources/
            ├── images/badge.png
            └── localization/{zhs,eng}/ui.json
```

输入相关补丁都在 `patchs/` 目录：

- `ClickCardPatch`：鼠标点击和数字键选牌的自动出牌
- `PlayCardKeyPatch`：出牌键
- `EndTurnKeyPatch`：结束回合键
- `NativeEndTurnSuppressPatch`：处理原生结束回合键与出牌键重叠

## 已知限制

- 仅适用于 Slay the Spire 1，不适用于 Slay the Spire 2。
- 设置面板目前只提供简体中文和英文文本；游戏使用其他语言时，尚未做语言回退，设置面板可能无法正常加载。
- 快捷键绑定仅支持键盘按键，不支持鼠标或手柄按键。

## 致谢

- 原版 **Just Click / 点击打牌**：河童
- 本修改版：xunxun+deepseek
