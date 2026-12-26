package com.example.hefyrdj;

import net.godwand.item.GodWandItem;
import net.godwand.skill.GodWandSkill;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class OptGwweaponItem extends GodWandItem {
	public final GodWandSkill skill;
	public final int mode;
	public OptGwweaponItem(GodWandSkill skill, int mode) {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
		this.skill = skill;
		this.mode = mode;
	}
	/* وضع القدرة على العنصر نفسه بأول tick للجرد (give/صندوق/وصفة — كل الطرق) */
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if (!level.isClientSide && !stack.hasTag()) {
			CompoundTag tag = stack.getOrCreateTag();
			if (!tag.contains("GodWandMode")) {
				tag.putInt("GodWandMode", this.mode);
				tag.putInt("GodWandLocked", 1);
			}
		}
		super.inventoryTick(stack, level, entity, slot, selected);
	}
}
