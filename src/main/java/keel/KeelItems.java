package keel;

import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class KeelItems {
    public static final RegistryKey<ItemGroup> KEEL_GROUP_KEY = RegistryKey.of(Registries.ITEM_GROUP.getKey(), Identifier.of(KeelDimension.MOD_ID, "item_group"));
    public static final ItemGroup KEEL_ITEM_GROUP = FabricItemGroup.builder()
		.icon(() -> new ItemStack(KeelItems.KEEL_ESSENCE))
		.displayName(Text.translatable("itemGroup.keel_dimension"))
		.build();

    public static final RegistryEntry<StatusEffect> KELER = Registry.registerReference(
        Registries.STATUS_EFFECT,
        Identifier.of(KeelDimension.MOD_ID, "keler"),
        new KelerEffect()
    );

    public static final Item KEEL_ESSENCE = register("keel_essence", Item::new, new Item.Settings());
    public static final Potion KEEL_POTION = Registry.register(
        Registries.POTION,
        Identifier.of(KeelDimension.MOD_ID, "keler"),
        new Potion(
            "keler",
            new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0),
            new StatusEffectInstance(KELER, 1800, 0)
        )
    );

    public static void initialize() {
        // Register item group
        Registry.register(Registries.ITEM_GROUP, KEEL_GROUP_KEY, KEEL_ITEM_GROUP);
        ItemGroupEvents.modifyEntriesEvent(KEEL_GROUP_KEY).register(itemGroup -> {
            itemGroup.add(KeelItems.KEEL_ESSENCE);
            itemGroup.add(PotionContentsComponent.createStack(Items.POTION, Registries.POTION.getEntry(KEEL_POTION)));
        });

        // Register potion
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.registerPotionRecipe(Potions.WATER, KEEL_ESSENCE, Registries.POTION.getEntry(KEEL_POTION));
        });
    }

    public static Item register(String name, Function<Item.Settings, Item> itemFactory, Item.Settings settings) {
		// Create the item key.
		RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(KeelDimension.MOD_ID, name));

		// Create the item instance.
		Item item = itemFactory.apply(settings.registryKey(itemKey));

		// Register the item.
		Registry.register(Registries.ITEM, itemKey, item);

		return item;
	}
}
