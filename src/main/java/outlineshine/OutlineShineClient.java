package outlineshine;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public class OutlineShineClient implements ClientModInitializer {

    // ---- настройки (меняй здесь) ----
    static final boolean RAINBOW     = true;   // плавная смена цвета
    static final float   FIXED_R     = 0.20f;  // цвет, если RAINBOW = false
    static final float   FIXED_G     = 0.85f;
    static final float   FIXED_B     = 1.00f;
    static final float   SPEED       = 0.35f;  // скорость смены цвета / пульса
    static final boolean PULSE       = true;   // пульсация яркости
    static final boolean GLOW        = true;   // внешняя мягкая рамка
    static final double  GLOW_SIZE   = 0.012;  // насколько рамка свечения больше блока
    // ---------------------------------

    @Override
    public void onInitializeClient() {
        WorldRenderEvents.BLOCK_OUTLINE.register((ctx, outline) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || ctx.consumers() == null) return true;

            BlockPos pos = outline.blockPos();
            BlockState state = outline.blockState();
            VoxelShape shape = state.getOutlineShape(mc.world, pos, ShapeContext.of(outline.entity()));
            if (shape.isEmpty()) return true;

            MatrixStack matrices = ctx.matrixStack();
            VertexConsumer lines = ctx.consumers().getBuffer(RenderLayer.getLines());

            double t = (System.currentTimeMillis() % 100000L) / 1000.0 * SPEED;
            float r = FIXED_R, g = FIXED_G, b = FIXED_B;
            if (RAINBOW) {
                r = 0.5f + 0.5f * (float) Math.sin(t * Math.PI * 2);
                g = 0.5f + 0.5f * (float) Math.sin(t * Math.PI * 2 + 2.094);
                b = 0.5f + 0.5f * (float) Math.sin(t * Math.PI * 2 + 4.188);
            }
            float pulse = PULSE ? 0.65f + 0.35f * (float) Math.sin(t * Math.PI * 4) : 1f;

            double ox = pos.getX() - outline.cameraX();
            double oy = pos.getY() - outline.cameraY();
            double oz = pos.getZ() - outline.cameraZ();

            // основная яркая обводка
            WorldRenderer.drawShapeOutline(matrices, lines, shape, ox, oy, oz, r, g, b, pulse);

            // свечение: чуть увеличенная копия формы, полупрозрачная
            if (GLOW) {
                Box bounds = shape.getBoundingBox().expand(GLOW_SIZE);
                VoxelShape glow = VoxelShapes.cuboid(bounds);
                WorldRenderer.drawShapeOutline(matrices, lines, glow, ox, oy, oz, r, g, b, 0.35f * pulse);
                Box bounds2 = shape.getBoundingBox().expand(GLOW_SIZE * 2.2);
                WorldRenderer.drawShapeOutline(matrices, lines, VoxelShapes.cuboid(bounds2), ox, oy, oz, r, g, b, 0.15f * pulse);
            }

            return false; // отключаем ванильную чёрную обводку
        });
    }
}
