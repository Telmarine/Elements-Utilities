package com.tac5studios.elementsutilities.compat.v11;

import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.CommandSourceStack;
import com.tac5studios.elementsutilities.compat.Compat;
import net.minecraft.core.component.DataComponentType;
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
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Minecraft 1.21.11. */
@SuppressWarnings("unused") // created by V through reflection
public final class Compat11 implements Compat {

    /** Entity data components that hold a mob's variant ("wolf/variant", "tropical_fish/pattern", ...). */
    private List<DataComponentType<?>> variants;

    @Override public int getInt(CompoundTag tag, String key) { return tag.getIntOr(key, 0); }
    @Override public long getLong(CompoundTag tag, String key) { return tag.getLongOr(key, 0L); }
    @Override public boolean getBoolean(CompoundTag tag, String key) { return tag.getBooleanOr(key, false); }
    @Override public String getString(CompoundTag tag, String key) { return tag.getStringOr(key, ""); }
    @Override public CompoundTag getCompound(CompoundTag tag, String key) { return tag.getCompoundOrEmpty(key); }

    @Override public ClickEvent runCommand(String command) { return new ClickEvent.RunCommand(command); }
    @Override public ClickEvent suggestCommand(String command) { return new ClickEvent.SuggestCommand(command); }
    @Override public HoverEvent showText(Component text) { return new HoverEvent.ShowText(text); }

    @Override public boolean useBlockDenied(PlayerInteractEvent.RightClickBlock e) { return e.getUseBlock() == TriState.FALSE; }

    @Override public void setXpValue(ExperienceOrb orb, int value) { orb.setValue(value); }

    @Override public boolean hasOwner(Entity entity) {
        return entity instanceof OwnableEntity owned && owned.getOwnerReference() != null;
    }

    @Override public boolean sameLook(Mob a, Mob b) {
        if (a instanceof Sheep sa && b instanceof Sheep sb && (sa.getColor() != sb.getColor() || sa.isSheared() != sb.isSheared())) {
            return false;
        }
        for (DataComponentType<?> type : variants()) {
            if (!Objects.equals(a.get(type), b.get(type))) return false;
        }
        return true;
    }

    private List<DataComponentType<?>> variants() {
        if (variants == null) {
            List<DataComponentType<?>> found = new ArrayList<>();
            for (DataComponentType<?> type : BuiltInRegistries.DATA_COMPONENT_TYPE) {
                Identifier id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
                if (id == null) continue;
                String path = id.getPath();
                if (path.endsWith("/variant") || path.equals("tropical_fish/pattern")) found.add(type);
            }
            variants = found;
        }
        return variants;
    }

    @Override public boolean shearableSheep(Mob mob) { return mob instanceof Sheep sheep && sheep.readyForShearing(); }

    @Override public Item sheepWool(Mob mob) {
        if (!(mob instanceof Sheep sheep)) return null;
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(sheep.getColor().getName() + "_wool"));
    }

    @Override public void setLastHurtByPlayer(Mob mob, Player player) { mob.setLastHurtByPlayer(player, 100); }

    @Override public void snapTo(Entity entity, double x, double y, double z, float yRot, float xRot) {
        entity.snapTo(x, y, z, yRot, xRot);
    }

    @Override public CompoundTag saveEntity(Entity entity) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(out);
        return out.buildResult();
    }

    @Override public void loadEntity(Entity entity, CompoundTag tag) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), tag));
    }

    @Override public void dropGuaranteedEquipment(CompoundTag tag) {
        CompoundTag chances = tag.getCompoundOrEmpty("drop_chances");
        CompoundTag equipment = tag.getCompoundOrEmpty("equipment");
        for (String slot : chances.keySet()) {
            if (chances.getFloatOr(slot, 0.0F) > 1.0F) equipment.remove(slot);
        }
    }

    private String mobIn(CompoundTag tag) {
        return tag.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "");
    }

    @Override public String spawnerMobId(SpawnerBlockEntity be) {
        if (be.getLevel() == null) return "";
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, be.getLevel().registryAccess());
        be.getSpawner().save(out);
        return mobIn(out.buildResult());
    }

    @Override public String itemSpawnerMobId(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? "" : mobIn(data.copyTagWithoutId());
    }

    @Override public void setItemSpawnerData(ItemStack stack, CompoundTag blockEntity) {
        CompoundTag tag = blockEntity.copy();
        tag.remove("id");
        stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(BlockEntityType.MOB_SPAWNER, tag));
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
        return opLevel(player.permissions(), level);
    }

    @Override
    public boolean hasOpLevel(CommandSourceStack source, int level) {
        return opLevel(source.permissions(), level);
    }

    @Override
    public boolean keepInventory(ServerLevel level) {
        return level.getGameRules().get(GameRules.KEEP_INVENTORY);
    }

    /** 1.21.11 checks op levels through permission sets instead of a number. */
    private static boolean opLevel(PermissionSet permissions, int level) {
        return permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(level)));
    }
}
