package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.MudGolemAnimations;
import com.Polarice3.Goety.common.entities.ally.golem.MudGolem;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class MudGolemModel<T extends MudGolem> extends HierarchicalModel<T> {
	private final ModelPart root;

	public MudGolemModel(ModelPart root) {
		this.root = root;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Mud_Golem = partdefinition.addOrReplaceChild("Mud_Golem", CubeListBuilder.create(), PartPose.offset(0.5F, 24.0F, 0.0F));

		PartDefinition Body = Mud_Golem.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(56, 41).addBox(-2.75F, -6.25F, -3.0F, 6.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.75F, -6.0F, -0.25F));

		PartDefinition cube_r1 = Body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(34, 51).addBox(-6.0F, -5.25F, -1.0F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.05F, -1.0F, -8.35F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r2 = Body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -2.0F, -8.0F, 14.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.75F, -6.0F, 0.75F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r3 = Body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 90).addBox(-6.75F, -2.75F, -8.25F, 14.0F, 13.0F, 14.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.75F, -5.25F, 0.9F, 0.0F, 0.7854F, 0.0F));

		PartDefinition Eyes = Body.addOrReplaceChild("Eyes", CubeListBuilder.create(), PartPose.offset(0.05F, 0.0F, -4.85F));

		PartDefinition Eyes_r1 = Eyes.addOrReplaceChild("Eyes_r1", CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -3.0F, -2.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, 1.0F, -0.65F, 0.0F, 0.7854F, 0.0F));

		PartDefinition Hat = Body.addOrReplaceChild("Hat", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, 0.0F));

		PartDefinition cube_r4 = Hat.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(48, 71).addBox(-13.0F, 0.5F, -7.0F, 20.0F, 1.0F, 20.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0429F, -8.5F, -4.0607F, 0.0F, 0.7854F, 0.0F));

		PartDefinition cube_r5 = Hat.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(72, 54).addBox(-7.0F, -1.5F, -7.0F, 14.0F, 3.0F, 14.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0429F, -9.5F, -0.0607F, 0.0F, 0.7854F, 0.0F));

		PartDefinition Plane1 = Body.addOrReplaceChild("Plane1", CubeListBuilder.create().texOffs(56, 36).mirror().addBox(-3.5F, -5.0F, -0.15F, 7.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.25F, -8.0F, 5.9F));

		PartDefinition Plane2 = Body.addOrReplaceChild("Plane2", CubeListBuilder.create().texOffs(56, 36).addBox(-3.5F, -5.0F, 0.0F, 7.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.25F, -8.0F, -5.25F));

		PartDefinition Plane3 = Body.addOrReplaceChild("Plane3", CubeListBuilder.create(), PartPose.offset(-2.25F, -7.75F, 0.25F));

		PartDefinition cube_r6 = Plane3.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(56, 9).addBox(-5.0F, -9.0F, 0.0F, 9.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition Plane4 = Body.addOrReplaceChild("Plane4", CubeListBuilder.create(), PartPose.offset(2.25F, -7.75F, 0.25F));

		PartDefinition cube_r7 = Plane4.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(74, 9).addBox(-5.0F, -9.0F, 0.0F, 9.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition Plane5 = Body.addOrReplaceChild("Plane5", CubeListBuilder.create().texOffs(0, 51).addBox(-9.0F, -9.0F, 0.0F, 17.0F, 10.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.25F, -7.75F, 0.25F));

		PartDefinition Right_Leg = Mud_Golem.addOrReplaceChild("Right_Leg", CubeListBuilder.create().texOffs(56, 18).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.75F, -4.0F, 2.5F));

		PartDefinition Left_Leg = Mud_Golem.addOrReplaceChild("Left_Leg", CubeListBuilder.create().texOffs(56, 27).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.25F, -4.0F, 2.5F));

		PartDefinition Right_Arm = Mud_Golem.addOrReplaceChild("Right_Arm", CubeListBuilder.create().texOffs(28, 24).addBox(-3.5F, -11.5F, -3.5F, 7.0F, 20.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(100, 27).addBox(-3.5F, -11.5F, -3.5F, 7.0F, 20.0F, 7.0F, new CubeDeformation(0.1F)), PartPose.offset(-13.25F, -8.5F, -3.25F));

		PartDefinition Left_Arm = Mud_Golem.addOrReplaceChild("Left_Arm", CubeListBuilder.create().texOffs(0, 24).addBox(-3.5F, -11.5F, -3.5F, 7.0F, 20.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(100, 0).addBox(-3.5F, -11.5F, -3.5F, 7.0F, 20.0F, 7.0F, new CubeDeformation(0.1F)), PartPose.offset(12.0F, -8.5F, -3.25F));

		PartDefinition Prop = Left_Arm.addOrReplaceChild("Prop", CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, -5.0F, -3.5F, 0.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.5F, -1.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(MudGolem entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.animate(entity.idleAnimationState, MudGolemAnimations.IDLE, ageInTicks);
		this.animate(entity.punchAnimationState, MudGolemAnimations.PUNCH, ageInTicks);
		this.animate(entity.plantAnimationState, MudGolemAnimations.PLANT, ageInTicks);
		this.animateWalk(MudGolemAnimations.WALK, limbSwing, limbSwingAmount, 2.5F, 20.0F);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}
}