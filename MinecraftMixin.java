package com.fisekmod.mixin;

import com.fisekmod.FisekConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public MultiPlayerGameMode gameMode;
    @Shadow public LocalPlayer player;
    @Shadow public ClientLevel level;
    @Shadow @Final public GameRenderer gameRenderer;
    @Shadow @Final public Options options;
    @Shadow private int rightClickDelay;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void fisek$onHandleKeybinds(CallbackInfo ci) {
        if (!FisekConfig.isEnabled() || this.player == null) return;
        if (this.options.keyUse.isDown() && FisekConfig.getTickDelay() == 0 && fisek$hasFireworkAvailable()) {
            this.rightClickDelay = 0;
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void fisek$onStartUseItem(CallbackInfo ci) {
        if (!FisekConfig.isEnabled()) return;
        if (this.player == null || this.level == null || this.gameMode == null) return;
        if (this.gameMode.isDestroying() || this.player.isHandsBusy()) return;

        InteractionHand hand = null;
        ItemStack mainStack = this.player.getMainHandItem();
        ItemStack offStack = this.player.getOffhandItem();

        if (mainStack.is(Items.FIREWORK_ROCKET)) {
            hand = InteractionHand.MAIN_HAND;
        } else if (offStack.is(Items.FIREWORK_ROCKET) && mainStack.isEmpty()) {
            hand = InteractionHand.OFF_HAND;
        }

        if (hand != null) {
            InteractionResult result = this.gameMode.useItem(this.player, this.level, hand);
            if (result.consumesAction()) {
                if (result.shouldSwing()) {
                    this.player.swing(hand);
                }
                this.gameRenderer.itemInHandRenderer.itemUsed(hand);
            }
            this.rightClickDelay = FisekConfig.getTickDelay();
            ci.cancel();
        }
    }

    private boolean fisek$hasFireworkAvailable() {
        if (this.player == null) return false;
        if (this.player.getMainHandItem().is(Items.FIREWORK_ROCKET)) return true;
        if (this.player.getOffhandItem().is(Items.FIREWORK_ROCKET)) return true;
        if (this.player.isFallFlying()) {
            for (int i = 0; i < 9; i++) {
                if (this.player.getInventory().getItem(i).is(Items.FIREWORK_ROCKET)) return true;
            }
        }
        return false;
    }
}
