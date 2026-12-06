package com.xring.vtxsupport;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class BankCardItem extends Item {
    public BankCardItem(Properties properties) { super(properties); }

    private static CompoundTag tag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }
    private static void save(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    public static boolean isCard(ItemStack stack) { return stack.getItem() instanceof BankCardItem && !tag(stack).getStringOr("card_id", "").isEmpty(); }
    public static String cardId(ItemStack stack) { return tag(stack).getStringOr("card_id", ""); }
    public static String password(ItemStack stack) { return tag(stack).getStringOr("password", "000000"); }
    public static long balanceCents(ItemStack stack) { return tag(stack).getLongOr("balance", 0L); }
    public static void setBalanceCents(ItemStack stack, long cents) { CompoundTag t = tag(stack); t.putLong("balance", Math.max(0L, cents)); save(stack, t); }
    public static void addCents(ItemStack stack, long cents) { setBalanceCents(stack, balanceCents(stack) + cents); }
    public static String createCard(ItemStack stack, String password) {
        CompoundTag t = tag(stack);
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        t.putString("card_id", id);
        t.putString("password", password == null || password.isBlank() ? "000000" : password);
        t.putLong("balance", 0L);
        save(stack, t);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("银行卡 " + id).withStyle(ChatFormatting.GOLD));
        return id;
    }
    public static void clear(ItemStack stack) {
        CompoundTag t = tag(stack);
        t.remove("card_id"); t.remove("password"); t.remove("balance");
        save(stack, t);
        stack.remove(DataComponents.CUSTOM_NAME);
    }
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (!isCard(stack)) {
                player.sendSystemMessage(Component.literal("这张卡还没有注册。请用 /bank new <密码> <确认密码> 注册。"));
            } else {
                player.sendSystemMessage(Component.literal("银行卡 " + cardId(stack) + " · 余额 " + String.format("%.2f", balanceCents(stack) / 100.0) + " 元").withStyle(ChatFormatting.GOLD));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
