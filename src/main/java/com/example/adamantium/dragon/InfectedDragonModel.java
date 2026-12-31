package com.example.adamantium.dragon;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/**
 * Infected dragon model ported directly from the Ice and Fire icedragon_Ground.tbl hierarchy:
 * all 110 cubes keep their exact Tabula offsets, sizes, UVs and pivots. Texture UV grid is 256x128
 * (the 512x256 png is a 2x resolution copy of that layout).
 */
public class InfectedDragonModel extends EntityModel<InfectedDragonEntity> {
    private static final float GROUND_BODY_Y = 11.6F;
    private static final float SITTING_BODY_Y = 12.5F;
    private static final float FLYING_BODY_Y = 10.6F;

    private final ResourceLocation texture;
    private final ModelRenderer[] parts = new ModelRenderer[COUNT];
    private final float[][] defaultRot = new float[COUNT][];
    private final float[][] defaultPos = new float[COUNT][];
    private ModelRenderer bodyUpper;
    private ModelRenderer bodyLower;
    private ModelRenderer tail1;
    private ModelRenderer tail2;
    private ModelRenderer tail3;
    private ModelRenderer tail4;
    private ModelRenderer tail5;
    private ModelRenderer club;
    private ModelRenderer thighR;
    private ModelRenderer legR;
    private ModelRenderer toeR1;
    private ModelRenderer toeR2;
    private ModelRenderer toeR3;
    private ModelRenderer thighL;
    private ModelRenderer legL;
    private ModelRenderer toeL3;
    private ModelRenderer toeL2;
    private ModelRenderer toeL1;
    private ModelRenderer neck1;
    private ModelRenderer neck2;
    private ModelRenderer neck3;
    private ModelRenderer head;
    private ModelRenderer headFront;
    private ModelRenderer jaw;
    private ModelRenderer armL1;
    private ModelRenderer armL2;
    private ModelRenderer clawL;
    private ModelRenderer armR1;
    private ModelRenderer armR2;
    private ModelRenderer clawR;

