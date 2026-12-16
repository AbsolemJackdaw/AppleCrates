package jackdaw.applecrates.datagen;

import jackdaw.applecrates.api.CrateWoodType;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Collections;
import java.util.stream.Collectors;

public class CrateLootTable extends BlockLootSubProvider {
    private final String modId;

    public CrateLootTable(String modId, Context context) {
        super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), context);
        this.modId = modId;
    }

    @Override
    protected void generate() {
        CrateWoodType.values().filter(crateWoodType -> crateWoodType.isFrom(modId)).map(CrateWoodType::getBlock).forEach(this::dropSelf);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return CrateWoodType.values().filter(crateWoodType -> crateWoodType.isFrom(modId)).map(CrateWoodType::getBlock).collect(Collectors.toList());
    }
}
