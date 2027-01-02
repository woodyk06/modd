package com.example.adamantium.path;

import com.example.adamantium.AdamantiumMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Glowing white particles of the storm: small stars and tall crystal shards. */
public class StormParticle extends SpriteTexturedParticle {
    private final IAnimatedSprite sprites;
    private final float startSize;

    private StormParticle(ClientWorld world, double x, double y, double z, double dx, double dy, double dz,
                          IAnimatedSprite sprites, float size, int life) {
        super(world, x, y, z);
        this.sprites = sprites;
        xd = dx;
        yd = dy;
        zd = dz;
        startSize = size * (0.75F + random.nextFloat() * 0.5F);
        quadSize = startSize;
        lifetime = life + random.nextInt(6);
        hasPhysics = false;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        xd *= 0.92D;
        yd *= 0.92D;
        zd *= 0.92D;
        if (!removed) {
            setSpriteFromAge(sprites);
            float left = 1.0F - (float) age / lifetime;
            quadSize = startSize * (0.35F + 0.65F * left);
            alpha = Math.min(1.0F, left * 1.8F);
        }
    }

    @Override
    public int getLightColor(float partialTicks) {
        return 0xF000F0; // full bright
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    private static IParticleFactory<BasicParticleType> factory(IAnimatedSprite sprites, float size, int life) {
        return new IParticleFactory<BasicParticleType>() {
            @Override
            public Particle createParticle(BasicParticleType type, ClientWorld world, double x, double y, double z,
                                           double dx, double dy, double dz) {
                return new StormParticle(world, x, y, z, dx, dy, dz, sprites, size, life);
            }
        };
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Factories {
        @SubscribeEvent
        public static void onRegister(ParticleFactoryRegisterEvent event) {
            Minecraft.getInstance().particleEngine.register(SwordStorm.SPARK.get(), sprites -> factory(sprites, 0.17F, 14));
            Minecraft.getInstance().particleEngine.register(ArcherPath.TRAIL.get(), sprites -> factory(sprites, 0.09F, 7));
            Minecraft.getInstance().particleEngine.register(ArcherPath.DARK_TRAIL.get(), sprites -> factory(sprites, 0.11F, 9));
            Minecraft.getInstance().particleEngine.register(SwordStorm.SHARD.get(), sprites -> factory(sprites, 0.45F, 9));
        }
    }
}
