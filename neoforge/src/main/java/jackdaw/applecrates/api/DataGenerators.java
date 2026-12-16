package jackdaw.applecrates.api;

import jackdaw.applecrates.Constants;
import jackdaw.applecrates.datagen.*;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = Constants.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        generatedCrates(Constants.MODID, event);
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataRegistryEntriesEvent event) {
        generatedCrates(Constants.MODID, event);
    }

    public static void generatedCrates(String modid, GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        generator.addProvider(true, new CrateModels(modid, generator));
        generator.addProvider(true, new CrateLanguage(modid, generator, "en_uk"));
        generator.addProvider(true, new CrateLanguage(modid, generator, "en_us"));
        generator.addProvider(true, new CrateLanguage(modid, generator, "fr_fr"));
        generator.addProvider(true, new CrateLanguage(modid, generator, "de_de"));
        generator.addProvider(true, new CrateLanguage(modid, generator, "en_ca"));
        generator.addProvider(true, new CrateLanguage(modid, generator, "fr_ca"));
        generator.addProvider(true, new CrateTag(generator.getPackOutput(), event.getReloadableLookupProvider(), modid));

    }

    public static void generatedCrates(String modId, GatherDataRegistryEntriesEvent event) {
        event.gatherFor(modId)
                .recipe((a, b) -> new CrateRecipes(modId, a, b))
                .lootTable(new LootTableProvider.SubProviderEntry(c -> new CrateLootTable(modId, c), LootContextParamSets.BLOCK));
    }
}
