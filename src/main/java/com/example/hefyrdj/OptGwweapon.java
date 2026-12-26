package com.example.hefyrdj;

import net.godwand.skill.GodWandSkill;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod("hefyrdj")
public class OptGwweapon {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "hefyrdj");
	public static final List<Item> WEAPONS = new ArrayList<>();
	public static final Map<String, String> SHAPE_BY_ITEM = new HashMap<>();

	private static void reg(String id, GodWandSkill skill, int mode) {
		RegistryObject<Item> ro = ITEMS.register(id, () -> new OptGwweaponItem(skill, mode));
		WEAPONS.add(ro.get());
		SHAPE_BY_ITEM.put(id, "GILGAMESH");
	}

	public OptGwweapon() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ITEMS.register(modBus);
		modBus.addListener(this::addCreative);
		reg("opt_gwweapon_atomic", GodWandSkill.ATOMIC, 5);
	}

	private void addCreative(BuildCreativeModeTabContentsEvent e) {
		if (e.getTabKey() == CreativeModeTabs.COMBAT) WEAPONS.forEach(w -> e.accept(new ItemStack(w)));
	}
}
