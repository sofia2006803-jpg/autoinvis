package com.example.autoinvis;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * Automatically drinks an invisibility potion when the current
 * invisibility effect has less than THRESHOLD_TICKS left.
 */
public class AutoInvisClient implements ClientModInitializer {

    /** Drink this many ticks before the effect ends (20 ticks = 1 second). Drinking takes 32 ticks. */
    private static final int THRESHOLD_TICKS = 6 * 20;
    /** Pause after an attempt, in ticks. */
    private static final int COOLDOWN_TICKS = 40;
    /** Safety timeout for a single drink, in ticks. */
    private static final int DRINK_TIMEOUT = 60;

    private enum State { IDLE, DRINKING }

    private State state = State.IDLE;
    private int cooldown = 0;
    private int drinkTicks = 0;
    private int previousSlot = -1;
    private boolean announced = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null) {
            reset(client);
            return;
        }

        if (state == State.DRINKING) {
            handleDrinking(client, player);
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (client.screen != null || player.isUsingItem()) {
            return;
        }

        MobEffectInstance effect = player.getEffect(MobEffects.INVISIBILITY);
        if (effect == null) {
            announced = false;
            return;
        }
        if (!announced) {
            announced = true;
            say(player, "Вижу невидимость, осталось " + (effect.getDuration() / 20) + " сек.");
        }
        if (effect.isInfiniteDuration() || effect.getDuration() > THRESHOLD_TICKS) {
            return;
        }

        // Look for the potion: offhand first, then hotbar
        InteractionHand hand = null;
        int slot = -1;

        if (isInvisibilityPotion(player.getOffhandItem())) {
            hand = InteractionHand.OFF_HAND;
        } else {
            for (int i = 0; i < 9; i++) {
                if (isInvisibilityPotion(player.getInventory().getItem(i))) {
                    slot = i;
                    hand = InteractionHand.MAIN_HAND;
                    break;
                }
            }
        }

        if (hand == null) {
            say(player, "Зелье невидимости не найдено в хотбаре или во второй руке.");
            cooldown = COOLDOWN_TICKS; // no potion, don't rescan every tick
            return;
        }
        say(player, "Пью зелье невидимости.");

        if (hand == InteractionHand.MAIN_HAND) {
            previousSlot = player.getInventory().getSelectedSlot();
            player.getInventory().setSelectedSlot(slot);
        } else {
            previousSlot = -1;
        }

        // Hold the use key, otherwise the client cancels drinking
        client.options.keyUse.setDown(true);
        client.gameMode.useItem(player, hand);

        state = State.DRINKING;
        drinkTicks = 0;
    }

    private void handleDrinking(Minecraft client, LocalPlayer player) {
        drinkTicks++;
        client.options.keyUse.setDown(true);

        boolean finished = drinkTicks > 2 && !player.isUsingItem();
        if (finished || drinkTicks > DRINK_TIMEOUT) {
            reset(client);
            if (previousSlot >= 0) {
                player.getInventory().setSelectedSlot(previousSlot);
            }
            previousSlot = -1;
            cooldown = COOLDOWN_TICKS;
        }
    }

    private static void say(LocalPlayer player, String text) {
        player.displayClientMessage(Component.literal("[AutoInvis] " + text), false);
    }

    private void reset(Minecraft client) {
        if (state == State.DRINKING && client.options != null) {
            client.options.keyUse.setDown(false);
        }
        state = State.IDLE;
        drinkTicks = 0;
    }

    private static boolean isInvisibilityPotion(ItemStack stack) {
        if (!stack.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        for (MobEffectInstance e : contents.getAllEffects()) {
            if (e.getEffect().equals(MobEffects.INVISIBILITY)) {
                return true;
            }
        }
        return false;
    }
}