    public InfectedDragonModel(ResourceLocation texture) {
        this.texture = texture;
        texWidth = 256;
        texHeight = 128;

        ModelRenderer bodyUpper = new ModelRenderer(this, 67, 47);
        bodyUpper.addBox(-3.000000F, -1.800000F, 0.000000F, 6.000000F, 7.000000F, 7.000000F, 0.0F);
        bodyUpper.setPos(0.000000F, 11.600000F, -10.000000F);
        bodyUpper.xRot = 0.091106F;
        bodyUpper.yRot = 0.000000F;
        bodyUpper.zRot = 0.000000F;
        parts[0] = bodyUpper;
        this.bodyUpper = bodyUpper;
        ModelRenderer bodyLower = new ModelRenderer(this, 93, 47);
        bodyLower.addBox(-3.500000F, -1.500000F, 0.000000F, 7.000000F, 6.000000F, 7.000000F, 0.0F);
        bodyLower.setPos(0.000000F, 0.000000F, 6.700000F);
        bodyLower.xRot = -0.091106F;
        bodyLower.yRot = 0.000000F;
        bodyLower.zRot = 0.000000F;
        parts[1] = bodyLower;
        bodyUpper.addChild(bodyLower);
        this.bodyLower = bodyLower;
        ModelRenderer tail1 = new ModelRenderer(this, 75, 35);
        tail1.addBox(-2.000000F, -2.000000F, 1.000000F, 4.000000F, 5.000000F, 6.000000F, 0.0F);
        tail1.setPos(0.000000F, 0.800000F, 5.500000F);
        tail1.xRot = -0.091106F;
        tail1.yRot = 0.000000F;
        tail1.zRot = 0.000000F;
        parts[2] = tail1;
        bodyLower.addChild(tail1);
        this.tail1 = tail1;
        ModelRenderer tail2 = new ModelRenderer(this, 95, 33);
        tail2.addBox(-1.510000F, -1.600000F, 0.900000F, 3.000000F, 4.000000F, 8.000000F, 0.0F);
        tail2.setPos(0.000000F, -0.100000F, 5.800000F);
        tail2.xRot = -0.136659F;
        tail2.yRot = 0.000000F;
        tail2.zRot = 0.000000F;
        parts[3] = tail2;
        tail1.addChild(tail2);
        this.tail2 = tail2;
        ModelRenderer tail3 = new ModelRenderer(this, 72, 21);
        tail3.addBox(-1.500000F, -1.300000F, 0.900000F, 3.000000F, 3.000000F, 9.000000F, 0.0F);
        tail3.setPos(0.000000F, -0.100000F, 7.700000F);
        tail3.xRot = 0.091106F;
        tail3.yRot = 0.000000F;
        tail3.zRot = 0.000000F;
        parts[4] = tail3;
        tail2.addChild(tail3);
        this.tail3 = tail3;
        ModelRenderer tail4 = new ModelRenderer(this, 94, 20);
        tail4.addBox(-1.000000F, -0.900000F, 1.000000F, 2.000000F, 2.000000F, 8.000000F, 0.0F);
        tail4.setPos(0.000000F, 0.000000F, 8.600000F);
        tail4.xRot = 0.000000F;
        tail4.yRot = 0.000000F;
        tail4.zRot = 0.000000F;
        parts[5] = tail4;
        tail3.addChild(tail4);
        this.tail4 = tail4;
        ModelRenderer spike16 = new ModelRenderer(this, 34, 34);
        spike16.addBox(-0.500000F, -0.500000F, -0.200000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike16.setPos(0.000000F, -0.300000F, 3.800000F);
        spike16.xRot = 0.682947F;
        spike16.yRot = 0.000000F;
        spike16.zRot = 0.000000F;
        parts[6] = spike16;
        tail4.addChild(spike16);
        ModelRenderer spike17 = new ModelRenderer(this, 34, 34);
        spike17.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike17.setPos(0.000000F, -0.500000F, 7.300000F);
        spike17.xRot = 0.591841F;
        spike17.yRot = 0.000000F;
        spike17.zRot = 0.000000F;
        parts[7] = spike17;
        tail4.addChild(spike17);
        ModelRenderer tail5 = new ModelRenderer(this, 94, 9);
        tail5.addBox(-0.990000F, -0.900000F, 1.000000F, 2.000000F, 2.000000F, 8.000000F, 0.0F);
        tail5.setPos(0.000000F, 0.000000F, 7.600000F);
        tail5.xRot = 0.182038F;
        tail5.yRot = 0.000000F;
        tail5.zRot = 0.000000F;
        parts[8] = tail5;
        tail4.addChild(tail5);
        this.tail5 = tail5;
        ModelRenderer club = new ModelRenderer(this, 42, 17);
        club.addBox(-2.000000F, -0.400000F, 1.000000F, 4.000000F, 2.000000F, 8.000000F, 0.0F);
        club.setPos(0.000000F, -0.400000F, 7.500000F);
        club.xRot = 0.000000F;
        club.yRot = 0.000000F;
        club.zRot = 0.000000F;
        parts[9] = club;
        tail5.addChild(club);
        this.club = club;
        ModelRenderer tailFin2 = new ModelRenderer(this, 70, 70);
        tailFin2.addBox(0.000000F, 0.290000F, 1.310000F, 9.000000F, 0.000000F, 12.000000F, 0.0F);
        tailFin2.setPos(0.000000F, 0.000000F, 0.000000F);
        tailFin2.xRot = 0.000000F;
        tailFin2.yRot = -0.785398F;
        tailFin2.zRot = 0.087266F;
        parts[10] = tailFin2;
        club.addChild(tailFin2);
        ModelRenderer tailFin1 = new ModelRenderer(this, 70, 70);
        tailFin1.mirror = true;
        tailFin1.addBox(-9.000000F, 0.300000F, 1.310000F, 9.000000F, 0.000000F, 12.000000F, 0.0F);
        tailFin1.setPos(-0.100000F, 0.000000F, 0.000000F);
        tailFin1.xRot = 0.000000F;
        tailFin1.yRot = 0.785398F;
        tailFin1.zRot = -0.087266F;
        parts[11] = tailFin1;
        club.addChild(tailFin1);
        ModelRenderer spike20 = new ModelRenderer(this, 22, 34);
        spike20.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        spike20.setPos(0.000000F, 0.000000F, 3.000000F);
        spike20.xRot = 0.364250F;
        spike20.yRot = 0.000000F;
        spike20.zRot = 0.000000F;
        parts[12] = spike20;
        club.addChild(spike20);
        ModelRenderer spike18 = new ModelRenderer(this, 34, 34);
        spike18.addBox(-0.500000F, -0.500000F, -0.200000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike18.setPos(0.000000F, -0.300000F, 3.800000F);
        spike18.xRot = 0.682947F;
        spike18.yRot = 0.000000F;
        spike18.zRot = 0.000000F;
        parts[13] = spike18;
        tail5.addChild(spike18);
        ModelRenderer spike19 = new ModelRenderer(this, 34, 34);
        spike19.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike19.setPos(0.000000F, -0.500000F, 7.300000F);
        spike19.xRot = 0.500909F;
        spike19.yRot = 0.000000F;
        spike19.zRot = 0.000000F;
        parts[14] = spike19;
        tail5.addChild(spike19);
        ModelRenderer spike13 = new ModelRenderer(this, 34, 34);
        spike13.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike13.setPos(0.000000F, -0.900000F, 2.000000F);
        spike13.xRot = 0.455356F;
        spike13.yRot = 0.000000F;
        spike13.zRot = 0.000000F;
        parts[15] = spike13;
        tail3.addChild(spike13);
        ModelRenderer spike14 = new ModelRenderer(this, 34, 34);
        spike14.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike14.setPos(0.000000F, -0.800000F, 5.500000F);
        spike14.xRot = 0.500909F;
        spike14.yRot = 0.000000F;
        spike14.zRot = 0.000000F;
        parts[16] = spike14;
        tail3.addChild(spike14);
        ModelRenderer spike15 = new ModelRenderer(this, 34, 34);
        spike15.addBox(-0.500000F, -0.500000F, -0.200000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike15.setPos(0.000000F, -0.600000F, 8.900000F);
        spike15.xRot = 0.637394F;
        spike15.yRot = 0.000000F;
        spike15.zRot = 0.000000F;
        parts[17] = spike15;
        tail3.addChild(spike15);
        ModelRenderer spike11 = new ModelRenderer(this, 34, 34);
        spike11.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike11.setPos(0.000000F, -1.200000F, 2.300000F);
        spike11.xRot = 0.500909F;
        spike11.yRot = 0.000000F;
        spike11.zRot = 0.000000F;
        parts[18] = spike11;
        tail2.addChild(spike11);
        ModelRenderer spike12 = new ModelRenderer(this, 34, 34);
        spike12.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike12.setPos(0.000000F, -1.100000F, 5.800000F);
        spike12.xRot = 0.500909F;
        spike12.yRot = 0.000000F;
        spike12.zRot = 0.000000F;
        parts[19] = spike12;
        tail2.addChild(spike12);
        ModelRenderer spike10 = new ModelRenderer(this, 34, 34);
        spike10.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike10.setPos(0.000000F, -1.600000F, 4.600000F);
        spike10.xRot = 0.591841F;
        spike10.yRot = 0.000000F;
        spike10.zRot = 0.000000F;
        parts[20] = spike10;
        tail1.addChild(spike10);
        ModelRenderer spike8 = new ModelRenderer(this, 22, 34);
        spike8.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        spike8.setPos(0.000000F, -0.800000F, 2.800000F);
        spike8.xRot = 0.546288F;
        spike8.yRot = 0.000000F;
        spike8.zRot = 0.000000F;
        parts[21] = spike8;
        bodyLower.addChild(spike8);
        ModelRenderer spike9 = new ModelRenderer(this, 34, 34);
        spike9.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike9.setPos(0.000000F, -0.900000F, 6.500000F);
        spike9.xRot = 0.546288F;
        spike9.yRot = 0.000000F;
        spike9.zRot = 0.000000F;
        parts[22] = spike9;
        bodyLower.addChild(spike9);
        ModelRenderer thighR = new ModelRenderer(this, 0, 23);
        thighR.addBox(-1.430000F, -0.500000F, -2.000000F, 3.000000F, 7.000000F, 4.000000F, 0.0F);
        thighR.setPos(-3.700000F, 1.600000F, 6.000000F);
        thighR.xRot = -0.191986F;
        thighR.yRot = 0.000000F;
        thighR.zRot = 0.000000F;
        parts[23] = thighR;
        bodyLower.addChild(thighR);
        this.thighR = thighR;
        ModelRenderer legR = new ModelRenderer(this, 15, 23);
        legR.addBox(-1.000000F, -0.500000F, 0.000000F, 2.000000F, 7.000000F, 2.000000F, 0.0F);
        legR.setPos(0.000000F, 4.300000F, 1.900000F);
        legR.xRot = -0.331613F;
        legR.yRot = 0.000000F;
        legR.zRot = 0.000000F;
        parts[24] = legR;
        thighR.addChild(legR);
        this.legR = legR;
        ModelRenderer toeR1 = new ModelRenderer(this, 2, 64);
        toeR1.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeR1.setPos(1.000000F, 6.100000F, 1.000000F);
        toeR1.xRot = 0.436332F;
        toeR1.yRot = -0.174533F;
        toeR1.zRot = 0.000000F;
        parts[25] = toeR1;
        legR.addChild(toeR1);
        this.toeR1 = toeR1;
        ModelRenderer toeR1_1 = new ModelRenderer(this, 3, 73);
        toeR1_1.mirror = true;
        toeR1_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeR1_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeR1_1.xRot = 0.174533F;
        toeR1_1.yRot = 0.000000F;
        toeR1_1.zRot = 0.000000F;
        parts[26] = toeR1_1;
        toeR1.addChild(toeR1_1);
        ModelRenderer toeR2 = new ModelRenderer(this, 2, 64);
        toeR2.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeR2.setPos(0.000000F, 5.900000F, 0.400000F);
        toeR2.xRot = 0.523599F;
        toeR2.yRot = 0.000000F;
        toeR2.zRot = 0.000000F;
        parts[27] = toeR2;
        legR.addChild(toeR2);
        this.toeR2 = toeR2;
        ModelRenderer toeR2_1 = new ModelRenderer(this, 3, 73);
        toeR2_1.mirror = true;
        toeR2_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeR2_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeR2_1.xRot = 0.174533F;
        toeR2_1.yRot = 0.000000F;
        toeR2_1.zRot = 0.000000F;
        parts[28] = toeR2_1;
        toeR2.addChild(toeR2_1);
        ModelRenderer toeR3 = new ModelRenderer(this, 2, 64);
        toeR3.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeR3.setPos(-1.000000F, 6.100000F, 1.000000F);
        toeR3.xRot = 0.436332F;
        toeR3.yRot = 0.174533F;
        toeR3.zRot = 0.000000F;
        parts[29] = toeR3;
        legR.addChild(toeR3);
        this.toeR3 = toeR3;
        ModelRenderer toeR3_1 = new ModelRenderer(this, 3, 73);
        toeR3_1.mirror = true;
        toeR3_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeR3_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeR3_1.xRot = 0.174533F;
        toeR3_1.yRot = 0.000000F;
        toeR3_1.zRot = 0.000000F;
        parts[30] = toeR3_1;
        toeR3.addChild(toeR3_1);
        ModelRenderer thighL = new ModelRenderer(this, 0, 23);
        thighL.mirror = true;
        thighL.addBox(-1.430000F, -0.500000F, -2.000000F, 3.000000F, 7.000000F, 4.000000F, 0.0F);
        thighL.setPos(3.700000F, 1.600000F, 6.000000F);
        thighL.xRot = -0.191986F;
        thighL.yRot = 0.000000F;
        thighL.zRot = 0.000000F;
        parts[31] = thighL;
        bodyLower.addChild(thighL);
        this.thighL = thighL;
        ModelRenderer legL = new ModelRenderer(this, 15, 23);
        legL.mirror = true;
        legL.addBox(-1.000000F, -0.500000F, 0.000000F, 2.000000F, 7.000000F, 2.000000F, 0.0F);
        legL.setPos(0.000000F, 4.300000F, 1.900000F);
        legL.xRot = -0.331613F;
        legL.yRot = 0.000000F;
        legL.zRot = 0.000000F;
        parts[32] = legL;
        thighL.addChild(legL);
        this.legL = legL;
        ModelRenderer toeL3 = new ModelRenderer(this, 2, 64);
        toeL3.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeL3.setPos(1.000000F, 6.100000F, 1.000000F);
        toeL3.xRot = 0.436332F;
        toeL3.yRot = -0.174533F;
        toeL3.zRot = 0.000000F;
        parts[33] = toeL3;
        legL.addChild(toeL3);
        this.toeL3 = toeL3;
        ModelRenderer toeL3_1 = new ModelRenderer(this, 3, 73);
        toeL3_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeL3_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeL3_1.xRot = 0.174533F;
        toeL3_1.yRot = 0.000000F;
        toeL3_1.zRot = 0.000000F;
        parts[34] = toeL3_1;
        toeL3.addChild(toeL3_1);
        ModelRenderer toeL2 = new ModelRenderer(this, 2, 64);
        toeL2.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeL2.setPos(0.000000F, 5.900000F, 0.400000F);
        toeL2.xRot = 0.523599F;
        toeL2.yRot = 0.000000F;
        toeL2.zRot = 0.000000F;
        parts[35] = toeL2;
        legL.addChild(toeL2);
        this.toeL2 = toeL2;
        ModelRenderer toeL2_1 = new ModelRenderer(this, 3, 73);
        toeL2_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeL2_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeL2_1.xRot = 0.174533F;
        toeL2_1.yRot = 0.000000F;
        toeL2_1.zRot = 0.000000F;
        parts[36] = toeL2_1;
        toeL2.addChild(toeL2_1);
        ModelRenderer toeL1 = new ModelRenderer(this, 2, 64);
        toeL1.addBox(-0.500000F, -0.800000F, -3.100000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        toeL1.setPos(-1.000000F, 6.100000F, 1.000000F);
        toeL1.xRot = 0.436332F;
        toeL1.yRot = 0.174533F;
        toeL1.zRot = 0.000000F;
        parts[37] = toeL1;
        legL.addChild(toeL1);
        this.toeL1 = toeL1;
        ModelRenderer toeL1_1 = new ModelRenderer(this, 3, 73);
        toeL1_1.addBox(-0.500000F, -0.800000F, -2.500000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        toeL1_1.setPos(0.000000F, 0.000000F, -2.450000F);
        toeL1_1.xRot = 0.174533F;
        toeL1_1.yRot = 0.000000F;
        toeL1_1.zRot = 0.000000F;
        parts[38] = toeL1_1;
        toeL1.addChild(toeL1_1);
        ModelRenderer neck1 = new ModelRenderer(this, 55, 43);
        neck1.addBox(-2.500000F, -2.000000F, -5.000000F, 5.000000F, 6.000000F, 4.000000F, 0.0F);
        neck1.setPos(0.000000F, 0.500000F, 1.800000F);
        neck1.xRot = -0.174533F;
        neck1.yRot = 0.000000F;
        neck1.zRot = 0.000000F;
        parts[39] = neck1;
        bodyUpper.addChild(neck1);
        this.neck1 = neck1;
        ModelRenderer neck2 = new ModelRenderer(this, 23, 39);
        neck2.addBox(-2.000000F, -2.700000F, -5.100000F, 4.000000F, 5.000000F, 7.000000F, 0.0F);
        neck2.setPos(0.000000F, 1.200000F, -4.700000F);
        neck2.xRot = -0.046251F;
        neck2.yRot = 0.000000F;
        neck2.zRot = 0.000000F;
        parts[40] = neck2;
        neck1.addChild(neck2);
        this.neck2 = neck2;
        ModelRenderer neck3 = new ModelRenderer(this, 24, 63);
        neck3.addBox(-1.500000F, -1.600000F, -7.100000F, 3.000000F, 4.000000F, 8.000000F, 0.0F);
        neck3.setPos(0.000000F, -0.800000F, -4.400000F);
        neck3.xRot = 0.321664F;
        neck3.yRot = 0.000000F;
        neck3.zRot = 0.000000F;
        parts[41] = neck3;
        neck2.addChild(neck3);
        this.neck3 = neck3;
        ModelRenderer spike1 = new ModelRenderer(this, 34, 34);
        spike1.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike1.setPos(0.000000F, -1.400000F, -4.400000F);
        spike1.xRot = 0.500909F;
        spike1.yRot = 0.000000F;
        spike1.zRot = 0.000000F;
        parts[42] = spike1;
        neck3.addChild(spike1);
        ModelRenderer head = new ModelRenderer(this, 6, 54);
        head.addBox(-2.500000F, -2.200000F, -4.000000F, 5.000000F, 4.000000F, 4.000000F, 0.0F);
        head.setPos(0.000000F, 0.100000F, -5.500000F);
        head.xRot = 0.314159F;
        head.yRot = 0.000000F;
        head.zRot = 0.000000F;
        parts[43] = head;
        neck3.addChild(head);
        this.head = head;
        ModelRenderer headFront = new ModelRenderer(this, 5, 43);
        headFront.addBox(-2.000000F, -1.500000F, -5.000000F, 4.000000F, 3.000000F, 6.000000F, 0.0F);
        headFront.setPos(0.000000F, -0.630000F, -3.300000F);
        headFront.xRot = -0.066846F;
        headFront.yRot = 0.000000F;
        headFront.zRot = 0.000000F;
        parts[44] = headFront;
        head.addChild(headFront);
        this.headFront = headFront;
        ModelRenderer teeth2 = new ModelRenderer(this, 6, 16);
        teeth2.mirror = true;
        teeth2.addBox(-0.480000F, 2.000000F, -5.020000F, 2.000000F, 1.000000F, 5.000000F, 0.0F);
        teeth2.setPos(0.400000F, -0.700000F, 0.100000F);
        teeth2.xRot = 0.000000F;
        teeth2.yRot = 0.000000F;
        teeth2.zRot = 0.000000F;
        parts[45] = teeth2;
        headFront.addChild(teeth2);
        ModelRenderer teeth1 = new ModelRenderer(this, 6, 16);
        teeth1.addBox(-1.520000F, 2.000000F, -5.020000F, 2.000000F, 1.000000F, 5.000000F, 0.0F);
        teeth1.setPos(-0.400000F, -0.700000F, 0.100000F);
        teeth1.xRot = 0.000000F;
        teeth1.yRot = 0.000000F;
        teeth1.zRot = 0.000000F;
        parts[46] = teeth1;
        headFront.addChild(teeth1);
        ModelRenderer hornR4 = new ModelRenderer(this, 71, 36);
        hornR4.addBox(-0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 2.000000F, 0.0F);
        hornR4.setPos(0.000000F, -0.870000F, -5.600000F);
        hornR4.xRot = 0.728500F;
        hornR4.yRot = 0.000000F;
        hornR4.zRot = 0.000000F;
        parts[47] = hornR4;
        headFront.addChild(hornR4);
        ModelRenderer hornR5 = new ModelRenderer(this, 62, 30);
        hornR5.mirror = true;
        hornR5.addBox(-0.500000F, -0.830000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornR5.setPos(0.000000F, 0.770000F, 2.500000F);
        hornR5.xRot = -0.318697F;
        hornR5.yRot = 0.000000F;
        hornR5.zRot = 0.000000F;
        parts[48] = hornR5;
        hornR4.addChild(hornR5);
        ModelRenderer jaw = new ModelRenderer(this, 33, 55);
        jaw.addBox(-2.000000F, -0.400000F, -5.500000F, 4.000000F, 1.000000F, 6.000000F, 0.0F);
        jaw.setPos(0.000000F, 1.400000F, -3.200000F);
        jaw.xRot = -0.124442F;
        jaw.yRot = 0.000000F;
        jaw.zRot = 0.000000F;
        parts[49] = jaw;
        head.addChild(jaw);
        this.jaw = jaw;
        ModelRenderer teeth3 = new ModelRenderer(this, 7, 17);
        teeth3.mirror = true;
        teeth3.addBox(-0.590000F, 0.100000F, -5.300000F, 2.000000F, 2.000000F, 4.000000F, 0.0F);
        teeth3.setPos(-0.600000F, 0.100000F, -0.300000F);
        teeth3.xRot = 0.052360F;
        teeth3.yRot = 0.000000F;
        teeth3.zRot = -3.141593F;
        parts[50] = teeth3;
        jaw.addChild(teeth3);
        ModelRenderer teeth4 = new ModelRenderer(this, 7, 17);
        teeth4.addBox(-1.410000F, 0.100000F, -5.300000F, 2.000000F, 2.000000F, 4.000000F, 0.0F);
        teeth4.setPos(0.600000F, 0.100000F, -0.300000F);
        teeth4.xRot = 0.052360F;
        teeth4.yRot = 0.000000F;
        teeth4.zRot = -3.141593F;
        parts[51] = teeth4;
        jaw.addChild(teeth4);
        ModelRenderer hornR = new ModelRenderer(this, 59, 34);
        hornR.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        hornR.setPos(-1.800000F, -1.600000F, -1.600000F);
        hornR.xRot = 0.174533F;
        hornR.yRot = -0.331613F;
        hornR.zRot = -0.191986F;
        parts[52] = hornR;
        head.addChild(hornR);
        ModelRenderer hornR2 = new ModelRenderer(this, 46, 36);
        hornR2.addBox(0.010000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        hornR2.setPos(-0.500000F, 0.300000F, 3.300000F);
        hornR2.xRot = -0.069813F;
        hornR2.yRot = 0.000000F;
        hornR2.zRot = 0.000000F;
        parts[53] = hornR2;
        hornR.addChild(hornR2);
        ModelRenderer hornR3 = new ModelRenderer(this, 55, 30);
        hornR3.mirror = true;
        hornR3.addBox(-0.510000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornR3.setPos(0.500000F, 0.000000F, 2.600000F);
        hornR3.xRot = 0.052360F;
        hornR3.yRot = 0.000000F;
        hornR3.zRot = 0.000000F;
        parts[54] = hornR3;
        hornR2.addChild(hornR3);
        ModelRenderer hornL = new ModelRenderer(this, 59, 34);
        hornL.mirror = true;
        hornL.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 2.000000F, 4.000000F, 0.0F);
        hornL.setPos(1.800000F, -1.600000F, -1.600000F);
        hornL.xRot = 0.174533F;
        hornL.yRot = 0.331613F;
        hornL.zRot = 0.191986F;
        parts[55] = hornL;
        head.addChild(hornL);
        ModelRenderer hornL2 = new ModelRenderer(this, 46, 36);
        hornL2.mirror = true;
        hornL2.addBox(-0.010000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        hornL2.setPos(-0.500000F, 0.300000F, 3.300000F);
        hornL2.xRot = -0.069813F;
        hornL2.yRot = 0.000000F;
        hornL2.zRot = 0.000000F;
        parts[56] = hornL2;
        hornL.addChild(hornL2);
        ModelRenderer hornL3 = new ModelRenderer(this, 55, 30);
        hornL3.mirror = true;
        hornL3.addBox(-0.510000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornL3.setPos(0.500000F, 0.000000F, 2.600000F);
        hornL3.xRot = 0.052360F;
        hornL3.yRot = 0.000000F;
        hornL3.zRot = 0.000000F;
        parts[57] = hornL3;
        hornL2.addChild(hornL3);
        ModelRenderer hornR4_58 = new ModelRenderer(this, 36, 28);
        hornR4_58.addBox(-0.500000F, 0.000000F, 0.000000F, 1.000000F, 1.000000F, 4.000000F, 0.0F);
        hornR4_58.setPos(-1.800000F, -0.100000F, -1.800000F);
        hornR4_58.xRot = -0.174533F;
        hornR4_58.yRot = -0.314159F;
        hornR4_58.zRot = 0.000000F;
        parts[58] = hornR4_58;
        head.addChild(hornR4_58);
        ModelRenderer hornR5_59 = new ModelRenderer(this, 47, 30);
        hornR5_59.mirror = true;
        hornR5_59.addBox(-0.470000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornR5_59.setPos(0.000000F, 0.800000F, 3.600000F);
        hornR5_59.xRot = 0.087266F;
        hornR5_59.yRot = 0.000000F;
        hornR5_59.zRot = 0.000000F;
        parts[59] = hornR5_59;
        hornR4_58.addChild(hornR5_59);
        ModelRenderer hornL4 = new ModelRenderer(this, 36, 28);
        hornL4.mirror = true;
        hornL4.addBox(-0.500000F, 0.000000F, 0.000000F, 1.000000F, 1.000000F, 4.000000F, 0.0F);
        hornL4.setPos(1.800000F, -0.100000F, -1.800000F);
        hornL4.xRot = -0.174533F;
        hornL4.yRot = 0.314159F;
        hornL4.zRot = 0.000000F;
        parts[60] = hornL4;
        head.addChild(hornL4);
        ModelRenderer hornL5 = new ModelRenderer(this, 47, 30);
        hornL5.mirror = true;
        hornL5.addBox(-0.530000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornL5.setPos(0.000000F, 0.800000F, 3.600000F);
        hornL5.xRot = 0.087266F;
        hornL5.yRot = 0.000000F;
        hornL5.zRot = 0.000000F;
        parts[61] = hornL5;
        hornL4.addChild(hornL5);
        ModelRenderer hornR4_62 = new ModelRenderer(this, 59, 34);
        hornR4_62.addBox(-0.500000F, 0.000000F, 0.000000F, 1.000000F, 1.000000F, 4.000000F, 0.0F);
        hornR4_62.setPos(-0.800000F, -2.100000F, -1.800000F);
        hornR4_62.xRot = 0.349066F;
        hornR4_62.yRot = -0.314159F;
        hornR4_62.zRot = 0.000000F;
        parts[62] = hornR4_62;
        head.addChild(hornR4_62);
        ModelRenderer hornR5_63 = new ModelRenderer(this, 47, 30);
        hornR5_63.mirror = true;
        hornR5_63.addBox(-0.470000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornR5_63.setPos(0.000000F, 0.800000F, 3.600000F);
        hornR5_63.xRot = 0.052360F;
        hornR5_63.yRot = 0.000000F;
        hornR5_63.zRot = 0.000000F;
        parts[63] = hornR5_63;
        hornR4_62.addChild(hornR5_63);
        ModelRenderer hornR4_64 = new ModelRenderer(this, 59, 34);
        hornR4_64.addBox(-0.500000F, 0.000000F, 0.000000F, 1.000000F, 1.000000F, 4.000000F, 0.0F);
        hornR4_64.setPos(0.800000F, -2.100000F, -1.800000F);
        hornR4_64.xRot = 0.349066F;
        hornR4_64.yRot = 0.314159F;
        hornR4_64.zRot = 0.000000F;
        parts[64] = hornR4_64;
        head.addChild(hornR4_64);
        ModelRenderer hornR5_65 = new ModelRenderer(this, 47, 30);
        hornR5_65.mirror = true;
        hornR5_65.addBox(-0.470000F, -0.800000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        hornR5_65.setPos(0.000000F, 0.800000F, 3.600000F);
        hornR5_65.xRot = 0.052360F;
        hornR5_65.yRot = 0.000000F;
        hornR5_65.zRot = 0.000000F;
        parts[65] = hornR5_65;
        hornR4_64.addChild(hornR5_65);
        ModelRenderer spike2 = new ModelRenderer(this, 34, 34);
        spike2.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike2.setPos(0.000000F, -1.100000F, -1.200000F);
        spike2.xRot = 0.591841F;
        spike2.yRot = 0.000000F;
        spike2.zRot = 0.000000F;
        parts[66] = spike2;
        neck3.addChild(spike2);
        ModelRenderer spike3 = new ModelRenderer(this, 34, 34);
        spike3.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike3.setPos(0.000000F, -2.300000F, -2.400000F);
        spike3.xRot = 0.903208F;
        spike3.yRot = 0.000000F;
        spike3.zRot = 0.000000F;
        parts[67] = spike3;
        neck2.addChild(spike3);
        ModelRenderer spike4 = new ModelRenderer(this, 34, 34);
        spike4.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike4.setPos(0.000000F, -1.600000F, -4.000000F);
        spike4.xRot = 0.682947F;
        spike4.yRot = 0.000000F;
        spike4.zRot = 0.000000F;
        parts[68] = spike4;
        neck1.addChild(spike4);
        ModelRenderer spike5 = new ModelRenderer(this, 34, 34);
        spike5.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 2.000000F, 0.0F);
        spike5.setPos(0.000000F, -1.500000F, 1.000000F);
        spike5.xRot = 0.591841F;
        spike5.yRot = 0.000000F;
        spike5.zRot = 0.000000F;
        parts[69] = spike5;
        bodyUpper.addChild(spike5);
        ModelRenderer spike6 = new ModelRenderer(this, 22, 34);
        spike6.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        spike6.setPos(0.000000F, -1.100000F, 3.500000F);
        spike6.xRot = 0.637394F;
        spike6.yRot = 0.000000F;
        spike6.zRot = 0.000000F;
        parts[70] = spike6;
        bodyUpper.addChild(spike6);
        ModelRenderer spike7 = new ModelRenderer(this, 22, 34);
        spike7.mirror = true;
        spike7.addBox(-0.500000F, -0.500000F, 0.000000F, 1.000000F, 1.000000F, 3.000000F, 0.0F);
        spike7.setPos(0.000000F, -1.000000F, 6.500000F);
        spike7.xRot = 0.546288F;
        spike7.yRot = 0.000000F;
        spike7.zRot = 0.000000F;
        parts[71] = spike7;
        bodyUpper.addChild(spike7);
        ModelRenderer armL1 = new ModelRenderer(this, 170, 31);
        armL1.mirror = true;
        armL1.addBox(-1.000000F, -1.500000F, -2.000000F, 2.000000F, 13.000000F, 4.000000F, 0.0F);
        armL1.setPos(3.700000F, -0.700000F, 3.000000F);
        armL1.xRot = 0.715585F;
        armL1.yRot = 0.698132F;
        armL1.zRot = -1.221730F;
        parts[72] = armL1;
        bodyUpper.addChild(armL1);
        this.armL1 = armL1;
        ModelRenderer armL2 = new ModelRenderer(this, 189, 27);
        armL2.mirror = true;
        armL2.addBox(-1.000000F, -1.500000F, -1.400000F, 2.000000F, 21.000000F, 3.000000F, 0.0F);
        armL2.setPos(-0.100000F, 11.300000F, -0.100000F);
        armL2.xRot = -1.483530F;
        armL2.yRot = 0.000000F;
        armL2.zRot = 0.558505F;
        parts[73] = armL2;
        armL1.addChild(armL2);
        this.armL2 = armL2;
        ModelRenderer fingerL1_1 = new ModelRenderer(this, 145, 23);
        fingerL1_1.mirror = true;
        fingerL1_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 18.000000F, 2.000000F, 0.0F);
        fingerL1_1.setPos(-0.500000F, 19.300000F, -0.100000F);
        fingerL1_1.xRot = 2.094395F;
        fingerL1_1.yRot = 0.000000F;
        fingerL1_1.zRot = 0.000000F;
        parts[74] = fingerL1_1;
        armL2.addChild(fingerL1_1);
        ModelRenderer fingerL1_2 = new ModelRenderer(this, 152, 23);
        fingerL1_2.mirror = true;
        fingerL1_2.addBox(-0.520000F, -0.500000F, -1.000000F, 1.000000F, 17.000000F, 2.000000F, 0.0F);
        fingerL1_2.setPos(0.000000F, 17.400000F, 0.100000F);
        fingerL1_2.xRot = 0.174533F;
        fingerL1_2.yRot = 0.000000F;
        fingerL1_2.zRot = 0.000000F;
        parts[75] = fingerL1_2;
        fingerL1_1.addChild(fingerL1_2);
        ModelRenderer membraneL1 = new ModelRenderer(this, 54, 73);
        membraneL1.mirror = true;
        membraneL1.addBox(0.500000F, -1.000000F, 0.000000F, 0.000000F, 33.000000F, 18.000000F, 0.0F);
        membraneL1.setPos(-0.500000F, 0.400000F, -0.500000F);
        membraneL1.xRot = 0.091106F;
        membraneL1.yRot = 0.000000F;
        membraneL1.zRot = 0.000000F;
        parts[76] = membraneL1;
        fingerL1_1.addChild(membraneL1);
        ModelRenderer fingerL2_1 = new ModelRenderer(this, 145, 23);
        fingerL2_1.mirror = true;
        fingerL2_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 17.000000F, 2.000000F, 0.0F);
        fingerL2_1.setPos(-0.300000F, 18.600000F, -0.100000F);
        fingerL2_1.xRot = 2.268928F;
        fingerL2_1.yRot = 0.000000F;
        fingerL2_1.zRot = 0.000000F;
        parts[77] = fingerL2_1;
        armL2.addChild(fingerL2_1);
        ModelRenderer fingerL2_2 = new ModelRenderer(this, 160, 23);
        fingerL2_2.mirror = true;
        fingerL2_2.addBox(-0.520000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerL2_2.setPos(0.000000F, 16.400000F, 0.100000F);
        fingerL2_2.xRot = 0.174533F;
        fingerL2_2.yRot = 0.000000F;
        fingerL2_2.zRot = 0.000000F;
        parts[78] = fingerL2_2;
        fingerL2_1.addChild(fingerL2_2);
        ModelRenderer membraneL2 = new ModelRenderer(this, 54, 75);
        membraneL2.mirror = true;
        membraneL2.addBox(0.500000F, -0.500000F, 0.000000F, 0.000000F, 32.000000F, 18.000000F, 0.0F);
        membraneL2.setPos(-0.500000F, 0.400000F, -0.900000F);
        membraneL2.xRot = 0.091106F;
        membraneL2.yRot = 0.000000F;
        membraneL2.zRot = 0.000000F;
        parts[79] = membraneL2;
        fingerL2_1.addChild(membraneL2);
        ModelRenderer fingerL3_1 = new ModelRenderer(this, 145, 23);
        fingerL3_1.mirror = true;
        fingerL3_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerL3_1.setPos(-0.200000F, 18.300000F, -0.100000F);
        fingerL3_1.xRot = 2.530727F;
        fingerL3_1.yRot = 0.000000F;
        fingerL3_1.zRot = 0.000000F;
        parts[80] = fingerL3_1;
        armL2.addChild(fingerL3_1);
        ModelRenderer fingerL3_2 = new ModelRenderer(this, 151, 52);
        fingerL3_2.mirror = true;
        fingerL3_2.addBox(-0.520000F, -0.500000F, -1.000000F, 1.000000F, 15.000000F, 2.000000F, 0.0F);
        fingerL3_2.setPos(0.000000F, 15.400000F, 0.100000F);
        fingerL3_2.xRot = 0.174533F;
        fingerL3_2.yRot = 0.000000F;
        fingerL3_2.zRot = 0.000000F;
        parts[81] = fingerL3_2;
        fingerL3_1.addChild(fingerL3_2);
        ModelRenderer membraneL3 = new ModelRenderer(this, 54, 77);
        membraneL3.mirror = true;
        membraneL3.addBox(0.500000F, -0.500000F, 0.000000F, 0.000000F, 30.000000F, 18.000000F, 0.0F);
        membraneL3.setPos(-0.500000F, 0.200000F, -1.100000F);
        membraneL3.xRot = -0.174533F;
        membraneL3.yRot = 0.000000F;
        membraneL3.zRot = 0.000000F;
        parts[82] = membraneL3;
        fingerL3_1.addChild(membraneL3);
        ModelRenderer fingerL4_1 = new ModelRenderer(this, 145, 23);
        fingerL4_1.mirror = true;
        fingerL4_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerL4_1.setPos(-0.100000F, 18.300000F, -0.100000F);
        fingerL4_1.xRot = 2.792527F;
        fingerL4_1.yRot = 0.000000F;
        fingerL4_1.zRot = 0.000000F;
        parts[83] = fingerL4_1;
        armL2.addChild(fingerL4_1);
        ModelRenderer fingerL4_2 = new ModelRenderer(this, 151, 52);
        fingerL4_2.mirror = true;
        fingerL4_2.addBox(-0.520000F, -0.500000F, -1.000000F, 1.000000F, 15.000000F, 2.000000F, 0.0F);
        fingerL4_2.setPos(0.000000F, 15.400000F, 0.100000F);
        fingerL4_2.xRot = 0.174533F;
        fingerL4_2.yRot = 0.000000F;
        fingerL4_2.zRot = 0.000000F;
        parts[84] = fingerL4_2;
        fingerL4_1.addChild(fingerL4_2);
        ModelRenderer membraneL4 = new ModelRenderer(this, 54, 77);
        membraneL4.mirror = true;
        membraneL4.addBox(0.500000F, -0.500000F, 0.000000F, 0.000000F, 30.000000F, 18.000000F, 0.0F);
        membraneL4.setPos(-0.500000F, 0.200000F, -1.100000F);
        membraneL4.xRot = -0.314159F;
        membraneL4.yRot = 0.000000F;
        membraneL4.zRot = 0.000000F;
        parts[85] = membraneL4;
        fingerL4_1.addChild(membraneL4);
        ModelRenderer membraneL5 = new ModelRenderer(this, 106, 73);
        membraneL5.mirror = true;
        membraneL5.addBox(0.500000F, -0.500000F, 0.000000F, 0.000000F, 27.000000F, 18.000000F, 0.0F);
        membraneL5.setPos(-0.500000F, 17.800000F, 2.000000F);
        membraneL5.xRot = 2.504198F;
        membraneL5.yRot = 0.000000F;
        membraneL5.zRot = 0.000000F;
        parts[86] = membraneL5;
        armL2.addChild(membraneL5);
        ModelRenderer clawL = new ModelRenderer(this, 128, 44);
        clawL.mirror = true;
        clawL.addBox(-0.300000F, -0.800000F, -0.500000F, 2.000000F, 2.000000F, 1.000000F, 0.0F);
        clawL.setPos(0.100000F, 19.000000F, -0.100000F);
        clawL.xRot = 0.000000F;
        clawL.yRot = 0.733038F;
        clawL.zRot = 0.872665F;
        parts[87] = clawL;
        armL2.addChild(clawL);
        this.clawL = clawL;
        ModelRenderer clawL2 = new ModelRenderer(this, 128, 52);
        clawL2.mirror = true;
        clawL2.addBox(-0.300000F, -0.800000F, -0.500000F, 2.000000F, 2.000000F, 1.000000F, 0.0F);
        clawL2.setPos(2.000000F, 0.000000F, 0.000000F);
        clawL2.xRot = 0.000000F;
        clawL2.yRot = 0.000000F;
        clawL2.zRot = 0.000000F;
        parts[88] = clawL2;
        clawL.addChild(clawL2);
        ModelRenderer clawL3 = new ModelRenderer(this, 128, 61);
        clawL3.mirror = true;
        clawL3.addBox(-0.800000F, 0.700000F, -0.500000F, 2.000000F, 1.000000F, 1.000000F, 0.0F);
        clawL3.setPos(0.000000F, 0.000000F, 0.000000F);
        clawL3.xRot = 0.000000F;
        clawL3.yRot = 0.000000F;
        clawL3.zRot = 0.000000F;
        parts[89] = clawL3;
        clawL2.addChild(clawL3);
        ModelRenderer membraneL6 = new ModelRenderer(this, 156, 82);
        membraneL6.mirror = true;
        membraneL6.addBox(0.500000F, -8.800000F, 0.800000F, 0.000000F, 11.000000F, 13.000000F, 0.0F);
        membraneL6.setPos(-0.570000F, -1.900000F, 2.500000F);
        membraneL6.xRot = -1.570796F;
        membraneL6.yRot = 0.104720F;
        membraneL6.zRot = 0.034907F;
        parts[90] = membraneL6;
        armL1.addChild(membraneL6);
        ModelRenderer armR1 = new ModelRenderer(this, 170, 31);
        armR1.addBox(-1.000000F, -1.500000F, -2.000000F, 2.000000F, 13.000000F, 4.000000F, 0.0F);
        armR1.setPos(-3.700000F, -0.700000F, 3.000000F);
        armR1.xRot = 0.715585F;
        armR1.yRot = -0.698132F;
        armR1.zRot = 1.221730F;
        parts[91] = armR1;
        bodyUpper.addChild(armR1);
        this.armR1 = armR1;
        ModelRenderer armR2 = new ModelRenderer(this, 189, 27);
        armR2.addBox(-1.000000F, -1.500000F, -1.400000F, 2.000000F, 21.000000F, 3.000000F, 0.0F);
        armR2.setPos(0.100000F, 11.300000F, -0.100000F);
        armR2.xRot = -1.483530F;
        armR2.yRot = 0.000000F;
        armR2.zRot = -0.558505F;
        parts[92] = armR2;
        armR1.addChild(armR2);
        this.armR2 = armR2;
        ModelRenderer fingerR1_1 = new ModelRenderer(this, 145, 23);
        fingerR1_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 18.000000F, 2.000000F, 0.0F);
        fingerR1_1.setPos(0.500000F, 19.300000F, -0.100000F);
        fingerR1_1.xRot = 2.094395F;
        fingerR1_1.yRot = 0.000000F;
        fingerR1_1.zRot = 0.000000F;
        parts[93] = fingerR1_1;
        armR2.addChild(fingerR1_1);
        ModelRenderer fingerR_2 = new ModelRenderer(this, 152, 23);
        fingerR_2.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 17.000000F, 2.000000F, 0.0F);
        fingerR_2.setPos(0.000000F, 17.400000F, 0.100000F);
        fingerR_2.xRot = 0.174533F;
        fingerR_2.yRot = 0.000000F;
        fingerR_2.zRot = 0.000000F;
        parts[94] = fingerR_2;
        fingerR1_1.addChild(fingerR_2);
        ModelRenderer membraneR1 = new ModelRenderer(this, 54, 73);
        membraneR1.addBox(-0.500000F, -1.000000F, 0.000000F, 0.000000F, 33.000000F, 18.000000F, 0.0F);
        membraneR1.setPos(0.500000F, 0.400000F, -0.500000F);
        membraneR1.xRot = 0.091106F;
        membraneR1.yRot = 0.000000F;
        membraneR1.zRot = 0.000000F;
        parts[95] = membraneR1;
        fingerR1_1.addChild(membraneR1);
        ModelRenderer fingerR2_1 = new ModelRenderer(this, 145, 23);
        fingerR2_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 17.000000F, 2.000000F, 0.0F);
        fingerR2_1.setPos(0.300000F, 18.600000F, -0.100000F);
        fingerR2_1.xRot = 2.268928F;
        fingerR2_1.yRot = 0.000000F;
        fingerR2_1.zRot = 0.000000F;
        parts[96] = fingerR2_1;
        armR2.addChild(fingerR2_1);
        ModelRenderer fingerR2_2 = new ModelRenderer(this, 160, 23);
        fingerR2_2.addBox(-0.480000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerR2_2.setPos(0.000000F, 16.400000F, 0.100000F);
        fingerR2_2.xRot = 0.174533F;
        fingerR2_2.yRot = 0.000000F;
        fingerR2_2.zRot = 0.000000F;
        parts[97] = fingerR2_2;
        fingerR2_1.addChild(fingerR2_2);
        ModelRenderer membraneR2 = new ModelRenderer(this, 54, 75);
        membraneR2.addBox(-0.500000F, -0.500000F, 0.000000F, 0.000000F, 32.000000F, 18.000000F, 0.0F);
        membraneR2.setPos(0.500000F, 0.400000F, -0.900000F);
        membraneR2.xRot = 0.091106F;
        membraneR2.yRot = 0.000000F;
        membraneR2.zRot = 0.000000F;
        parts[98] = membraneR2;
        fingerR2_1.addChild(membraneR2);
        ModelRenderer fingerR3_1 = new ModelRenderer(this, 145, 23);
        fingerR3_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerR3_1.setPos(0.200000F, 18.300000F, -0.100000F);
        fingerR3_1.xRot = 2.530727F;
        fingerR3_1.yRot = 0.000000F;
        fingerR3_1.zRot = 0.000000F;
        parts[99] = fingerR3_1;
        armR2.addChild(fingerR3_1);
        ModelRenderer fingerR3_2 = new ModelRenderer(this, 151, 52);
        fingerR3_2.addBox(-0.480000F, -0.500000F, -1.000000F, 1.000000F, 15.000000F, 2.000000F, 0.0F);
        fingerR3_2.setPos(0.000000F, 15.400000F, 0.100000F);
        fingerR3_2.xRot = 0.174533F;
        fingerR3_2.yRot = 0.000000F;
        fingerR3_2.zRot = 0.000000F;
        parts[100] = fingerR3_2;
        fingerR3_1.addChild(fingerR3_2);
        ModelRenderer membraneR3 = new ModelRenderer(this, 54, 77);
        membraneR3.addBox(-0.500000F, -0.500000F, 0.000000F, 0.000000F, 30.000000F, 18.000000F, 0.0F);
        membraneR3.setPos(0.500000F, 0.200000F, -1.100000F);
        membraneR3.xRot = -0.174533F;
        membraneR3.yRot = 0.000000F;
        membraneR3.zRot = 0.000000F;
        parts[101] = membraneR3;
        fingerR3_1.addChild(membraneR3);
        ModelRenderer fingerR4_1 = new ModelRenderer(this, 145, 23);
        fingerR4_1.addBox(-0.500000F, -0.500000F, -1.000000F, 1.000000F, 16.000000F, 2.000000F, 0.0F);
        fingerR4_1.setPos(0.100000F, 18.300000F, -0.100000F);
        fingerR4_1.xRot = 2.792527F;
        fingerR4_1.yRot = 0.000000F;
        fingerR4_1.zRot = 0.000000F;
        parts[102] = fingerR4_1;
        armR2.addChild(fingerR4_1);
        ModelRenderer fingerR4_2 = new ModelRenderer(this, 151, 52);
        fingerR4_2.addBox(-0.480000F, -0.500000F, -1.000000F, 1.000000F, 15.000000F, 2.000000F, 0.0F);
        fingerR4_2.setPos(0.000000F, 15.400000F, 0.100000F);
        fingerR4_2.xRot = 0.174533F;
        fingerR4_2.yRot = 0.000000F;
        fingerR4_2.zRot = 0.000000F;
        parts[103] = fingerR4_2;
        fingerR4_1.addChild(fingerR4_2);
        ModelRenderer membraneR4 = new ModelRenderer(this, 54, 77);
        membraneR4.addBox(-0.500000F, -0.500000F, 0.000000F, 0.000000F, 30.000000F, 18.000000F, 0.0F);
        membraneR4.setPos(0.500000F, 0.200000F, -1.100000F);
        membraneR4.xRot = -0.314159F;
        membraneR4.yRot = 0.000000F;
        membraneR4.zRot = 0.000000F;
        parts[104] = membraneR4;
        fingerR4_1.addChild(membraneR4);
        ModelRenderer membraneR5 = new ModelRenderer(this, 106, 73);
        membraneR5.addBox(-0.500000F, -0.500000F, 0.000000F, 0.000000F, 27.000000F, 18.000000F, 0.0F);
        membraneR5.setPos(0.500000F, 17.800000F, 2.000000F);
        membraneR5.xRot = 2.504198F;
        membraneR5.yRot = 0.000000F;
        membraneR5.zRot = 0.000000F;
        parts[105] = membraneR5;
        armR2.addChild(membraneR5);
        ModelRenderer clawR = new ModelRenderer(this, 128, 44);
        clawR.mirror = true;
        clawR.addBox(-0.300000F, -0.800000F, -0.500000F, 2.000000F, 2.000000F, 1.000000F, 0.0F);
        clawR.setPos(-0.100000F, 19.000000F, -0.100000F);
        clawR.xRot = 3.141593F;
        clawR.yRot = 0.733038F;
        clawR.zRot = 2.268928F;
        parts[106] = clawR;
        armR2.addChild(clawR);
        this.clawR = clawR;
        ModelRenderer clawR2 = new ModelRenderer(this, 128, 52);
        clawR2.mirror = true;
        clawR2.addBox(-0.300000F, -0.800000F, -0.500000F, 2.000000F, 2.000000F, 1.000000F, 0.0F);
        clawR2.setPos(2.000000F, 0.000000F, 0.000000F);
        clawR2.xRot = 0.000000F;
        clawR2.yRot = 0.000000F;
        clawR2.zRot = 0.000000F;
        parts[107] = clawR2;
        clawR.addChild(clawR2);
        ModelRenderer clawR3 = new ModelRenderer(this, 128, 61);
        clawR3.mirror = true;
        clawR3.addBox(-0.800000F, 0.700000F, -0.500000F, 2.000000F, 1.000000F, 1.000000F, 0.0F);
        clawR3.setPos(0.000000F, 0.000000F, 0.000000F);
        clawR3.xRot = 0.000000F;
        clawR3.yRot = 0.000000F;
        clawR3.zRot = 0.000000F;
        parts[108] = clawR3;
        clawR2.addChild(clawR3);
        ModelRenderer membraneR6 = new ModelRenderer(this, 156, 82);
        membraneR6.addBox(-0.500000F, -8.800000F, 0.800000F, 0.000000F, 11.000000F, 13.000000F, 0.0F);
        membraneR6.setPos(0.570000F, -1.900000F, 2.500000F);
        membraneR6.xRot = -1.570796F;
        membraneR6.yRot = 0.104720F;
        membraneR6.zRot = -0.034907F;
        parts[109] = membraneR6;
        armR1.addChild(membraneR6);
        for (int i = 0; i < parts.length; i++) {
            ModelRenderer part = parts[i];
            defaultRot[i] = new float[]{part.xRot, part.yRot, part.zRot};
            defaultPos[i] = new float[]{part.x, part.y, part.z};
        }
        buildArmor();
    }

    /** Armor overlay cubes, one list per DragonArmorSlot; each cube rides on its animated parent part. */
    private final ModelRenderer[][] armorPieces = new ModelRenderer[3][];

    private void buildArmor() {
        // Head: helmet plates.
        armorPieces[0] = new ModelRenderer[]{
                armor(head, -2.5F, -2.2F, -4.0F, 5.0F, 4.0F, 4.0F, 0.35F),
                armor(headFront, -2.0F, -1.5F, -5.0F, 4.0F, 3.0F, 6.0F, 0.35F)
        };
        // Body: chest, belly and neck plates.
        armorPieces[1] = new ModelRenderer[]{
                armor(bodyUpper, -3.0F, -1.8F, 0.0F, 6.0F, 7.0F, 7.0F, 0.45F),
                armor(bodyLower, -3.5F, -1.5F, 0.0F, 7.0F, 6.0F, 7.0F, 0.45F),
                armor(neck1, -2.5F, -2.0F, -5.0F, 5.0F, 6.0F, 4.0F, 0.40F),
                armor(neck2, -2.0F, -2.7F, -5.1F, 4.0F, 5.0F, 7.0F, 0.40F),
                armor(neck3, -1.5F, -1.6F, -7.1F, 3.0F, 4.0F, 8.0F, 0.35F)
        };
        // Tail: ring-like plates along the tail up to the club.
        armorPieces[2] = new ModelRenderer[]{
                armor(tail1, -2.0F, -2.0F, 1.0F, 4.0F, 5.0F, 6.0F, 0.35F),
                armor(tail2, -1.51F, -1.6F, 0.9F, 3.0F, 4.0F, 8.0F, 0.35F),
                armor(tail3, -1.5F, -1.3F, 0.9F, 3.0F, 3.0F, 9.0F, 0.35F),
                armor(tail4, -1.0F, -0.9F, 1.0F, 2.0F, 2.0F, 8.0F, 0.35F),
                armor(tail5, -0.99F, -0.9F, 1.0F, 2.0F, 2.0F, 8.0F, 0.35F),
                armor(club, -2.0F, -0.4F, 1.0F, 4.0F, 2.0F, 8.0F, 0.35F)
        };
    }

    private ModelRenderer armor(ModelRenderer parent, float x, float y, float z, float w, float h, float d, float inflate) {
        ModelRenderer piece = new ModelRenderer(this, 0, 0);
        piece.addBox(x, y, z, w, h, d, inflate);
        parent.addChild(piece);
        return piece;
    }

    /** Renders only the armor overlay of one slot over the already animated dragon parts. */
    public void renderArmorSlot(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, int slot) {
        if (slot < 0 || slot >= armorPieces.length) {
            return;
        }
        for (ModelRenderer piece : armorPieces[slot]) {
            piece.render(matrixStack, buffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static final int[] NECK = {39, 40, 41, 43};
    private static final int[] TAIL = {2, 3, 4, 5};
    private static final int[] TAIL_BODY = {1, 2, 3, 4, 5};
    private static final int[] TOES_L = {37, 35, 33};
    private static final int[] TOES_R = {25, 27, 29};
    private static final int[] CLAW_L = {87};
    private static final int[] CLAW_R = {106};
    private static final int[] ARMS = {91, 72};
    private static final int[] THIGHS = {23, 31};
    static final float[][] GROUND = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.136659F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        -0.046251F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.715585F, 0.698132F, -1.221730F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.733038F, 0.872665F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.715585F, -0.698132F, 1.221730F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.733038F, 2.268928F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, -0.034907F,
    });
    static final float[][] STREAM_BREATH = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.136659F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.052360F, 0.000000F, 0.000000F,
        -0.203331F, 0.000000F, 0.000000F,
        0.129678F, -0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.226893F, -0.000000F, 0.000000F,
        -0.241379F, -0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        0.840725F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.715585F, 0.698132F, -1.221730F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.733038F, 0.872665F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.715585F, -0.698132F, 1.221730F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.733038F, 2.268928F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, -0.034907F,
    });

    static final float[][] BLAST_CHARGE3 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.136659F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.191986F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.308051F, 0.157080F, 0.000000F,
        -0.346099F, -0.091106F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.715585F, -0.087266F, 0.000000F,
        -0.189019F, -0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.715585F, 0.698132F, -1.221730F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.733038F, 0.872665F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.715585F, -0.698132F, 1.221730F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.733038F, 2.268928F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, -0.034907F,
    });
    static final float[][] SITTING = rows(new float[]{
        -0.170693F, 0.000000F, 0.000000F,
        -0.126013F, 0.000000F, 0.000000F,
        -0.038746F, 0.000000F, 0.000000F,
        -0.031940F, 0.000000F, 0.000000F,
        0.143466F, 0.000000F, 0.000000F,
        0.104720F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.147131F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.261799F, 0.000000F, 0.000000F,
        -0.994838F, 0.000000F, 0.000000F,
        1.548107F, -0.174533F, -0.191986F,
        0.174533F, 0.000000F, 0.000000F,
        1.593486F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        1.548107F, 0.174533F, 0.191986F,
        0.174533F, 0.000000F, 0.000000F,
        -0.261799F, 0.000000F, 0.000000F,
        -0.994838F, 0.000000F, 0.000000F,
        1.548107F, -0.174533F, -0.191986F,
        0.174533F, 0.000000F, 0.000000F,
        1.593486F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        1.548107F, 0.174533F, 0.191986F,
        0.174533F, 0.000000F, 0.000000F,
        -0.244346F, 0.000000F, 0.000000F,
        -0.185878F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.750492F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.715585F, 0.820305F, -1.256637F,
        -1.483530F, 0.000000F, 0.383972F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.087266F, 0.733038F, 0.959931F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.715585F, -0.820305F, 1.256637F,
        -1.483530F, 0.000000F, -0.383972F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.054326F, 0.733038F, 2.216568F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, -0.034907F,
    });
    static final float[][] FLYING = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.136659F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        -0.081158F, 0.000000F, 0.000000F,
        0.182038F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.296706F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.174533F, -0.045553F, -2.094395F,
        -0.774054F, 0.000000F, 0.087266F,
        0.575959F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
        0.174533F, 0.045553F, 2.094395F,
        -0.774054F, 0.000000F, -0.087266F,
        0.575959F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
    });
    static final float[][] WALK1 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, -0.034907F, 0.000000F,
        -0.136659F, -0.034907F, 0.000000F,
        0.091106F, -0.034907F, 0.000000F,
        0.000000F, -0.034907F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, -0.052360F, 0.000000F,
        0.000000F, -0.069813F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.349066F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        -0.610865F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.785398F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.785398F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.785398F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, -0.052360F, 0.000000F,
        -0.046251F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, 0.052360F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.994838F, 0.907571F, -1.047198F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        -0.174533F, 0.733038F, 0.698132F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.174533F, -0.453786F, 1.727876F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.733038F, 1.745329F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
    });
    static final float[][] WALK2 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, -0.052360F, 0.000000F,
        -0.136659F, -0.052360F, 0.000000F,
        0.091106F, -0.052360F, 0.000000F,
        0.000000F, -0.052360F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, -0.087266F, 0.000000F,
        0.000000F, -0.104720F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.401426F, 0.000000F, 0.000000F,
        -0.296706F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        -0.610865F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.488692F, 0.000000F, 0.000000F,
        -0.181514F, 0.000000F, 0.000000F,
        0.785398F, -0.174533F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.785398F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.785398F, 0.174533F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -0.174533F, -0.069813F, 0.000000F,
        -0.046251F, -0.017453F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, 0.087266F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.256637F, 0.349066F, -0.872665F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.436332F, 1.169371F, 1.221730F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        -0.401426F, -0.261799F, 1.623156F,
        -1.047198F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        2.705260F, 0.453786F, 1.850049F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
    });
    static final float[][] WALK3 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.034907F, 0.000000F,
        -0.136659F, 0.034907F, 0.000000F,
        0.091106F, 0.034907F, 0.000000F,
        0.000000F, 0.034907F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.052360F, 0.000000F,
        0.000000F, 0.069813F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.785398F, -0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.785398F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.785398F, 0.174533F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.349066F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        -0.610865F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.174533F, 0.052360F, 0.000000F,
        -0.046251F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, -0.052360F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.174533F, 0.453786F, -1.727876F,
        -1.483530F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.733038F, 1.396263F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        0.994838F, -0.907571F, 1.047198F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        2.967060F, 0.698132F, 2.443461F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
    });
    static final float[][] WALK4 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.052360F, 0.000000F,
        -0.136659F, 0.052360F, 0.000000F,
        0.091106F, 0.052360F, 0.000000F,
        0.000000F, 0.052360F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.182038F, 0.087266F, 0.000000F,
        0.000000F, 0.104720F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.488692F, 0.000000F, 0.000000F,
        -0.181514F, 0.000000F, 0.000000F,
        0.785398F, -0.174533F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.785398F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.785398F, 0.174533F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.401426F, 0.000000F, 0.000000F,
        -0.296706F, 0.000000F, 0.000000F,
        0.436332F, -0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        0.523599F, 0.000000F, 0.000000F,
        -0.610865F, 0.000000F, 0.000000F,
        0.436332F, 0.174533F, 0.000000F,
        -0.523599F, 0.000000F, 0.000000F,
        -0.174533F, 0.069813F, 0.000000F,
        -0.046251F, 0.017453F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, -0.087266F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        -0.401426F, 0.261799F, -1.623156F,
        -1.047198F, 0.000000F, 0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.436332F, 0.453786F, 1.291544F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
        1.256637F, -0.349066F, 0.872665F,
        -1.483530F, 0.000000F, -0.558505F,
        2.094395F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.268928F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.530727F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.174533F, 0.000000F, 0.000000F,
        2.792527F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        -0.314159F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        2.705260F, 1.169371F, 1.919862F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.570796F, 0.104720F, 0.034907F,
    });
    static final float[][] FLIGHT1 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.021293F, 0.000000F, 0.000000F,
        -0.049393F, 0.000000F, 0.000000F,
        0.108559F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.147131F, 0.000000F, 0.000000F,
        0.139626F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.209440F, 0.000000F, 0.000000F,
        -0.168424F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.314159F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.174533F, -0.097913F, -2.426008F,
        -0.774054F, -0.069813F, 0.157080F,
        0.698132F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.221730F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.832596F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.356194F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
        0.174533F, 0.097913F, 2.426008F,
        -0.774054F, 0.069813F, -0.157080F,
        0.698132F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.221730F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.832596F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.356194F, 0.000000F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
    });
    static final float[][] FLIGHT2 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.021293F, 0.000000F, 0.000000F,
        -0.049393F, 0.000000F, 0.000000F,
        0.073653F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.077318F, 0.000000F, 0.000000F,
        0.034907F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.157080F, 0.000000F, 0.000000F,
        -0.133518F, 0.000000F, 0.000000F,
        0.321664F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.191986F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.139626F, 0.094073F, -1.623156F,
        -0.774054F, 0.069813F, -0.174533F,
        0.575959F, 0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
        0.139626F, -0.094073F, 1.623156F,
        -0.774054F, -0.069813F, 0.174533F,
        0.575959F, -0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, -0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, -0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, -0.034907F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
    });
    static final float[][] FLIGHT3 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.073653F, 0.000000F, 0.000000F,
        0.002967F, 0.000000F, 0.000000F,
        0.038746F, 0.000000F, 0.000000F,
        0.017453F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        -0.062308F, 0.000000F, 0.000000F,
        -0.087266F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.052360F, 0.000000F, 0.000000F,
        -0.150971F, 0.000000F, 0.000000F,
        0.147131F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.279253F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.279253F, 0.191986F, -0.610865F,
        -0.774054F, 0.122173F, -0.558505F,
        0.575959F, 0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
        0.279253F, -0.191986F, 0.610865F,
        -0.774054F, -0.122173F, 0.558505F,
        0.575959F, -0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, -0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, -0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, -0.104720F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.000000F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
    });
    static final float[][] FLIGHT4 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.073653F, 0.000000F, 0.000000F,
        -0.045902F, 0.000000F, 0.000000F,
        -0.036303F, 0.000000F, 0.000000F,
        -0.087266F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        -0.184481F, 0.000000F, 0.000000F,
        -0.237365F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        0.017453F, 0.000000F, 0.000000F,
        -0.203331F, 0.000000F, 0.000000F,
        0.112225F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.279253F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.174533F, 0.139626F, -0.628319F,
        -0.774054F, 0.157080F, 0.174533F,
        0.575959F, -0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, -0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, -0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, -0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, -0.087266F, -0.122173F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
        0.174533F, -0.139626F, 0.628319F,
        -0.774054F, -0.157080F, -0.174533F,
        0.575959F, 0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.261799F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.087266F, 0.122173F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.012217F,
    });
    static final float[][] FLIGHT5 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.010996F, 0.000000F, 0.000000F,
        0.017453F, 0.000000F, 0.000000F,
        0.017453F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        -0.079762F, 0.000000F, 0.000000F,
        -0.150098F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.087266F, 0.000000F, 0.000000F,
        -0.168424F, 0.000000F, 0.000000F,
        0.112225F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.401426F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.279253F, 0.000000F, -1.308997F,
        -0.774054F, 0.034907F, 0.383972F,
        0.575959F, -0.034907F, 0.226893F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, -0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, -0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, -0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, -0.052360F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.057596F,
        0.279253F, 0.000000F, 1.308997F,
        -0.808960F, -0.034907F, -0.383972F,
        0.575959F, -0.017453F, -0.226893F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.138304F, 0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.730145F, 0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.321986F, 0.069813F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.000000F, 0.052360F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, -0.057596F,
    });
    static final float[][] FLIGHT6 = rows(new float[]{
        0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.091106F, 0.000000F, 0.000000F,
        -0.010996F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.017453F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.136659F, 0.000000F, 0.000000F,
        0.120428F, 0.000000F, 0.000000F,
        0.000000F, -0.785398F, 0.087266F,
        0.000000F, 0.785398F, -0.087266F,
        0.364250F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.455356F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.047198F, 0.000000F, 0.000000F,
        -0.331613F, 0.000000F, 0.000000F,
        1.745329F, -0.174533F, -0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        1.658063F, 0.000000F, 0.000000F,
        0.610865F, 0.000000F, 0.000000F,
        1.745329F, 0.174533F, 0.139626F,
        0.610865F, 0.000000F, 0.000000F,
        -0.122173F, 0.000000F, 0.000000F,
        -0.220784F, 0.000000F, 0.000000F,
        0.216944F, 0.000000F, 0.000000F,
        0.500909F, 0.000000F, 0.000000F,
        0.349066F, 0.000000F, 0.000000F,
        -0.066846F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        0.728500F, 0.000000F, 0.000000F,
        -0.318697F, 0.000000F, 0.000000F,
        -0.124442F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, -3.141593F,
        0.052360F, 0.000000F, -3.141593F,
        0.174533F, -0.331613F, -0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.174533F, 0.331613F, 0.191986F,
        -0.069813F, 0.000000F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        -0.174533F, -0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        -0.174533F, 0.314159F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        0.349066F, -0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.349066F, 0.314159F, 0.000000F,
        0.052360F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.903208F, 0.000000F, 0.000000F,
        0.682947F, 0.000000F, 0.000000F,
        0.591841F, 0.000000F, 0.000000F,
        0.637394F, 0.000000F, 0.000000F,
        0.546288F, 0.000000F, 0.000000F,
        0.453786F, -0.052360F, -2.094395F,
        -1.140573F, -0.034907F, 0.855211F,
        0.802851F, -0.314159F, 0.279253F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.277930F, -0.383972F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.887225F, -0.401426F, 0.069813F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.426706F, -0.226893F, -0.087266F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, -0.331613F, -0.034907F,
        0.000000F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, 0.052360F,
        0.453786F, 0.052360F, 2.094395F,
        -1.140573F, 0.034907F, -0.855211F,
        0.802851F, 0.314159F, -0.279253F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.277930F, 0.383972F, 0.000000F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        1.887225F, 0.401426F, -0.069813F,
        0.174533F, 0.000000F, 0.000000F,
        0.091106F, 0.000000F, 0.000000F,
        2.409252F, 0.226893F, 0.087266F,
        0.174533F, 0.000000F, 0.000000F,
        0.087266F, 0.000000F, 0.000000F,
        2.504198F, 0.331613F, 0.034907F,
        3.141593F, 0.698132F, 1.570796F,
        0.000000F, 0.000000F, 0.000000F,
        0.000000F, 0.000000F, 0.000000F,
        -1.457001F, 0.000000F, -0.052360F,
    });
    static final float[][][] WALK = {WALK1, WALK2, WALK3, WALK4};
    static final float[][][] FLIGHT = {FLIGHT1, FLIGHT2, FLIGHT3, FLIGHT4, FLIGHT5, FLIGHT6};
    static final int COUNT = 110;
    private static float[][] rows(float[] flat) {
        float[][] out = new float[flat.length / 3][3];
        for (int i = 0; i < out.length; i++) {
            out[i][0] = flat[i * 3];
            out[i][1] = flat[i * 3 + 1];
            out[i][2] = flat[i * 3 + 2];
        }
        return out;
    }


    @Override
    public void setupAnim(InfectedDragonEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Same as Ice and Fire DragonTabulaModelAnimator: reset to default (Ground) pose, then apply the I&F logic.
        for (int i = 0; i < parts.length; i++) {
            ModelRenderer p = parts[i];
            p.xRot = defaultRot[i][0];
            p.yRot = defaultRot[i][1];
            p.zRot = defaultRot[i][2];
            p.x = defaultPos[i][0];
            p.y = defaultPos[i][1];
            p.z = defaultPos[i][2];
        }
        // Hovering counts as air pose too: Ice and Fire dragons keep flapping their wings while hovering.
        boolean walking = !entity.isFlying() && !entity.isHovering()
                && entity.hoverProgress <= 0.0F && entity.flyProgress <= 0.0F;
        int currentIndex = walking ? (entity.walkCycle / 10) : (entity.flightCycle / 10);
        int prevIndex = currentIndex - 1;
        if (prevIndex < 0) {
            prevIndex = walking ? 3 : 5;
        }
        float[][] currentPosition = walking ? WALK[currentIndex] : FLIGHT[currentIndex];
        float[][] prevPosition = walking ? WALK[prevIndex] : FLIGHT[prevIndex];
        float delta = ((walking ? entity.walkCycle : entity.flightCycle) / 10.0F) % 1.0F;
        float partialTick = Minecraft.getInstance().getFrameTime();
        float deltaTicks = delta + (partialTick / 10.0F);
        if (delta == 0) {
            deltaTicks = 0;
        }
        for (int i = 0; i < parts.length; i++) {
            setRotationsLoop(entity, limbSwingAmount, walking, currentPosition, prevPosition, partialTick, deltaTicks, i);
        }

        float speed_walk = 0.2F;
        boolean sleeping = entity.isSleeping();
        float speed_idle = sleeping ? 0.025F : 0.05F;
        float speed_fly = 0.2F;
        float degree_walk = 0.5F;
        float degree_idle = sleeping ? 0.25F : 0.5F;
        float degree_fly = 0.5F;
        if (!entity.isNoAi()) {
            if (!walking) {
                bob(bodyUpper, -speed_fly, degree_fly * 5, false, ageInTicks, 1);
                walk(bodyUpper, -speed_fly, degree_fly * 0.1F, false, 0, 0, ageInTicks, 1);
                chain(TAIL_BODY, speed_fly, degree_fly * -0.1F, 0, ageInTicks, 1, 0);
                chain(NECK, speed_fly, degree_fly * 0.2F, -4, ageInTicks, 1, 0);
                chain(TOES_L, speed_fly, degree_fly * 0.2F, -2, ageInTicks, 1, 0);
                chain(TOES_R, speed_fly, degree_fly * 0.2F, -2, ageInTicks, 1, 0);
                walk(thighR, -speed_fly, degree_fly * 0.1F, false, 0, 0, ageInTicks, 1);
                walk(thighL, -speed_fly, degree_fly * 0.1F, true, 0, 0, ageInTicks, 1);
            } else {
                bob(bodyUpper, speed_walk * 2, degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                bob(thighR, speed_walk, degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                bob(thighL, speed_walk, degree_walk * 1.7F, false, limbSwing, limbSwingAmount);
                chain(TAIL, speed_walk, degree_walk * 0.25F, -2, limbSwing, limbSwingAmount, 1);
                chain(TAIL, speed_walk, degree_walk * 0.15F, 2, limbSwing, limbSwingAmount, 0);
                chain(NECK, speed_walk, degree_walk * 0.15F, 2, limbSwing, limbSwingAmount, 1);
                chain(NECK, speed_walk, degree_walk * 0.05F, -2, limbSwing, limbSwingAmount, 0);
                chain(TAIL, speed_idle, degree_idle * 0.25F, -2, ageInTicks, 1, 1);
                chain(TAIL, speed_idle, degree_idle * 0.15F, -2, ageInTicks, 1, 0);
                chain(NECK, speed_idle, degree_idle * -0.15F, -3, ageInTicks, 1, 0);
                walk(neck1, speed_idle, degree_idle * 0.05F, false, 0, 0, ageInTicks, 1);
            }
            bob(bodyUpper, speed_idle, degree_idle * 1.3F, false, ageInTicks, 1);
            bob(thighR, speed_idle, -degree_idle * 1.3F, false, ageInTicks, 1);
            bob(thighL, speed_idle, -degree_idle * 1.3F, false, ageInTicks, 1);
            bob(armR1, speed_idle, -degree_idle * 1.3F, false, ageInTicks, 1);
            bob(armL1, speed_idle, -degree_idle * 1.3F, false, ageInTicks, 1);
            faceTarget(NECK, netHeadYaw, headPitch, 4);
            // Ice and Fire shakes the neck chain while the breath is actually coming out.
            if (entity.isActuallyBreathingFire()) {
                chain(NECK, 0.7F, 0.1F, 2, ageInTicks, 1, 2);
                chain(NECK, 0.7F * 0.65F, 0.01F, 1, ageInTicks, 1, 1);
            }
        }
    }

    private void setRotationsLoop(InfectedDragonEntity entity, float limbSwingAmount, boolean walking, float[][] current, float[][] prev, float partialTick, float deltaTicks, int i) {
        ModelRenderer cube = parts[i];
        if (walking) {
            float prevX = prev[i][0];
            float prevY = prev[i][1];
            float prevZ = prev[i][2];
            float x = current[i][0];
            float y = current[i][1];
            float z = current[i][2];
            addToRotateAngle(cube, i, limbSwingAmount, prevX + deltaTicks * distance(prevX, x), prevY + deltaTicks * distance(prevY, y), prevZ + deltaTicks * distance(prevZ, z));
        }
        float airBlend = MathHelper.lerp(partialTick, entity.prevHoverProgress, entity.hoverProgress);
        if (airBlend > 0.0F) {
            if (!isPartEqual(i, FLYING[i])) {
                transitionTo(cube, i, FLYING[i], airBlend, 20);
            }
        }
        if (entity.sitProgress > 0.0F) {
            if (!entity.isPassenger()) {
                if (!isPartEqual(i, SITTING[i])) {
                    transitionTo(cube, i, SITTING[i], MathHelper.lerp(partialTick, entity.prevSitProgress, entity.sitProgress), 20);
                }
            }
        }
        // Mounted fire breath pose, same as Ice and Fire's DragonTabulaModelAnimator:
        // progress 0..5 blends into BLAST_CHARGE3 (head pulled back), then 5..10 into STREAM_BREATH
        // (neck thrown forward with the jaw wide open). On release only STREAM_BREATH plays back.
        if (entity.breathProgress > 0.0F) {
            float breathBlend = MathHelper.lerp(partialTick, entity.prevBreathProgress, entity.breathProgress);
            boolean charging = entity.prevBreathProgress <= entity.breathProgress;
            if (!isPartEqual(i, STREAM_BREATH[i])) {
                if (charging) {
                    transitionTo(cube, i, BLAST_CHARGE3[i], MathHelper.clamp(breathBlend, 0.0F, 5.0F), 5.0F);
                }
                transitionTo(cube, i, STREAM_BREATH[i], MathHelper.clamp(breathBlend - 5.0F, 0.0F, 5.0F), 5.0F);
            }
        }
        if (!walking) {
            float[] flightPart = FLYING[i];
            float prevX = prev[i][0];
            float prevY = prev[i][1];
            float prevZ = prev[i][2];
            float x = current[i][0];
            float y = current[i][1];
            float z = current[i][2];
            if (x != flightPart[0] || y != flightPart[1] || z != flightPart[2]) {
                setRotateAngle(cube, 1.0F, prevX + deltaTicks * distance(prevX, x), prevY + deltaTicks * distance(prevY, y), prevZ + deltaTicks * distance(prevZ, z));
            }
        }
    }

    private float distance(float from, float to) {
        return (float) Math.atan2(MathHelper.sin(to - from), MathHelper.cos(to - from));
    }

    private void addToRotateAngle(ModelRenderer cube, int i, float amount, float x, float y, float z) {
        float k = Math.min(amount * 2, 1);
        cube.xRot += k * distance(defaultRot[i][0], x);
        cube.yRot += k * distance(defaultRot[i][1], y);
        cube.zRot += k * distance(defaultRot[i][2], z);
    }

    private void setRotateAngle(ModelRenderer cube, float amount, float x, float y, float z) {
        cube.xRot += amount * distance(cube.xRot, x);
        cube.yRot += amount * distance(cube.yRot, y);
        cube.zRot += amount * distance(cube.zRot, z);
    }

    private boolean isPartEqual(int i, float[] pose) {
        return pose[0] == defaultRot[i][0] && pose[1] == defaultRot[i][1] && pose[2] == defaultRot[i][2];
    }

    private void transitionTo(ModelRenderer cube, int i, float[] to, float timer, float maxTime) {
        cube.xRot += (distance(cube.xRot, to[0]) / maxTime) * timer;
        cube.yRot += (distance(cube.yRot, to[1]) / maxTime) * timer;
        cube.zRot += (distance(cube.zRot, to[2]) / maxTime) * timer;
        cube.x += ((defaultPos[i][0] - cube.x) / maxTime) * timer;
        cube.y += ((defaultPos[i][1] - cube.y) / maxTime) * timer;
        cube.z += ((defaultPos[i][2] - cube.z) / maxTime) * timer;
    }

    private static void walk(ModelRenderer cube, float speed, float degree, boolean invert, float offset, float f5, float f6, float f7) {
        float rot = MathHelper.cos(f6 * speed + offset) * degree * f7 + f5 * f7;
        if (invert) {
            rot = -rot;
        }
        cube.xRot += rot;
    }

    private static void bob(ModelRenderer cube, float speed, float degree, boolean invert, float age, float amount) {
        float f = (float) (Math.sin((double) (age * speed)) * amount * degree - amount * degree);
        if (invert) {
            f = -(float) Math.abs(Math.sin((double) (age * speed)) * amount * degree);
        }
        cube.y += f;
    }

    private void chain(int[] chain, float speed, float degree, double offset, float age, float amount, int axis) {
        float off = (float) (offset * Math.PI / (2 * chain.length));
        for (int i = 0; i < chain.length; i++) {
            float rot = MathHelper.cos(age * speed + off * i) * amount * degree;
            ModelRenderer cube = parts[chain[i]];
            if (axis == 0) {
                cube.xRot += rot;
            } else if (axis == 1) {
                cube.yRot += rot;
            } else {
                cube.zRot += rot;
            }
        }
    }

    private void faceTarget(int[] chain, float yaw, float pitch, float maxAngle) {
        float f = maxAngle * chain.length;
        float yawAdd = yaw / 57.295776F / f;
        float pitchAdd = pitch / 57.295776F / f;
        for (int i = 0; i < chain.length; i++) {
            ModelRenderer cube = parts[chain[i]];
            cube.yRot += yawAdd;
            cube.xRot += pitchAdd;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        bodyUpper.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
