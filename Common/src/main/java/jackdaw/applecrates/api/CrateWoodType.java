package jackdaw.applecrates.api;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import jackdaw.applecrates.api.exception.WoodException;
import jackdaw.applecrates.block.blockentity.CrateBlockEntityBase;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public class CrateWoodType {
    private static final Set<CrateWoodType> VALUES = new ObjectArraySet<>();

    private final String woodName;
    private final String yourModId;
    private final String compatId;

    private final String blockEntityName;
    private final Identifier identifier;
    private final Identifier blockEntityIdentifier;


    protected CrateWoodType(String compatId, String yourModId, String woodName) {
        this.woodName = woodName;
        this.yourModId = yourModId;
        this.compatId = compatId; //compatId.equals("minecraft") ? "" :

        blockEntityName = getBlockRegistryName() + "_be";
        identifier = Identifier.fromNamespaceAndPath(yourModId, getBlockRegistryName());
        blockEntityIdentifier = Identifier.fromNamespaceAndPath(yourModId, getBeRegistryName());
    }

    public String getBlockRegistryName() {
        StringBuilder builder = new StringBuilder();
        builder.append(this.name());
        builder.append("_crate");
        return builder.toString(); //role exclusion for the underscore separator if the namespace is minecraft/empty
    }

    public String getCompatId() {
        return compatId;
    }

    public String getBeRegistryName() {
        return blockEntityName;
    }

    public String name() {
        return this.woodName;
    }

    /**
     * @throws WoodException : when a duplicate is present in the registry
     */
    public static void register(CrateWoodType woodType) {
        try {
            if (!VALUES.add(woodType)) {
                throw WoodException.INSTANCE.alreadyInList(woodType);
            }
        } catch (WoodException e) {
            LogUtils.getLogger().error(e.getMessage());
        }
    }

    public static Stream<CrateWoodType> values() {
        return VALUES.stream();
    }

    /**
     * Use this to create a new {@link CrateWoodType}.
     */
    public static CrateWoodType create(String compatId, String yourModId, String woodName) {
        return new CrateWoodType(compatId, yourModId, woodName);
    }

    public Block getBlock() {
        return BuiltInRegistries.BLOCK.getValue(getFullRegistryResLoc());
    }

    public Item getItem() {
        return BuiltInRegistries.ITEM.getValue(getFullRegistryResLoc());
    }

    public ResourceKey<Block> getBlockResourceKey() {
        return ResourceKey.create(Registries.BLOCK, getFullRegistryResLoc());
    }

    public ResourceKey<Item> getItemResourceKey() {
        return ResourceKey.create(Registries.ITEM, getFullRegistryResLoc()
        );
    }

    /**
     * yourmodid : modid + woodname + _crate
     */
    public Identifier getFullRegistryResLoc() {
        return identifier;
    }

    public static BlockEntityType<CrateBlockEntityBase> getBlockEntityType(CrateWoodType type) {
        var block = BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(type.getFullBeRegistryResLoc());
        if (block.isEmpty()) throw WoodException.INSTANCE.notInRegistry(type, BuiltInRegistries.BLOCK_ENTITY_TYPE);
        return (BlockEntityType<CrateBlockEntityBase>) block.get();
    }

    public Identifier getFullBeRegistryResLoc() {
        return blockEntityIdentifier;
    }

    public boolean isFrom(String modId) {
        return this.getYourModId().equals(modId);
    }

    public String getYourModId() {
        return yourModId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(compatId, woodName, yourModId);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CrateWoodType that && this.name().equals(that.name()) && this.compatId.equals(that.compatId) && this.getYourModId().equals(that.getYourModId());
    }
}
