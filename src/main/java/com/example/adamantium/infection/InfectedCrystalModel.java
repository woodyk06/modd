package com.example.adamantium.infection;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Extra crystalline growths rendered over infected mobs to change their silhouette. */
public class InfectedCrystalModel extends EntityModel<Entity> {
    private final ModelRenderer crystals;

    public InfectedCrystalModel() {
        this.texWidth = 32;
        this.texHeight = 32;
        this.crystals = new ModelRenderer(this, 0, 0);
        // Growths on the back and shoulders (pixel model coordinates, z+ is the back).
        this.crystals.addBox(-6.0F, -4.0F, 2.0F, 2.0F, 6.0F, 3.0F, 0.0F, false);
        this.crystals.addBox(3.0F, -6.0F, 2.0F, 3.0F, 8.0F, 4.0F, 0.0F, false);
        this.crystals.addBox(-1.0F, -2.0F, 3.0F, 2.0F, 5.0F, 4.0F, 0.0F, false);
        this.crystals.addBox(-5.0F, -8.0F, 2.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
        this.crystals.addBox(1.0F, -9.0F, 2.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
        this.crystals.addBox(5.0F, -2.0F, 1.0F, 2.0F, 4.0F, 3.0F, 0.0F, false);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.crystals.render(stack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
