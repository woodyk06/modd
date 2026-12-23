package com.example.adamantium;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** The guide book. Add new pages here with every update. */
public class GuideBook {
    private static final String MARK = "AdamantiumGuide";
    private static final String[] PAGES = {
            "АДАМАНТИЙ\nКнига-гайд\n\n1. Руда\n2. Снаряжение\n3. Верстак 6×6\n4. Прокачка\n5. Ускорители\n6. Демон тьмы",
            "РУДА\n\nИщите под землёй ниже высоты 16. Нужна железная кирка или лучше.\n\nПереплавьте руду в печи и получите слиток.",
            "СНАРЯЖЕНИЕ\n\nИнструменты и броня крафтятся из слитков по обычным ванильным схемам.\n\nРецепты видны в книге рецептов.",
            "ВЕРСТАК 6×6\n\nНа обычном верстаке: в центре верстак, вокруг 8 слитков.\n\nКнопка «Книга» внутри покажет все схемы.",
            "ПРОКАЧКА\n\nУсиленные инструменты делаются из обычных в верстаке 6×6.\n\nКрафт идёт 5 минут. Окно можно закрыть.",
            "УСКОРИТЕЛИ\n\nКамень в центре и 8 слитков.\n\nСтавьте вплотную к верстаку, не больше 4.\n\nС четырьмя крафт идёт 1 минуту.",
            "ДЕМОН ТЬМЫ\n\nБезликая фигура, что поднимается из-под земли.\n\nПока он встаёт, ранить его нельзя.\n\nС него падает безликий камень.",
            "УСИЛЕННАЯ БРОНЯ\n\nВерстак 6×6: старая часть брони и слитки.\n\nЗащита 23, крепче обычной, гасит ещё до 8% урона.",
            "ДВЕ СУДЬБЫ\n\nУсиленная вещь → Совершенная → Совершенная II → Абсолютная.\n\nСтихийный путь появится позже.",
            "МАТЕРИАЛЫ\n\nЧистый адамантий: добыча с големов и стражей, сундуки хранилищ или плавильня. Остальное в верстаке 6×6.",
            "СЛИТКИ\n\nСовершенный: слитки, чистый адамантий, кристалл и ядро.\n\nОчищенный и абсолютный делаются из предыдущих.",
            "МЕЧ И ИНСТРУМЕНТЫ\n\nI: урон 16, скорость 14\nII: урон 18, скорость 15\nIII: урон 20, скорость 16",
            "БРОНЯ\n\nЗащита 32 / 36 / 40.\n\nПолный комплект гасит до 20 / 25 / 30% урона и часто отражает вредные эффекты.",
            "СЛОЖНОЕ\n\nДля абсолютного пути нужны звезда Незера и незеритовый лом.\n\nКрафт абсолютной вещи идёт 20 минут.",
            "ГОЛЕМЫ\n\nХранилища лежат глубоко под землёй.\n\nГолем всегда даёт 3–8 чистого адамантия, стражи — иногда.",
            "ПЛАВИЛЬНЯ\n\nПечь в центре и 8 слитков.\n\n3 слитка → 1 чистый адамантий за минуту. Ускорители работают и здесь.",
            "ПУТЬ МЕЧА\n\nКнопка с мечом возле инвентаря.\n\nУбивайте мобов любым адамантиевым мечом и открывайте стадии."
    };

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(GuideBook::onLogin);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        PlayerEntity player = event.getPlayer();

        // books the player already has get the newest text
        IInventory inventory = player.inventory;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() == Items.WRITTEN_BOOK && stack.hasTag() && stack.getTag().getBoolean(MARK)) {
                write(stack);
            }
        }

        CompoundNBT data = player.getPersistentData();
        CompoundNBT saved = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (saved.getBoolean(MARK)) return;
        saved.putBoolean(MARK, true);
        data.put(PlayerEntity.PERSISTED_NBT_TAG, saved);

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        write(book);
        if (player.getMainHandItem().isEmpty()) {
            player.setItemInHand(Hand.MAIN_HAND, book);
        } else if (!player.inventory.add(book)) {
            player.drop(book, false);
        }
    }

    private static void write(ItemStack book) {
        CompoundNBT tag = book.getOrCreateTag();
        ListNBT pages = new ListNBT();
        for (String page : PAGES) {
            pages.add(StringNBT.valueOf(ITextComponent.Serializer.toJson(new StringTextComponent(page))));
        }
        tag.put("pages", pages);
        tag.putString("title", "Гайд по адамантию");
        tag.putString("author", "Adamantium");
        tag.putBoolean(MARK, true);
    }
}
