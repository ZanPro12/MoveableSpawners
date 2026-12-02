package com.zanpro.moveablespawners;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class MoveableSpawners implements ModInitializer {
    public static final String MOD_ID = "moveablespawners";
    private static final Logger LOGGER = LoggerFactory.getLogger("Moveable Spawners");

    @Override
    public void onInitialize() {
        ModItems.initialize();

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level.isClientSide() || player.isCreative()) {
                return;
            }

            if (!isMobSpawner(state)) {
                return;
            }

            ItemStack tool = player.getMainHandItem();
            if (!canPickupSpawner(tool)) {
                return;
            }

            ItemStack drop = createSpawnerDrop(blockEntity, level);
            Block.popResource(level, pos, drop);
        });

        PlayerPickItemEvents.BLOCK.register((player, pos, state, requestIncludeData) -> {
            if (!isMobSpawner(state)) {
                return null;
            }

            BlockEntity blockEntity = player.level().getBlockEntity(pos);
            return createTypedSpawnerStack(blockEntity, player.level()).orElse(null);
        });
    }

    public static boolean isMobSpawner(BlockState state) {
        return state.is(Blocks.SPAWNER);
    }

    public static boolean canPickupSpawner(ItemStack stack) {
        return isAllowedPickaxe(stack) && hasSilkTouch(stack);
    }

    public static boolean isAllowedPickaxe(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.DIAMOND_PICKAXE || item == Items.NETHERITE_PICKAXE;
    }

    public static boolean hasSilkTouch(ItemStack stack) {
        for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
            if (enchantment.is(Enchantments.SILK_TOUCH)) {
                return true;
            }
        }

        return false;
    }

    public static ItemStack createSpawnerDrop(BlockEntity blockEntity, LevelReader level) {
        return createTypedSpawnerStack(blockEntity, level).orElseGet(() -> new ItemStack(Blocks.SPAWNER));
    }

    public static Optional<ItemStack> createTypedSpawnerStack(BlockEntity blockEntity, LevelReader level) {
        if (blockEntity == null) {
            return Optional.empty();
        }

        try {
            Optional<EntityType<?>> entityType = readSpawnerEntityType(blockEntity, level);
            if (entityType.isPresent()) {
                return ModItems.createSpawnerStack(entityType.get());
            }
        } catch (Exception exception) {
            LOGGER.warn("Could not read spawner mob type. Using a plain spawner instead.", exception);
        }

        return Optional.empty();
    }

    private static Optional<EntityType<?>> readSpawnerEntityType(BlockEntity blockEntity, LevelReader level) {
        CompoundTag data = blockEntity.saveCustomOnly(level.registryAccess());
        Optional<String> entityId = readSpawnerEntityId(data);
        return entityId.flatMap(MoveableSpawners::findEntityType).filter(ModItems::hasSpawnerItemFor);
    }

    private static Optional<EntityType<?>> findEntityType(String entityId) {
        Identifier identifier = Identifier.tryParse(entityId);
        if (identifier == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(BuiltInRegistries.ENTITY_TYPE.getValue(identifier));
    }

    private static Optional<String> readSpawnerEntityId(CompoundTag data) {
        Optional<CompoundTag> spawnData = data.getCompound("SpawnData");
        if (spawnData.isPresent()) {
            Optional<CompoundTag> entity = spawnData.get().getCompound("entity");
            if (entity.isPresent()) {
                Optional<String> id = entity.get().getString("id");
                if (id.isPresent() && !id.get().isBlank()) {
                    return id;
                }
            }
        }

        Optional<String> legacyId = data.getString("EntityId");
        if (legacyId.isPresent() && !legacyId.get().isBlank()) {
            return legacyId;
        }

        return Optional.empty();
    }
}
