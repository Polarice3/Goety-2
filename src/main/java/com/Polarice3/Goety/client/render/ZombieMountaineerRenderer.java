package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.MountaineerModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractZombieMountaineer;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;

public class ZombieMountaineerRenderer extends MobRenderer<AbstractZombieMountaineer, MountaineerModel<AbstractZombieMountaineer>> {
    protected static final ResourceLocation TEXTURE = Goety.location("textures/entity/servants/zombie/zombie_mountaineer.png");
    protected static final ResourceLocation HOSTILE = Goety.location("textures/entity/servants/zombie/zombie_mountaineer_hostile.png");

    public ZombieMountaineerRenderer(EntityRendererProvider.Context entityRendererManager) {
        super(entityRendererManager, new MountaineerModel<>(entityRendererManager.bakeLayer(ModModelLayer.MOUNTAINEER)),0.5F);
        this.addLayer(new HierarchicalArmorLayer<>(this, entityRendererManager));
        this.addLayer(new ItemInHandLayer<>(this, entityRendererManager.getItemInHandRenderer()));
    }

    protected void scale(AbstractZombieMountaineer entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        float f = 0.9375F;
        matrixStackIn.scale(0.9375F, 0.9375F, 0.9375F);
    }

    protected boolean isShaking(AbstractZombieMountaineer p_116561_) {
        return super.isShaking(p_116561_) || p_116561_.isConverting();
    }

    public ResourceLocation getTextureLocation(AbstractZombieMountaineer entity) {
        if (entity.isHostile() || !MobsConfig.MountaineerServantTexture.get()){
            return HOSTILE;
        } else {
            return TEXTURE;
        }
    }
}
