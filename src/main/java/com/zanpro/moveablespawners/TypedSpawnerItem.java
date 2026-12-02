package com.zanpro.moveablespawners;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TypedSpawnerItem extends Item {
    private final EntityType<?> entityType;

    public TypedSpawnerItem(EntityType<?> entityType, Properties properties) {
        super(properties);
        this.entityType = entityType;
    }

    public EntityType<?> getEntityType() {
        return entityType;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.moveablespawners.typed_spawner", entityType.getDescription()).withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    @Override
    public boolean shouldPrintOpWarning(ItemStack stack, Player player) {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        if (!placeContext.canPlace()) {
            return InteractionResult.FAIL;
        }

        Level level = context.getLevel();
        BlockPos pos = placeContext.getClickedPos();

        if (!level.isClientSide()) {
            BlockState state = Blocks.SPAWNER.defaultBlockState();
            if (!level.setBlock(pos, state, 3)) {
                return InteractionResult.FAIL;
            }

            applyEntityType(level, pos);

            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }

    private void applyEntityType(Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
            spawnerBlockEntity.setEntityId(entityType, level.getRandom());
            spawnerBlockEntity.setChanged();

            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }
}
