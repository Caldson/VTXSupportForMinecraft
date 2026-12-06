package com.xring.vtxsupport;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class TicketItem extends Item {
    public TicketItem(Properties properties) { super(properties); }
    public static String ticketId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getStringOr("ticket_id", "");
    }
    public static void setTicketId(ItemStack stack, String id) {
        CompoundTag tag = new CompoundTag();
        tag.putString("ticket_id", id);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("车票 " + id).withStyle(ChatFormatting.AQUA));
    }
}
