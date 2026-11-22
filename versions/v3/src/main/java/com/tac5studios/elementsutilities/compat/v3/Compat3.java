package com.tac5studios.elementsutilities.compat.v3;

import net.minecraft.world.level.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.CommandSourceStack;
import com.tac5studios.elementsutilities.compat.Compat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Objects;

/** Minecraft 1.21.3 - 1.21.4. */
@SuppressWarnings("unused") // created by V through reflection
public final class Compat3 implements Compat {

    @Override public int getInt(CompoundTag tag, String key) { return tag.getInt(key); }
    @Override public long getLong(CompoundTag tag, String key) { return tag.getLong(key); }
    @Override public boolean getBoolean(CompoundTag tag, String key) { return tag.getBoolean(key); }
    @Override public String getString(CompoundTag tag, String key) { return tag.getString(key); }
    @Override public CompoundTag getCompound(CompoundTag tag, String key) { return tag.getCompound(key); }

    @Override public ClickEvent runCommand(String command) { return new ClickEvent(ClickEvent.Action.RUN_COMMAND, command); }
    @Override public ClickEvent suggestCommand(String command) { return new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command); }
    @Override public HoverEvent showText(Component text) { return new HoverEvent(HoverEvent.Action.SHOW_TEXT, text); }

    @Override public boolean useBlockDenied(PlayerInteractEvent.RightClickBlock e) { return e.getUseBlock() == TriState.FALSE; }

    @Override public void setXpValue(ExperienceOrb orb, int value) { orb.value = value; }

    @Override public boolean hasOwner(Entity entity) {
        return entity instanceof OwnableEntity owned && owned.getOwnerUUID() != null;
    }

    @Override public boolean sameLook(Mob a, Mob b) {
        if (a instanceof Sheep sa && b instanceof Sheep sb && (sa.getColor() != sb.getColor() || sa.isSheared() != sb.isSheared())) {
            return false;
        }
        if (a instanceof VariantHolder<?> va && b instanceof VariantHolder<?> vb) return Objects.equals(va.getVariant(), vb.getVariant());
        return true;
    }

    @Override public boolean shearableSheep(Mob mob) { return mob instanceof Sheep sheep && sheep.readyForShearing(); }

    @Override public Item sheepWool(Mob mob) {
        if (!(mob instanceof Sheep sheep)) return null;
        return BuiltInRegistries.ITEM.getValue(ResourceLocation.withDefaultNamespace(sheep.getColor().getName() + "_wool"));
    }

    @Override public void setLastHurtByPlayer(Mob mob, Player player) { mob.setLastHurtByPlayer(player); }

    @Override public void snapTo(Entity entity, double x, double y, double z, float yRot, float xRot) {
        entity.moveTo(x, y, z, yRot, xRot);
    }

    @Override public CompoundTag saveEntity(Entity entity) { return entity.saveWithoutId(new CompoundTag()); }
    @Override public void loadEntity(Entity entity, CompoundTag tag) { entity.load(tag); }

    @Override public void dropGuaranteedEquipment(CompoundTag tag) {
        clearGuaranteed(tag, "HandItems", "HandDropChances");
        clearGuaranteed(tag, "ArmorItems", "ArmorDropChances");
        if (tag.contains("body_armor_drop_chance") && tag.getFloat("body_armor_drop_chance") > 1.0F) {
            tag.remove("body_armor_item");
        }
    }

    private static void clearGuaranteed(CompoundTag tag, String items, String chances) {
        ListTag list = tag.getList(items, Tag.TAG_COMPOUND);
        ListTag odds = tag.getList(chances, Tag.TAG_FLOAT);
        for (int i = 0; i < list.size() && i < odds.size(); i++) {
            if (odds.getFloat(i) > 1.0F) list.set(i, new CompoundTag());
        }
    }

    @Override public String spawnerMobId(SpawnerBlockEntity be) {
        CompoundTag tag = be.getSpawner().save(new CompoundTag());
        return tag.getCompound("SpawnData").getCompound("entity").getString("id");
    }

    @Override public String itemSpawnerMobId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) return "";
        return data.copyTag().getCompound("SpawnData").getCompound("entity").getString("id");
    }

    @Override public void setItemSpawnerData(ItemStack stack, CompoundTag blockEntity) {
        stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(blockEntity));
    }

    @Override public Entity createEntity(EntityType<?> type, ServerLevel level) { return type.create(level, EntitySpawnReason.LOAD); }

    @Override public String spawnType(Mob mob) {
        EntitySpawnReason reason = mob.getSpawnType();
        return reason == null ? null : reason.name();
    }

    @Override public boolean fromSpawner(FinalizeSpawnEvent e) { return e.getSpawnType() == EntitySpawnReason.SPAWNER; }

    @Override public void dropItem(Entity entity, ServerLevel level, ItemStack stack, float yOffset) {
        entity.spawnAtLocation(level, stack, yOffset);
    }

    @Override public InteractionResult success() { return InteractionResult.SUCCESS; }
    @Override public Direction doorFacing(BlockState door) { return door.getValue(DoorBlock.FACING); }

    @Override public boolean hasSilkTouch(Level level, ItemStack tool) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH)
                .map(h -> tool.getEnchantmentLevel(h) > 0)
                .orElse(false);
    }

    @Override
    public boolean hasOpLevel(ServerPlayer player, int level) {
        return player.hasPermissions(level);
    }

    @Override
    public boolean hasOpLevel(CommandSourceStack source, int level) {
        return source.hasPermission(level);
    }

    @Override
    public boolean keepInventory(ServerLevel level) {
        return level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
    }
}
