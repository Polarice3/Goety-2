package com.Polarice3.Goety.client.render.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class CursedKnightArmorNewModel extends HumanoidModel<LivingEntity> {
	public final ModelPart head;
	public final ModelPart body;
	public final ModelPart cape;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;

	public CursedKnightArmorNewModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.cape = this.body.getChild("cape");
		this.right_arm = root.getChild("right_arm");
		this.left_arm = root.getChild("left_arm");
		this.right_leg = root.getChild("right_leg");
		this.left_leg = root.getChild("left_leg");
	}

	public static LayerDefinition createInnerLayer(){
		return createBodyLayer(LayerDefinitions.INNER_ARMOR_DEFORMATION);
	}

	public static LayerDefinition createOuterLayer(){
		return createBodyLayer(LayerDefinitions.OUTER_ARMOR_DEFORMATION);
	}

	public static LayerDefinition createBodyLayer(CubeDeformation cubeDeformation) {
		MeshDefinition meshdefinition = HumanoidModel.createMesh(cubeDeformation, 0.0F);
		PartDefinition partdefinition = meshdefinition.getRoot();
		float addScale = 0.25F;

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.1F + addScale))
				.texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 11.0F, 10.0F, new CubeDeformation(0.0F + addScale)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head_thingy = head.addOrReplaceChild("head_thingy", CubeListBuilder.create().texOffs(112, 0).addBox(-2.0F, -34.0F, 0.0F, 4.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(80, 14).addBox(-1.5F, -38.0F, -2.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(66, 16).addBox(-1.5F, -38.0F, 6.0F, 3.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition grill = head.addOrReplaceChild("grill", CubeListBuilder.create().texOffs(72, 0).addBox(-5.5F, -3.0F, -8.5F, 11.0F, 5.0F, 9.0F, new CubeDeformation(0.0F + addScale)), PartPose.offsetAndRotation(0.0F, -5.0F, 1.5F, -0.3054F, 0.0F, 0.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F + addScale))
				.texOffs(0, 21).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 13.0F, 6.0F, new CubeDeformation(-0.1F + addScale))
				.texOffs(34, 16).addBox(-5.0F, -0.5F, -3.0F, 10.0F, 13.0F, 6.0F, new CubeDeformation(0.2F + addScale)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(102, 14).addBox(-6.0F, 0.0F, -2.0F, 12.0F, 22.0F, 4.0F, new CubeDeformation(0.25F + addScale)), PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, 0.1309F, 0.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(80, 26).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F + addScale))
				.texOffs(46, 40).addBox(-3.75F, -2.75F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.15F + addScale)), PartPose.offset(-5.5F, 2.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(80, 26).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.1F + addScale)).mirror(false)
				.texOffs(46, 40).mirror().addBox(-1.25F, -2.75F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.15F + addScale)).mirror(false), PartPose.offset(5.5F, 2.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(80, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F + addScale))
				.texOffs(96, 42).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F + addScale)), PartPose.offset(-2.0F, 12.0F, 0.0F));

		PartDefinition leg1_r1 = right_leg.addOrReplaceChild("leg1_r1", CubeListBuilder.create().texOffs(24, 40).addBox(-2.0F, -1.0F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.25F + addScale)), PartPose.offsetAndRotation(-1.5F, 0.25F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(80, 42).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F + addScale)).mirror(false)
				.texOffs(96, 42).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F + addScale)).mirror(false), PartPose.offset(2.0F, 12.0F, 0.0F));

		PartDefinition leg1_r2 = left_leg.addOrReplaceChild("leg1_r2", CubeListBuilder.create().texOffs(24, 40).mirror().addBox(-3.0F, -1.0F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.25F + addScale)).mirror(false), PartPose.offsetAndRotation(1.5F, 0.25F, 0.0F, 0.0F, 0.0F, -0.0873F));

		return LayerDefinition.create(meshdefinition, 256, 64);
	}

	public CursedKnightArmorNewModel animate(LivingEntity entity){
		float partialTick = Minecraft.getInstance().getFrameTime();
		float limbSwingAmount = entity.walkAnimation.speed(partialTick);
		float limbSwing = entity.walkAnimation.position(partialTick);
		float f = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		float f1 = Mth.cos((float) (limbSwing * 0.6662F + Math.PI)) * 1.4F * limbSwingAmount;
		float f2 = Math.min(f, f1);
		this.cape.xRot += -f2 / 2.0F;
		return this;
	}

	@Override
	public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
	}

	@Override
	protected Iterable<ModelPart> headParts() {
		return ImmutableList.of(this.head);
	}

	@Override
	protected Iterable<ModelPart> bodyParts() {
		return ImmutableList.of(this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg);
	}
}