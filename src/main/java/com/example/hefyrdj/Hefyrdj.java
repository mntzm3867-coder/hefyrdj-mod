package com.example.hefyrdj;

import dev.yujiancraft.combat.technique.TechniqueMode;
import dev.yujiancraft.formation.FormationMode;
import dev.yujiancraft.item.FlyingSwordItem;
import dev.yujiancraft.material.FlyingSwordMaterial;
import dev.yujiancraft.visual.FlyingSwordSeries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Hefyrdj.MOD_ID)
public class Hefyrdj {

	public static final String MOD_ID = "hefyrdj";

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

	// ---- الميزات المولدة تلقائياً (forge/neo native) ----
	public static final RegistryObject<Block> LUCKY_BLOCK_BLOCK = BLOCKS.register("lucky_block",
			() -> new Block(BlockBehaviour.Properties.of().strength(1.0F, 1.0F).sound(SoundType.STONE)));
	public static final RegistryObject<Item> LUCKY_BLOCK_ITEM = ITEMS.register("lucky_block",
			() -> new BlockItem(LUCKY_BLOCK_BLOCK.get(), new Item.Properties()));
	public static final RegistryObject<Item> YJSWORDARRAYIRON = ITEMS.register("yj_sword_array_iron",
			() -> new FlyingSwordItem(FlyingSwordMaterial.IRON, FlyingSwordSeries.STANDARD, new Item.Properties()));

	public Hefyrdj() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener(this::addCreative);
		MinecraftForge.EVENT_BUS.addListener(this::onYjRightClick);
	}

	private void onYjRightClick(PlayerInteractEvent.RightClickItem event) {
		ItemStack stack = event.getItemStack();
		if (!(stack.getItem() instanceof FlyingSwordItem) || event.getLevel().isClientSide) return;
		if (!(event.getEntity() instanceof ServerPlayer sp)) return;
		if (stack.getItem() == YJSWORDARRAYIRON.get()) {
			FlyingSwordItem.selectTechnique(sp, TechniqueMode.SWORD_ARRAY);
			FlyingSwordItem.selectFormationMode(sp, FormationMode.RING);
		}
	}

	private void addCreative(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) { event.accept(LUCKY_BLOCK_BLOCK.get()); event.accept(LUCKY_BLOCK_ITEM.get()); }
		if (event.getTabKey() == CreativeModeTabs.COMBAT) { event.accept(YJSWORDARRAYIRON.get()); }
	}
}
