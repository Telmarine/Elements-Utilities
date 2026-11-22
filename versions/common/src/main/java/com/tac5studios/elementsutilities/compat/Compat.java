package com.tac5studios.elementsutilities.compat;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Everything that changed between Minecraft 1.21.3 and 1.21.10. One implementation per code base is
 * picked when the mod starts ({@link V}); the rest of the mod only calls these.
 */
public interface Compat {

    // NBT reads (1.21.5 made the plain getters return Optional)
    int getInt(CompoundTag tag, String key);
    long getLong(CompoundTag tag, String key);
    boolean getBoolean(CompoundTag tag, String key);
    String getString(CompoundTag tag, String key);
    CompoundTag getCompound(CompoundTag tag, String key);

    // Chat (1.21.5 turned click and hover events into records)
    ClickEvent runCommand(String command);
    ClickEvent suggestCommand(String command);
    HoverEvent showText(Component text);

    // Events (NeoForge moved TriState in 1.21.5)
    boolean useBlockDenied(PlayerInteractEvent.RightClickBlock e);

    // Entities
    void setXpValue(ExperienceOrb orb, int value);
    boolean hasOwner(Entity entity);
    /** Same variant, and for sheep the same colour and fleece. */
    boolean sameLook(Mob a, Mob b);
    /** A sheep that can be sheared right now. */
    boolean shearableSheep(Mob mob);
    /** The wool a sheep drops, or null when it isn't a sheep. */
    Item sheepWool(Mob mob);
    void setLastHurtByPlayer(Mob mob, Player player);
    void snapTo(Entity entity, double x, double y, double z, float yRot, float xRot);

    // Saving and loading (1.21.6 moved to ValueInput/ValueOutput)
    CompoundTag saveEntity(Entity entity);
    void loadEntity(Entity entity, CompoundTag tag);
    /** Removes held and worn items that always drop (drop chance above 1) from a saved mob. */
    void dropGuaranteedEquipment(CompoundTag tag);

    // Blocks and items (1.21.2 changed InteractionResult, door facing and registry lookups)
    InteractionResult success();
    Direction doorFacing(BlockState door);
    boolean hasSilkTouch(Level level, ItemStack tool);

    // Spawning (1.21.2 replaced MobSpawnType with EntitySpawnReason)
    /** A new entity of this type, made the way the game loads a saved one. */
    Entity createEntity(EntityType<?> type, ServerLevel level);
    /** How the mob was spawned (e.g. "SPAWNER", "BREEDING"), or null when it has no spawn type. */
    String spawnType(Mob mob);
    boolean fromSpawner(FinalizeSpawnEvent e);
    /** Drops an item at the entity, yOffset blocks up. */
    void dropItem(Entity entity, ServerLevel level, ItemStack stack, float yOffset);

    // Spawners (1.21.9 changed block entity data on items)
    String spawnerMobId(SpawnerBlockEntity be);
    String itemSpawnerMobId(ItemStack stack);
    void setItemSpawnerData(ItemStack stack, CompoundTag blockEntity);

    // ---------- op levels and game rules (1.21.11 replaced op levels with permission sets and moved GameRules) ----------
    boolean hasOpLevel(ServerPlayer player, int level);
    boolean hasOpLevel(CommandSourceStack source, int level);
    boolean keepInventory(ServerLevel level);
}
