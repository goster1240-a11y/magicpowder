package com.magicpowder.block;

import com.magicpowder.InputLatch;
import com.magicpowder.PowderParticles;
import com.magicpowder.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A small pile of powder. It is an ordinary block, so the world saves and syncs it. */
public class MagicPowderPileBlock extends Block {
    public static final int EFFECT_TICKS = 60 * 20;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 3, 13);

    public MagicPowderPileBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    /** Returning air here makes the game break the pile and drop its loot. */
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            InputLatch.latch();
            return InteractionResult.SUCCESS;
        }
        if (!level.mayInteract(player, pos) || !canTouch(level, pos, player, hit)) {
            return InteractionResult.FAIL;
        }
        // Only the player who actually removes the pile gets the effects.
        if (!level.getBlockState(pos).is(this) || !level.removeBlock(pos, false)) {
            return InteractionResult.FAIL;
        }

        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, EFFECT_TICKS));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, EFFECT_TICKS));
        level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.8F, 1.6F);
        PowderParticles.spawn((ServerLevel) level, pos, 30);
        return InteractionResult.CONSUME;
    }

    /** Server check: the clicked point is within reach and nothing blocks the view. */
    private static boolean canTouch(Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Vec3 eye = player.getEyePosition();
        Vec3 target = hit.getLocation();
        double maxDistance = player.getBlockReach() + 0.5;
        if (eye.distanceToSqr(target) > maxDistance * maxDistance) {
            return false;
        }
        Vec3 end = target.add(target.subtract(eye).normalize().scale(0.05));
        BlockHitResult view = level.clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        return view.getType() == HitResult.Type.MISS || view.getBlockPos().equals(pos);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.MAGIC_POWDER.get());
    }
}
