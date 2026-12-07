package com.futuregadgets.pocket;

import com.futuregadgets.Config;
import com.futuregadgets.gadget.GadgetType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PocketData {
    private static final String ROOT = "FutureGadgetsPocket";
    public static final int DEFAULT_ENERGY = 5000;

    private int energy;
    private final Set<String> unlocked = new LinkedHashSet<>();
    private final Set<String> favorites = new LinkedHashSet<>();
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Set<String> active = new LinkedHashSet<>();
    @Nullable
    private String selected;
    @Nullable
    private UUID owner;

    private PocketData() {
    }

    public static PocketData get(ItemStack stack) {
        PocketData data = new PocketData();
        CompoundTag root = stack.getTagElement(ROOT);
        if (root == null) {
            data.energy = DEFAULT_ENERGY;
            return data;
        }

        data.energy = root.getInt("Energy");
        readStrings(root.getList("Unlocked", Tag.TAG_STRING), data.unlocked);
        readStrings(root.getList("Favorites", Tag.TAG_STRING), data.favorites);

        CompoundTag cooldownTag = root.getCompound("Cooldowns");
        for (String key : cooldownTag.getAllKeys()) {
            data.cooldowns.put(key, cooldownTag.getLong(key));
        }

        readStrings(root.getList("Active", Tag.TAG_STRING), data.active);
        // 0.2.5 and earlier stored a single active head gadget under ActiveHead.
        if (root.contains("ActiveHead")) {
            data.active.add(root.getString("ActiveHead"));
        }
        if (root.contains("Selected")) {
            data.selected = root.getString("Selected");
        }
        if (root.contains("Owner")) {
            data.owner = root.getUUID("Owner");
        }
        return data;
    }

    private static void readStrings(ListTag list, Set<String> target) {
        for (int i = 0; i < list.size(); i++) {
            target.add(list.getString(i));
        }
    }

    private static ListTag writeStrings(Collection<String> values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    public void save(ItemStack stack) {
        CompoundTag root = new CompoundTag();
        root.putInt("Energy", this.energy);
        root.put("Unlocked", writeStrings(this.unlocked));
        root.put("Favorites", writeStrings(this.favorites));

        CompoundTag cooldownTag = new CompoundTag();
        for (Map.Entry<String, Long> entry : this.cooldowns.entrySet()) {
            cooldownTag.putLong(entry.getKey(), entry.getValue());
        }
        root.put("Cooldowns", cooldownTag);

        root.put("Active", writeStrings(this.active));
        if (this.selected != null) {
            root.putString("Selected", this.selected);
        }
        if (this.owner != null) {
            root.putUUID("Owner", this.owner);
        }

        stack.getOrCreateTag().put(ROOT, root);
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public void addEnergy(int amount) {
        int capacity = Math.max(1, Config.pocketCapacity);
        this.energy = Math.max(0, Math.min(capacity, this.energy + amount));
    }

    public boolean spendEnergy(int amount) {
        if (amount <= 0) {
            return true;
        }
        if (this.energy < amount) {
            return false;
        }
        this.energy -= amount;
        return true;
    }

    public boolean isUnlocked(GadgetType type) {
        return this.unlocked.contains(type.id());
    }

    public void unlock(GadgetType type) {
        this.unlocked.add(type.id());
    }

    public Set<String> getUnlocked() {
        return this.unlocked;
    }

    public boolean isFavorite(GadgetType type) {
        return this.favorites.contains(type.id());
    }

    public void toggleFavorite(GadgetType type) {
        if (this.favorites.contains(type.id())) {
            this.favorites.remove(type.id());
        } else {
            this.favorites.add(type.id());
        }
    }

    public Set<String> getFavorites() {
        return this.favorites;
    }

    public long getCooldownRemaining(GadgetType type, long gameTime) {
        return Math.max(0L, this.cooldowns.getOrDefault(type.id(), 0L) - gameTime);
    }

    public void setCooldown(GadgetType type, long readyAt) {
        this.cooldowns.put(type.id(), readyAt);
    }

    public Map<String, Long> getCooldowns() {
        return this.cooldowns;
    }

    public boolean isActive(GadgetType type) {
        return this.active.contains(type.id());
    }

    /**
     * 竹蜻蜓和石头帽共用“头部”槽位；其它激活状态（如隐身斗篷）可以同时存在。
     * 互斥由 exclusiveGroup 元数据驱动。
     */
    public void setActive(GadgetType type) {
        String group = type.exclusiveGroup();
        if (group != null) {
            this.active.removeIf(id -> {
                GadgetType other = GadgetType.byId(id);
                return other != null && group.equals(other.exclusiveGroup());
            });
        }
        this.active.add(type.id());
    }

    public void clearActive(GadgetType type) {
        this.active.remove(type.id());
    }

    public void clearAllActive() {
        this.active.clear();
    }

    public Set<String> getActive() {
        return this.active;
    }

    public boolean isSelected(GadgetType type) {
        return type.id().equals(this.selected);
    }

    public void setSelected(GadgetType type) {
        this.selected = type.id();
    }

    public String getSelectedId() {
        return this.selected == null ? "" : this.selected;
    }

    @Nullable
    public UUID getOwner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }
}
