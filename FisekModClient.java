package com.fisekmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;

public class FisekModClient implements ClientModInitializer {
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fisekmod.toggle", InputConstants.Type.KEYSYM, -1, "category.fisekmod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                setEnabled(!FisekConfig.isEnabled());
            }
        });

        // Ac: /old_off_x veya /modernui   |   Kapat: /old_off_y veya /ec
        for (String name : new String[]{"old_off_x", "modernui"}) {
            ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal(name).executes(ctx -> {
                setEnabled(true);
                return 1;
            }));
        }
        for (String name : new String[]{"old_off_y", "ec"}) {
            ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal(name).executes(ctx -> {
                setEnabled(false);
                return 1;
            }));
        }
        // /motionblur  veya  /motionblur <seviye>
        ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal("motionblur")
                .then(ClientCommandManager.argument("seviye",
                                com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 100))
                        .executes(ctx -> {
                            setDelay(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "seviye"));
                            return 1;
                        }))
                .executes(ctx -> {
                    showDelayInfo();
                    return 1;
                }));
    }

    public static void setEnabled(boolean state) {
        FisekConfig.setEnabled(state);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (state) {
            mc.player.displayClientMessage(new TextComponent(
                    "\u00a76[Fi\u015fek Makrosu] \u00a7aMakro \u00a72[A\u00c7ILDI]\u00a7a! \u00a77(/old_off_y ile kapatabilirsiniz | /motionblur 1, 2, 3)"), false);
            mc.gui.setOverlayMessage(new TextComponent(
                    "\u00a7a\u2714 Fi\u015fek Makrosu: A\u00c7IK \u00a77[" + FisekConfig.getDelayLevel() + "]"), false);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1.6F));
        } else {
            mc.player.displayClientMessage(new TextComponent(
                    "\u00a76[Fi\u015fek Makrosu] \u00a7cMakro \u00a74[KAPATILDI]\u00a7c! \u00a77(/old_off_x ile a\u00e7abilirsiniz)"), false);
            mc.gui.setOverlayMessage(new TextComponent("\u00a7c\u2716 Fi\u015fek Makrosu: KAPALI"), false);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 0.7F));
        }
    }

    public static void setDelay(int level) {
        FisekConfig.setDelay(level);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.displayClientMessage(new TextComponent(
                "\u00a76[Fi\u015fek Makrosu] \u00a7eGecikme Seviyesi Ayarland\u0131: " + FisekConfig.getDelayDescription()), false);
        mc.gui.setOverlayMessage(new TextComponent("\u00a7e\u26a1 Gecikme: " + FisekConfig.getDelayDescription()), false);
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.2F));
    }

    public static void showDelayInfo() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.displayClientMessage(new TextComponent(
                "\u00a76[Fi\u015fek Makrosu] \u00a7eMevcut Gecikme: " + FisekConfig.getDelayDescription()), false);
        mc.player.displayClientMessage(new TextComponent(
                "\u00a77Kullan\u0131m: \u00a7f/motionblur 1 \u00a77(En \u0130yi / Ultra H\u0131zl\u0131) | \u00a7f/motionblur 2 \u00a77(Orta) | \u00a7f/motionblur 3 \u00a77(En D\u00fc\u015f\u00fck)"), false);
    }
}
