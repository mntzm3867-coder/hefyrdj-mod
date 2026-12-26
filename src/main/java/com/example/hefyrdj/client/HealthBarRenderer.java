package com.example.hefyrdj.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "hefyrdj", value = Dist.CLIENT)
public class HealthBarRenderer {
	private static final double RANGE = 24.0;
	private static final int TARGETS = 0;
	private static final boolean SHOW_NAME = true;
	private static final boolean SHOW_NUMBERS = true;
	private static final float HEAD_OFF = 0.1F;
	private static final boolean V21 = false;
	private static final int COL_HOSTILE = 0xFFE23B3B;
	private static final int COL_PASSIVE = 0xFF3FE03F;
	private static final int COL_NEUTRAL = 0xFFE8D24A;
	private static final int COL_HEART = 0xFFE23B3B;

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
		Matrix4f base = new Matrix4f(event.getPoseStack().last().pose());
		Vec3 cam = event.getCamera().getPosition();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.options.hideGui) return;
		MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
		VertexConsumer vc = buf.getBuffer(RenderType.gui());
		for (LivingEntity ent : mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(RANGE))) {
			if (ent == mc.player || !ent.isAlive() || ent.isInvisible()) continue;
			if (!pass(ent)) continue;
			draw(mc, base, vc, buf, ent,
				(float) (ent.getX() - cam.x),
				(float) (ent.getY() + ent.getBbHeight() + HEAD_OFF - cam.y),
				(float) (ent.getZ() - cam.z));
		}
		buf.endBatch(RenderType.gui());
	}

	private static boolean pass(LivingEntity ent) {
		if (TARGETS == 1) return ent instanceof Monster;
		if (TARGETS == 2) return ent instanceof Animal;
		if (TARGETS == 3) return ent instanceof Player;
		return true;
	}

	private static int colorFor(LivingEntity ent) {
		if (ent instanceof Monster) return COL_HOSTILE;
		if (ent instanceof Animal) return COL_PASSIVE;
		return COL_NEUTRAL;
	}

	private static void draw(Minecraft mc, Matrix4f base, VertexConsumer vc, MultiBufferSource buf, LivingEntity ent, float dx, float dy, float dz) {
		float hp = Math.max(0.0F, ent.getHealth());
		float mx = Math.max(1.0F, ent.getMaxHealth());
		Matrix4f m = new Matrix4f(base);
		m.translate(dx, dy, dz);
		m.rotateY((float) Mth.atan2(-dx, -dz));
		int col = colorFor(ent);
		quad(vc, m, -0.45F, 0.0F, 0.45F, 0.12F, 0x88000000);
		float w = 0.86F * Math.max(0.0F, Math.min(1.0F, hp / mx));
		if (w > 0.001F) quad(vc, m, -0.43F, 0.02F, -0.43F + w, 0.10F, col);
		String label = (SHOW_NAME ? ent.getName().getString() + " " : "") + (SHOW_NUMBERS ? ((int) Math.ceil(hp)) + "/" + ((int) Math.ceil(mx)) + " " : "");
		if (!label.isEmpty()) {
			Matrix4f tm = new Matrix4f(m);
			tm.scale(0.012F, 0.012F, 0.012F);
			mc.font.drawInBatch(label, -mc.font.width(label) / 2.0F, -10.0F, 0xFFEFEFEF, false, tm, buf, Font.DisplayMode.SEE_THROUGH, 0, 0xF000F0);
		}
		heart(vc, m, 0.50F, 0.01F);
	}

	private static void heart(VertexConsumer vc, Matrix4f m, float x, float y) {
		float s = 0.045F;
		quad(vc, m, x, y + s, x + s, y + 2F * s, COL_HEART);
		quad(vc, m, x + s, y + s, x + 2F * s, y + 2F * s, COL_HEART);
		quad(vc, m, x + 0.5F * s, y, x + 1.5F * s, y + s, COL_HEART);
		quad(vc, m, x + 1.1F * s, y - s, x + 1.9F * s, y, COL_HEART);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float x2, float y2, int argb) {
		float a = ((argb >>> 24) & 0xFF) / 255.0F;
		float r = ((argb >>> 16) & 0xFF) / 255.0F;
		float g = ((argb >>> 8) & 0xFF) / 255.0F;
		float b = (argb & 0xFF) / 255.0F;
		if (V21) {
			vc.addVertex(m, x1, y1, 0.0F).setColor(r, g, b, a);
			vc.addVertex(m, x2, y1, 0.0F).setColor(r, g, b, a);
			vc.addVertex(m, x2, y2, 0.0F).setColor(r, g, b, a);
			vc.addVertex(m, x1, y2, 0.0F).setColor(r, g, b, a);
		} else {
			vc.vertex(m, x1, y1, 0.0F).color(r, g, b, a).endVertex();
			vc.vertex(m, x2, y1, 0.0F).color(r, g, b, a).endVertex();
			vc.vertex(m, x2, y2, 0.0F).color(r, g, b, a).endVertex();
			vc.vertex(m, x1, y2, 0.0F).color(r, g, b, a).endVertex();
		}
	}
}
