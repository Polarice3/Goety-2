package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.ExcavatorModel;
import com.Polarice3.Goety.common.entities.ally.illager.ExcavatorServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ExcavatorServantRenderer<T extends ExcavatorServant> extends MobRenderer<T, ExcavatorModel<T>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/illager/excavator.png");
    protected static final ResourceLocation ORIGINAL = Goety.location("textures/entity/servants/illager/excavator_original.png");

    public ExcavatorServantRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ExcavatorModel<>(renderManagerIn.bakeLayer(ModModelLayer.EXCAVATOR)), 0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, renderManagerIn));
        this.addLayer(new CandleGlowLayer<>(this));
        this.addLayer(new ItemInHandLayer<>(this, renderManagerIn.getItemInHandRenderer()));
    }

    protected void scale(T entity, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(f, f, f);
    }

    @Override
    public void render(T p_115455_, float p_115456_, float p_115457_, PoseStack p_115458_, MultiBufferSource p_115459_, int p_115460_) {
        ExcavatorModel<T> model1 = this.getModel();
        model1.setBackpack(p_115455_.hasBackpack());
        super.render(p_115455_, p_115456_, p_115457_, p_115458_, p_115459_, p_115460_);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity.isHostile() || !MobsConfig.ExcavatorServantTexture.get()){
            return ORIGINAL;
        } else {
            return TEXTURE;
        }
    }

    public static class CandleGlowLayer<T extends ExcavatorServant, M extends ExcavatorModel<T>> extends RenderLayer<T, M> {
        private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(Goety.location("textures/entity/servants/illager/excavator_glow.png"));
        private static final RenderType RENDER_TYPE_ORIGINAL = RenderType.entityCutoutNoCull(Goety.location("textures/entity/servants/illager/excavator_original_glow.png"));

        public CandleGlowLayer(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, T excavator, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!excavator.isInvisible() && excavator.isAlive()) {
                VertexConsumer vertexconsumer = bufferIn.getBuffer(this.getRenderType(excavator));
                this.getParentModel().renderToBuffer(matrixStackIn, vertexconsumer, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }

        public RenderType getRenderType(T entity) {
            if (entity.isHostile() || !MobsConfig.ExcavatorServantTexture.get()){
                return RENDER_TYPE_ORIGINAL;
            } else {
                return RENDER_TYPE;
            }
        }
    }
}
