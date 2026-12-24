package com.Polarice3.Goety.client.render.model;


import com.Polarice3.Goety.client.render.animation.VanguardAnimations;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.VanguardServant;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class VanguardModel<T extends VanguardServant> extends HierarchicalModel<T> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart shoulders;
	private final ModelPart rightArm;
	private final ModelPart shield;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public VanguardModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.shoulders = this.body.getChild("shoulders");
		this.head = this.shoulders.getChild("head");
		this.rightArm = this.shoulders.getChild("right_arm");
		this.shield = this.rightArm.getChild("shield");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));

		PartDefinition shoulders = body.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition head = shoulders.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition helmet = head.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(0, 32).addBox(-1.0F, -10.0F, -6.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(10, 25).addBox(-1.0F, -10.0F, 5.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(40, 0).addBox(-1.0F, -10.0F, -5.0F, 2.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition armor = shoulders.addOrReplaceChild("armor", CubeListBuilder.create().texOffs(0, 50).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.1F))
				.texOffs(36, 119).addBox(-4.0F, 9.0F, -2.5F, 8.0F, 3.0F, 6.0F, new CubeDeformation(0.25F))
				.texOffs(8, 119).addBox(-4.0F, 9.0F, -2.5F, 8.0F, 3.0F, 6.0F, new CubeDeformation(0.5F))
				.texOffs(56, 109).addBox(-2.0F, 12.0F, -2.5F, 4.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_arm = shoulders.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(48, 15).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

		PartDefinition shield = right_arm.addOrReplaceChild("shield", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = shield.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(32, 66).addBox(-1.0F, 13.0F, 12.0F, 16.0F, 21.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(32, 87).addBox(-1.0F, 13.0F, 13.0F, 16.0F, 21.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, 23.0F, -22.0F, 1.5708F, 0.0F, 0.0F));

		PartDefinition ridge = shield.addOrReplaceChild("ridge", CubeListBuilder.create(), PartPose.offset(0.0F, 10.5F, -1.625F));

		PartDefinition new_shield = ridge.addOrReplaceChild("new_shield", CubeListBuilder.create().texOffs(2, 67).addBox(-6.0F, -0.5F, -8.0F, 0.0F, 1.0F, 8.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 75).addBox(-7.0F, -0.5F, -8.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 64).addBox(-7.0F, -0.5F, -19.0F, 0.0F, 1.0F, 11.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 64).addBox(7.0F, -0.5F, -19.0F, 0.0F, 1.0F, 11.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 75).addBox(6.0F, -0.5F, -8.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(2, 67).addBox(6.0F, -0.5F, -8.0F, 0.0F, 1.0F, 8.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 75).addBox(-6.0F, -0.5F, 0.0F, 12.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 13.625F));

		PartDefinition old_shield = ridge.addOrReplaceChild("old_shield", CubeListBuilder.create().texOffs(42, 108).addBox(-5.0F, -0.5F, 3.625F, 0.0F, 1.0F, 10.0F, new CubeDeformation(-0.01F))
				.texOffs(40, 118).addBox(-8.0F, -0.5F, 3.625F, 3.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(41, 118).addBox(-8.0F, -0.5F, -1.375F, 2.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(41, 118).addBox(6.0F, -0.5F, -1.375F, 2.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(48, 113).addBox(-8.0F, -0.5F, -1.375F, 0.0F, 1.0F, 5.0F, new CubeDeformation(-0.01F))
				.texOffs(49, 114).addBox(-6.0F, -0.5F, -5.375F, 0.0F, 1.0F, 4.0F, new CubeDeformation(-0.01F))
				.texOffs(49, 114).addBox(6.0F, -0.5F, -5.375F, 0.0F, 1.0F, 4.0F, new CubeDeformation(-0.01F))
				.texOffs(48, 113).addBox(8.0F, -0.5F, -1.375F, 0.0F, 1.0F, 5.0F, new CubeDeformation(-0.01F))
				.texOffs(40, 118).addBox(5.0F, -0.5F, 3.625F, 3.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(42, 108).addBox(5.0F, -0.5F, 3.625F, 0.0F, 1.0F, 10.0F, new CubeDeformation(-0.01F))
				.texOffs(44, 118).addBox(-5.0F, -0.5F, 13.625F, 10.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition top = ridge.addOrReplaceChild("top", CubeListBuilder.create(), PartPose.offset(4.5F, 0.0F, -5.375F));

		PartDefinition new_shield_top = top.addOrReplaceChild("new_shield_top", CubeListBuilder.create().texOffs(0, 75).addBox(-11.5F, -0.5F, 0.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 73).addBox(-7.5F, -0.5F, -2.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 75).addBox(-7.5F, -0.5F, -2.0F, 6.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 73).addBox(-1.5F, -0.5F, -2.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
				.texOffs(0, 75).addBox(-1.5F, -0.5F, 0.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition old_shield_top = top.addOrReplaceChild("old_shield_top", CubeListBuilder.create().texOffs(41, 118).addBox(-10.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(40, 116).addBox(-7.5F, -0.5F, -2.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
				.texOffs(40, 118).addBox(-7.5F, -0.5F, -2.0F, 6.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F))
				.texOffs(40, 116).addBox(-1.5F, -0.5F, -2.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F))
				.texOffs(41, 118).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition shield_front = ridge.addOrReplaceChild("shield_front", CubeListBuilder.create().texOffs(0, 64).addBox(-4.0F, -2.0F, -8.0F, 8.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
				.texOffs(3, 70).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.5F, 5.6F));

		PartDefinition left_arm = shoulders.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(48, 15).mirror().addBox(-1.5F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition glaive = left_arm.addOrReplaceChild("glaive", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 9.0F, -3.0F, 0.7854F, 0.0F, 0.0F));

		PartDefinition bits = glaive.addOrReplaceChild("bits", CubeListBuilder.create().texOffs(0, 91).addBox(0.0F, -16.0F, -15.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -16.0F, -16.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -17.0F, -15.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -17.0F, -16.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -16.0F, -14.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -15.0F, -13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -14.0F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -13.0F, -11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -12.0F, -10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -11.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -10.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -9.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -8.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -7.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -12.0F, -15.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -11.0F, -14.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -10.0F, -13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -9.0F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -8.0F, -11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -7.0F, -10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -5.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -6.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -4.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 81).addBox(0.0F, -3.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 82).addBox(0.0F, -2.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -2.0F, -7.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -3.0F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 91).addBox(0.0F, -15.0F, -14.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 96).addBox(0.0F, -14.0F, -13.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 96).addBox(0.0F, -13.0F, -12.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 96).addBox(0.0F, -12.0F, -11.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 91).addBox(0.0F, -11.0F, -10.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 91).addBox(0.0F, -10.0F, -9.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 91).addBox(0.0F, -9.0F, -8.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 91).addBox(0.0F, -8.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 90).addBox(0.0F, -7.0F, -6.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 89).addBox(0.0F, -3.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 92).addBox(0.0F, -6.0F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -5.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 1.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 2.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 7.0F, 8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 8.0F, 9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 9.0F, 10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 10.0F, 11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -4.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -3.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -2.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 3.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 4.0F, 5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 5.0F, 6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 6.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 89).addBox(0.0F, -4.0F, -4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(3, 88).addBox(0.0F, -3.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(3, 88).addBox(0.0F, -2.0F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, -1.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 1.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 2.0F, 2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(11, 88).addBox(0.0F, 3.0F, 3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(17, 83).addBox(0.0F, 4.0F, 4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(15, 88).addBox(0.0F, 5.0F, 5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(15, 88).addBox(0.0F, 6.0F, 6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 7.0F, 7.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 8.0F, 8.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 9.0F, 9.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 10.0F, 10.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 84).addBox(0.0F, 11.0F, 11.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, 10.0F, 12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(1, 82).addBox(0.0F, 12.0F, 10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, 11.0F, 13.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 80).addBox(0.0F, 13.0F, 11.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(8, 81).addBox(0.0F, 14.0F, 13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, 13.0F, 14.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(6, 86).addBox(0.0F, 13.0F, 13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, -4.0F, -4.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 12.0F, 0.0F));

		PartDefinition leg_armor_R = right_leg.addOrReplaceChild("leg_armor_R", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition RightLeg_r1 = leg_armor_R.addOrReplaceChild("RightLeg_r1", CubeListBuilder.create().texOffs(42, 49).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(-0.49F)), PartPose.offsetAndRotation(0.5F, -1.0F, 0.5F, 0.0F, 0.0F, 0.2182F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 12.0F, 0.0F));

		PartDefinition leg_armor_L = left_leg.addOrReplaceChild("leg_armor_L", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition LeftLeg_r1 = leg_armor_L.addOrReplaceChild("LeftLeg_r1", CubeListBuilder.create().texOffs(42, 31).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(-0.49F)), PartPose.offsetAndRotation(-0.5F, -1.0F, 0.5F, 0.0F, 0.0F, -0.2182F));

		return LayerDefinition.create(meshdefinition, 64, 128);
	}

	public static LayerDefinition createOriginalLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));

		PartDefinition shoulders = body.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition head = shoulders.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition helmet = head.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(0, 32).addBox(-1.0F, -10.0F, -6.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(34, 32).addBox(-1.0F, -11.0F, -6.0F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition armor = shoulders.addOrReplaceChild("armor", CubeListBuilder.create().texOffs(2, 112).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F))
				.texOffs(0, 50).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_arm = shoulders.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

		PartDefinition shield = right_arm.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(32, 66).addBox(-8.0F, -9.5F, -0.5F, 16.0F, 21.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(32, 87).addBox(-8.0F, -9.5F, 0.5F, 16.0F, 21.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(35, 108).addBox(-3.0F, -9.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 123).addBox(-5.0F, 10.5F, -0.5F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(51, 113).addBox(-5.0F, 1.5F, -0.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(55, 113).addBox(4.0F, 1.5F, -0.5F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(39, 118).addBox(5.0F, -7.5F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 118).addBox(-6.0F, -7.5F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(39, 110).addBox(-7.0F, -3.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(39, 112).addBox(6.0F, -3.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(43, 110).addBox(5.0F, 0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(43, 112).addBox(-7.0F, 0.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 114).addBox(-5.0F, -7.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 116).addBox(3.0F, -7.5F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 112).addBox(2.0F, -8.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(35, 110).addBox(-3.0F, -8.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(47, 117).addBox(7.0F, -3.5F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(43, 117).addBox(-8.0F, -3.5F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 10.5F, 1.0F, 1.4835F, 0.0F, 0.0F));

		PartDefinition left_arm = shoulders.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition glaive = left_arm.addOrReplaceChild("glaive", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 9.0F, -3.0F, 0.7854F, 0.0F, 0.0F));

		PartDefinition bits = glaive.addOrReplaceChild("bits", CubeListBuilder.create().texOffs(0, 91).addBox(0.0F, -16.0F, -15.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -16.0F, -16.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -17.0F, -15.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -17.0F, -16.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -16.0F, -14.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -15.0F, -13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -14.0F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -13.0F, -11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -12.0F, -10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -11.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -10.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -9.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -8.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, -7.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -6.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -12.0F, -15.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -11.0F, -14.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -10.0F, -13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -9.0F, -12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -8.0F, -11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -7.0F, -10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -5.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -6.0F, -9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(0.0F, -4.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 81).addBox(0.0F, -3.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 82).addBox(0.0F, -2.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -2.0F, -7.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -3.0F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 91).addBox(0.0F, -15.0F, -14.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 96).addBox(0.0F, -14.0F, -13.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 96).addBox(0.0F, -13.0F, -12.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 96).addBox(0.0F, -12.0F, -11.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 91).addBox(0.0F, -11.0F, -10.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 91).addBox(0.0F, -10.0F, -9.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(12, 91).addBox(0.0F, -9.0F, -8.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 91).addBox(0.0F, -8.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 90).addBox(0.0F, -7.0F, -6.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 89).addBox(0.0F, -3.0F, -7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 92).addBox(0.0F, -6.0F, -5.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, -5.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 1.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 2.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 7.0F, 8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 8.0F, 9.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 9.0F, 10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 82).addBox(0.0F, 10.0F, 11.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -4.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -3.0F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, -2.0F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 3.0F, 4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 4.0F, 5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 5.0F, 6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(13, 80).addBox(0.0F, 6.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(24, 89).addBox(0.0F, -4.0F, -4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(3, 88).addBox(0.0F, -3.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(3, 88).addBox(0.0F, -2.0F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, -1.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 1.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 2.0F, 2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(11, 88).addBox(0.0F, 3.0F, 3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(17, 83).addBox(0.0F, 4.0F, 4.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(15, 88).addBox(0.0F, 5.0F, 5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(15, 88).addBox(0.0F, 6.0F, 6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 7.0F, 7.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 8.0F, 8.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 9.0F, 9.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 88).addBox(0.0F, 10.0F, 10.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 84).addBox(0.0F, 11.0F, 11.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(7, 82).addBox(0.0F, 10.0F, 12.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(1, 82).addBox(0.0F, 12.0F, 10.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, 11.0F, 13.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 80).addBox(0.0F, 13.0F, 11.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(8, 81).addBox(0.0F, 14.0F, 13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(7, 81).addBox(0.0F, 13.0F, 14.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(6, 86).addBox(0.0F, 13.0F, 13.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, -4.0F, -4.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 12.0F, 0.0F));

		PartDefinition leg_armor_R = right_leg.addOrReplaceChild("leg_armor_R", CubeListBuilder.create().texOffs(42, 49).addBox(-2.5F, -3.25F, -2.5F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.0F, 12.0F, 0.0F));

		PartDefinition leg_armor_L = left_leg.addOrReplaceChild("leg_armor_L", CubeListBuilder.create().texOffs(42, 49).mirror().addBox(-2.5F, -3.25F, -2.5F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 128);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (!entity.isDeadOrDying()){
			this.animateHeadLookTarget(netHeadYaw, headPitch);
			if (entity.isMeleeAttacking()) {
				this.animateWalk(limbSwing, limbSwingAmount);
			}
		}
		Vec3 velocity = entity.getDeltaMovement();
		float groundSpeed = Mth.sqrt((float) ((velocity.x * velocity.x) + (velocity.z * velocity.z)));
		this.animate(entity.idleAnimationState, VanguardAnimations.IDLE, ageInTicks);
		if (this.riding){
			this.rightLeg.xRot = -1.4137167F;
			this.rightLeg.yRot = ((float)Math.PI / 10F);
			this.rightLeg.zRot = 0.07853982F;
			this.leftLeg.xRot = -1.4137167F;
			this.leftLeg.yRot = (-(float)Math.PI / 10F);
			this.leftLeg.zRot = -0.07853982F;
		} else {
			this.animate(entity.walkAnimationState, VanguardAnimations.WALK, ageInTicks, groundSpeed * 10);
		}
		this.animate(entity.attackAnimationState, VanguardAnimations.ATTACK, ageInTicks);
		this.animate(entity.stayingAnimationState, VanguardAnimations.STAYING, ageInTicks);
		this.shield.visible = entity.hasShield();
	}

	private void animateHeadLookTarget(float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = headPitch * ((float)Math.PI / 180F);
	}

	private void animateWalk(float limbSwing, float limbSwingAmount){
		this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
		this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount * 0.5F;
	}

	@Override
	public ModelPart root() {
		return this.root;
	}
}