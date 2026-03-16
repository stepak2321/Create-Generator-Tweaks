package net.stepak2321.creategeneratortweaks.content;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.item.ExpertGogglesItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AnalogRedstoneCDG.MODID);

    public static final DeferredItem<Item> EXPERT_GOGGLES = ITEMS.register(
            "expert_goggles",
            () -> new ExpertGogglesItem(new Item.Properties().stacksTo(1))
    );

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}