package net.jabe.thefaint.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.jabe.thefaint.TheFaint.MODID;

public class TheFaintItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> FAINT_NEEDLE = ITEMS.registerItem("faint_needle", FaintNeedleItem::new,
            p -> p.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<Item> FAINT_THREAD = ITEMS.registerItem("faint_thread", FaintThreadItem::new,
            p -> p.rarity(Rarity.EPIC)); //removed .stacksTo(1) to leave the possibility of a weird-to-think-of recipe in the future that uses multiple thread to craft
    public static final DeferredItem<Item> SEAM_RIPPER = ITEMS.registerItem("seam_ripper", SeamRipperItem::new,
            p -> p.stacksTo(1));


}
