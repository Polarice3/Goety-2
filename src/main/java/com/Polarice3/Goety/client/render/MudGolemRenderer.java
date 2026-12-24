package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MudGolemModel;
import com.Polarice3.Goety.common.entities.ally.golem.MudGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MudGolemRenderer<T extends MudGolem> extends MobRenderer<T, MudGolemModel<T>> {
    private static final ResourceLocation TEXTURE_LOCATION = Goety.location("textures/entity/servants/mud_golem/normal.png");

    public MudGolemRenderer(EntityRendererProvider.Context p_i47208_1_) {
        super(p_i47208_1_, new MudGolemModel<>(p_i47208_1_.bakeLayer(ModModelLayer.MUD_GOLEM)), 0.5F);
        this.addLayer(new GlowLayer<>(this));
        this.addLayer(new BoneLayer<>(this));
        this.addLayer(new HatLayer<>(this));
    }

    public ResourceLocation getTextureLocation(T pEntity) {
        return TEXTURE_LOCATION;
    }

    public static class GlowLayer<T extends MudGolem, M extends MudGolemModel<T>> extends EyesLayer<T, M> {
        private static final RenderType RENDER_TYPE = RenderType.eyes(Goety.location("textures/entity/servants/mud_golem/eyes.png"));

        public GlowLayer(RenderLayerParent<T, M> p_i50919_1_) {
            super(p_i50919_1_);
        }

        public void render(PoseStack p_116983_, MultiBufferSource p_116984_, int p_116985_, T p_116986_, float p_116987_, float p_116988_, float p_116989_, float p_116990_, float p_116991_, float p_116992_) {
            if (!p_116986_.isInvisible()) {
                VertexConsumer vertexconsumer = p_116984_.getBuffer(this.renderType());
                this.getParentModel().renderToBuffer(p_116983_, vertexconsumer, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }

        @Override
        public RenderType renderType() {
            return RENDER_TYPE;
        }
    }

    public static class BoneLayer<T extends MudGolem, M extends MudGolemModel<T>> extends RenderLayer<T, M> {
        private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(Goety.location("textures/entity/servants/mud_golem/bone_meal.png"));

        public BoneLayer(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, T mudGolem, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!mudGolem.isInvisible() && mudGolem.isBoneMeal()) {
                VertexConsumer vertexconsumer = bufferIn.getBuffer(RENDER_TYPE);
                this.getParentModel().renderToBuffer(matrixStackIn, vertexconsumer, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    public static class HatLayer<T extends MudGolem, M extends MudGolemModel<T>> extends RenderLayer<T, M> {
        private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(Goety.location("textures/entity/servants/mud_golem/hat.png"));

        public HatLayer(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, T mudGolem, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!mudGolem.isInvisible() && mudGolem.hasHat()) {
                VertexConsumer vertexconsumer = bufferIn.getBuffer(RENDER_TYPE);
                this.getParentModel().renderToBuffer(matrixStackIn, vertexconsumer, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }
}
