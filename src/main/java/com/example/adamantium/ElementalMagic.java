package com.example.adamantium;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Additive elemental-magic module. Existing v2.9 registrations are left intact. */
@Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ElementalMagic {
    private ElementalMagic() {}
    public static Block MAGIC_ALTAR;
    public static Item FIRE_ARTIFACT, ICE_ARTIFACT, LIGHTNING_ARTIFACT, NATURE_ARTIFACT;
    public static Item FIRE_SHARD, ICE_SHARD, LIGHTNING_SHARD, NATURE_SHARD;
    public static Item ELEMENTAL_CORE, MAGIC_DUST, ANCIENT_RUNE, MAGIC_CRYSTAL;
    public static Item FIRE_HELMET, FIRE_CHESTPLATE, FIRE_LEGGINGS, FIRE_BOOTS;
    public static Item ICE_HELMET, ICE_CHESTPLATE, ICE_LEGGINGS, ICE_BOOTS;
    public static Item LIGHTNING_HELMET, LIGHTNING_CHESTPLATE, LIGHTNING_LEGGINGS, LIGHTNING_BOOTS;
    public static Item NATURE_HELMET, NATURE_CHESTPLATE, NATURE_LEGGINGS, NATURE_BOOTS;
    private static final ElementalArmorMaterial FIRE_ARMOR = new ElementalArmorMaterial("fire_armor", 28, new int[]{3, 6, 8, 3}, 18);
    private static final ElementalArmorMaterial ICE_ARMOR = new ElementalArmorMaterial("ice_armor", 28, new int[]{3, 6, 8, 3}, 18);
    private static final ElementalArmorMaterial LIGHTNING_ARMOR = new ElementalArmorMaterial("lightning_armor", 26, new int[]{3, 5, 7, 3}, 20);
    private static final ElementalArmorMaterial NATURE_ARMOR = new ElementalArmorMaterial("nature_armor", 30, new int[]{3, 6, 8, 3}, 16);
    private static Item armor(String name, ElementalArmorMaterial material, EquipmentSlotType slot) {
        Item i = new ArmorItem(material, slot, new Item.Properties().tab(AdamantiumMod.TAB));
        i.setRegistryName(AdamantiumMod.MOD_ID, name); return i;
    }

    private static Item item(String id) { Item i = new Item(new Item.Properties().tab(AdamantiumMod.TAB)); i.setRegistryName(id); return i; }
    private static BlockItem blockItem(String id, Block b) { BlockItem i = new BlockItem(b, new Item.Properties().tab(AdamantiumMod.TAB)); i.setRegistryName(id); return i; }

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e) {
        MAGIC_ALTAR = new Block(Block.Properties.of(Material.STONE).strength(5.0F, 8.0F).sound(SoundType.STONE).lightLevel(s -> 8));
        MAGIC_ALTAR.setRegistryName(AdamantiumMod.MOD_ID, "magic_altar");
        e.getRegistry().register(MAGIC_ALTAR);
    }
    @SubscribeEvent public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(
            blockItem("magic_altar", MAGIC_ALTAR),
            FIRE_ARTIFACT=item("fire_artifact"), ICE_ARTIFACT=item("ice_artifact"),
            LIGHTNING_ARTIFACT=item("lightning_artifact"), NATURE_ARTIFACT=item("nature_artifact"),
            FIRE_SHARD=item("fire_shard"), ICE_SHARD=item("ice_shard"),
            LIGHTNING_SHARD=item("lightning_shard"), NATURE_SHARD=item("nature_shard"),
            ELEMENTAL_CORE=item("elemental_core"), MAGIC_DUST=item("magic_dust"),
            ANCIENT_RUNE=item("ancient_rune"), MAGIC_CRYSTAL=item("magic_crystal"),
            FIRE_HELMET=armor("fire_helmet", FIRE_ARMOR, EquipmentSlotType.HEAD), FIRE_CHESTPLATE=armor("fire_chestplate", FIRE_ARMOR, EquipmentSlotType.CHEST), FIRE_LEGGINGS=armor("fire_leggings", FIRE_ARMOR, EquipmentSlotType.LEGS), FIRE_BOOTS=armor("fire_boots", FIRE_ARMOR, EquipmentSlotType.FEET),
            ICE_HELMET=armor("ice_helmet", ICE_ARMOR, EquipmentSlotType.HEAD), ICE_CHESTPLATE=armor("ice_chestplate", ICE_ARMOR, EquipmentSlotType.CHEST), ICE_LEGGINGS=armor("ice_leggings", ICE_ARMOR, EquipmentSlotType.LEGS), ICE_BOOTS=armor("ice_boots", ICE_ARMOR, EquipmentSlotType.FEET),
            LIGHTNING_HELMET=armor("lightning_helmet", LIGHTNING_ARMOR, EquipmentSlotType.HEAD), LIGHTNING_CHESTPLATE=armor("lightning_chestplate", LIGHTNING_ARMOR, EquipmentSlotType.CHEST), LIGHTNING_LEGGINGS=armor("lightning_leggings", LIGHTNING_ARMOR, EquipmentSlotType.LEGS), LIGHTNING_BOOTS=armor("lightning_boots", LIGHTNING_ARMOR, EquipmentSlotType.FEET),
            NATURE_HELMET=armor("nature_helmet", NATURE_ARMOR, EquipmentSlotType.HEAD), NATURE_CHESTPLATE=armor("nature_chestplate", NATURE_ARMOR, EquipmentSlotType.CHEST), NATURE_LEGGINGS=armor("nature_leggings", NATURE_ARMOR, EquipmentSlotType.LEGS), NATURE_BOOTS=armor("nature_boots", NATURE_ARMOR, EquipmentSlotType.FEET)
        );
    }

    @Mod.EventBusSubscriber(modid = AdamantiumMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent public static void armorBonus(LivingEvent.LivingUpdateEvent event) {
            LivingEntity entity = event.getEntityLiving();
            if (!(entity instanceof PlayerEntity) || entity.level.isClientSide || entity.tickCount % 40 != 0) return;
            PlayerEntity p = (PlayerEntity) entity;
            if (fullSet(p, FIRE_HELMET, FIRE_CHESTPLATE, FIRE_LEGGINGS, FIRE_BOOTS)) p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 80, 0, true, false));
            if (fullSet(p, ICE_HELMET, ICE_CHESTPLATE, ICE_LEGGINGS, ICE_BOOTS)) p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 80, 0, true, false));
            if (fullSet(p, LIGHTNING_HELMET, LIGHTNING_CHESTPLATE, LIGHTNING_LEGGINGS, LIGHTNING_BOOTS)) p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 80, 0, true, false));
            if (fullSet(p, NATURE_HELMET, NATURE_CHESTPLATE, NATURE_LEGGINGS, NATURE_BOOTS)) p.addEffect(new EffectInstance(Effects.REGENERATION, 80, 0, true, false));
        }
        private static boolean fullSet(PlayerEntity p, Item h, Item c, Item l, Item b) {
            return p.getItemBySlot(EquipmentSlotType.HEAD).getItem() == h && p.getItemBySlot(EquipmentSlotType.CHEST).getItem() == c && p.getItemBySlot(EquipmentSlotType.LEGS).getItem() == l && p.getItemBySlot(EquipmentSlotType.FEET).getItem() == b;
        }
        private static final String ROOT = "AdamantiumElementalMagic";
        @SubscribeEvent public static void cast(PlayerInteractEvent.RightClickItem event) {
            PlayerEntity p = event.getPlayer();
            Item held = event.getItemStack().getItem();
            int element = held == FIRE_ARTIFACT ? 0 : held == ICE_ARTIFACT ? 1 : held == LIGHTNING_ARTIFACT ? 2 : held == NATURE_ARTIFACT ? 3 : -1;
            if (element < 0 || p.level.isClientSide) return;
            event.setCancellationResult(ActionResult.success(event.getWorld().isClientSide));
            event.setCanceled(true);
            net.minecraft.nbt.CompoundNBT root = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
            net.minecraft.nbt.CompoundNBT data = root.getCompound(ROOT);
            String key = "element_" + element;
            net.minecraft.nbt.CompoundNBT state = data.getCompound(key);
            if (p.isCrouching()) {
                int selected = (state.getInt("Selected") + 1) % 4;
                state.putInt("Selected", selected); data.put(key, state); root.put(ROOT, data); p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, root);
                p.displayClientMessage(new StringTextComponent("§bСпособность " + (selected + 1) + "/4 выбрана"), true);
                return;
            }
            long now = p.level.getGameTime();
            long ready = state.getLong("ReadyAt");
            if (now < ready) {
                p.displayClientMessage(new StringTextComponent("§cПерезарядка: " + ((ready-now+19)/20) + " сек."), true); return;
            }
            int ability = state.getInt("Selected");
            int[] cooldown = {200, 500, 900, 1200};
            castAbility(p, element, ability);
            state.putLong("ReadyAt", now + cooldown[ability]);
            int xp = state.getInt("XP") + 10;
            state.putInt("XP", xp);
            int level = xp >= 1000 ? 5 : xp >= 500 ? 4 : xp >= 250 ? 3 : xp >= 100 ? 2 : 1;
            state.putInt("Level", level);
            data.put(key, state); root.put(ROOT, data); p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, root);
        }
        private static void castAbility(PlayerEntity p, int element, int ability) {
            World w = p.level;
            AxisAlignedBB area = p.getBoundingBox().inflate(ability == 3 ? 6.0D : 4.0D);
            List<LivingEntity> targets = w.getEntitiesOfClass(LivingEntity.class, area, e -> e != p && e.isAlive() && p.canSee(e));
            for (LivingEntity target : targets) {
                if (element == 0) {
                    if (ability == 0 || ability == 3) { target.hurt(net.minecraft.util.DamageSource.playerAttack(p), ability == 3 ? 7.0F : 4.0F); target.setSecondsOnFire(ability == 3 ? 5 : 3); }
                    else if (ability == 1) p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 160, 0));
                    else target.setSecondsOnFire(4);
                } else if (element == 1) {
                    if (ability == 0 || ability == 3) target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, ability == 3 ? 2 : 1));
                    else if (ability == 1) p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 160, 0));
                    else target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 0));
                } else if (element == 2) {
                    if (ability == 0 || ability == 3) target.hurt(net.minecraft.util.DamageSource.LIGHTNING_BOLT, ability == 3 ? 8.0F : 5.0F);
                    else if (ability == 1) p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 160, 1));
                    else { p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 60, 2)); }
                } else {
                    if (ability == 0 || ability == 3) target.addEffect(new EffectInstance(Effects.POISON, 80, 0));
                    else if (ability == 1) p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 160, 0));
                    else p.addEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
                }
            }
            if (element == 3 && ability == 0) p.addEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
            if (element == 3 && ability == 2) p.addEffect(new EffectInstance(Effects.SATURATION, 40, 0));
            if (element == 0 && ability == 1) p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 160, 0));
            if (element == 1 && ability == 1) p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 160, 0));
            p.level.playSound(null, p.blockPosition(), net.minecraft.util.SoundEvents.EVOKER_CAST_SPELL, net.minecraft.util.SoundCategory.PLAYERS, 0.8F, 0.8F + p.level.random.nextFloat()*0.4F);
            p.displayClientMessage(new StringTextComponent("§dСтихийная способность активирована"), true);
        }
    }
}
