package com.magicpowder.item;

import com.magicpowder.InputLatch;
import com.magicpowder.PowderParticles;
import com.magicpowder.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

/** Hold the use button on the top of a block to pour a small pile. */
public class MagicPowderItem extends Item {
    public static final int POUR_TICKS = 20;

    public MagicPowderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) {
            InputLatch.latch();
        }
        player.startUsingItem(context.getHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return POUR_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)
                || remainingUseDuration % 4 != 0) {
            return;
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP) {
            PowderParticles.spawn(serverLevel, hit.getBlockPos().above(), 4);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Player player) {
            pour(serverLevel, player, stack);
        }
        return stack;
    }

    /** Server only. The target is traced again here, so walls and reach are respected. */
    private void pour(ServerLevel level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) {
            return;
        }
        InteractionHand hand = player.getUsedItemHand();
        BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
        BlockPos pos = context.getClickedPos();
        BlockState pile = ModBlocks.MAGIC_POWDER_PILE.get().defaultBlockState();

        if (!level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, Direction.UP, stack)
                || !level.getBlockState(pos).canBeReplaced(context)
                || !level.getFluidState(pos).isEmpty()
                || !pile.canSurvive(level, pos)) {
            return;
        }

        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, pile, 3)) {
            return;
        }
        // Lets claim and protection mods veto the placement.
        if (ForgeEventFactory.onBlockPlace(player, snapshot, Direction.UP)) {
            snapshot.restore(true, false);
            return;
        }

        level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7F, 1.4F);
        PowderParticles.spawn(level, pos, 20);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }
}
