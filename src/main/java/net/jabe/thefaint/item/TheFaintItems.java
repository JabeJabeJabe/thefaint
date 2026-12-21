package net.jabe.thefaint.item;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.jabe.thefaint.TheFaint.MODID;

public class TheFaintItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> FAINT_NEEDLE = ITEMS.registerSimpleItem("faint_needle");
    public static final DeferredItem<Item> FAINT_THREAD = ITEMS.registerSimpleItem("faint_thread");
    public static final DeferredItem<Item> SEAM_RIPPER = ITEMS.registerSimpleItem("seam_ripper");


}
