package com.parrotsnap.item;

import com.parrotsnap.capability.ParrotDexProvider;
import com.parrotsnap.network.ModNetworking;
import com.parrotsnap.network.PhotoFeedbackPacket;
import com.parrotsnap.network.SyncEncyclopediaPacket;
import com.parrotsnap.photo.PhotoEvaluator;
import com.parrotsnap.species.ParrotSpecies;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class CameraItem extends Item {
    private final double maxRange;
    private final float zoomFactor;
    private final boolean telephoto;

    public CameraItem(Properties properties, double maxRange, float zoomFactor, boolean telephoto) {
        super(properties);
        this.maxRange = maxRange;
        this.zoomFactor = zoomFactor;
        this.telephoto = telephoto;
    }

    public double getMaxRange() {
        return maxRange;
    }

    public float getZoomFactor() {
        return zoomFactor;
    }

    public boolean isTelephoto() {
        return telephoto;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPYGLASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 0.5F, 1.3F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }

        // Shutter sound
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.DISPENSER_DISPENSE, SoundSource.PLAYERS, 0.7F, 1.85F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, 1.6F);

        player.getCooldowns().addCooldown(this, 15);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            // Spawn subtle lens flash particle in front of player
            if (level instanceof ServerLevel serverLevel) {
                Vec3 flashPos = player.getEyePosition().add(player.getLookAngle().scale(0.8));
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        flashPos.x, flashPos.y, flashPos.z, 4, 0.08, 0.08, 0.08, 0.02);
            }

            // Trigger client flash overlay
            ModNetworking.sendToPlayer(serverPlayer, new PhotoFeedbackPacket());

            PhotoEvaluator.PhotoResult result = PhotoEvaluator.findParrotInFrame(player, this.maxRange);
            if (result == null) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.parrotsnap.no_parrot").withStyle(ChatFormatting.GRAY),
                        true);
                return;
            }

            // Spawn sparkle around photographed parrot
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        result.parrot().getX(), result.parrot().getY() + 0.5, result.parrot().getZ(),
                        8, 0.35, 0.35, 0.35, 0.05);
            }

            long worldDay = level.getDayTime() / 24000L;
            serverPlayer.getCapability(ParrotDexProvider.PARROT_DEX).ifPresent(dex -> {
                boolean isNew = dex.recordPhoto(result.species().getId(), result.stars(), worldDay);
                ModNetworking.sendToPlayer(serverPlayer, new SyncEncyclopediaPacket(dex.saveNBT()));

                String starStr = "★".repeat(result.stars()) + "☆".repeat(3 - result.stars());
                Component speciesName = result.species().getDisplayName();

                if (isNew) {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.35F);
                    serverPlayer.sendSystemMessage(
                            Component.translatable("message.parrotsnap.new_species",
                                    speciesName, starStr, dex.getDiscoveredCount(), ParrotSpecies.values().length)
                                    .withStyle(ChatFormatting.GOLD));
                } else {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.4F);
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.parrotsnap.photo_taken", speciesName, starStr)
                                    .withStyle(ChatFormatting.GREEN),
                            true);
                }
            });
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.parrotsnap.camera.controls").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.parrotsnap.camera.range", (int) maxRange)
                .withStyle(telephoto ? ChatFormatting.GOLD : ChatFormatting.AQUA));
    }
}
