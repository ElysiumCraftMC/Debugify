package dev.isxander.debugify.client.mixins.basic.mc197260;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ArmorStandEntityRenderer;
import net.minecraft.client.render.entity.model.ArmorStandArmorEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import org.spongepowered.asm.mixin.Mixin;

@BugFix(id = "MC-197260", category = FixCategory.BASIC, env = BugFix.Env.CLIENT, description = "Armor Stand renders itself and armor dark if its head is in a solid block")
@Mixin(ArmorStandEntityRenderer.class)
public abstract class ArmorStandEntityRendererMixin extends LivingEntityRendererMixin<ArmorStandEntity, ArmorStandArmorEntityModel> {

    /**
     * Overrides the light level passed to the renderer, with the maximum of:
     * <ul>
     *     <li>The block below the armor stand</li>
     *     <li>Bottom of the armor stand</li>
     *     <li>Top of the armor stand</li>
     *     <li>The block above the armor stand</li>
     * </ul>
     */
    @Override
    public int modifyProvidedLightLevel(int providedLightLevel, ArmorStandEntity livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider) {
        int blockLight = LightmapTextureManager.getBlockLightCoordinates(providedLightLevel);
        int skyLight = LightmapTextureManager.getSkyLightCoordinates(providedLightLevel);
        if (blockLight >= 15 || skyLight >= 15) {
            return providedLightLevel;
        }

        for (int offset : new int[] { -1, 0, 2, 3 }) {
            BlockPos pos = livingEntity.getBlockPos().add(0, offset, 0);
            blockLight = Math.max(blockLight, livingEntity.world.getLightLevel(LightType.BLOCK, pos));
            skyLight = Math.max(skyLight, livingEntity.world.getLightLevel(LightType.SKY, pos));
        }
        return LightmapTextureManager.pack(blockLight, skyLight);
    }
}
