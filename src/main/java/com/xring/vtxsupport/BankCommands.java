package com.xring.vtxsupport;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

public final class BankCommands {
    private BankCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bank")
            .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                .then(Commands.argument("money", IntegerArgumentType.integer(0)).executes(ctx -> {
                    ItemStack card = held(ctx.getSource().getPlayerOrException());
                    if (!BankCardItem.isCard(card)) return fail(ctx.getSource(), "请手持银行卡");
                    BankCardItem.setBalanceCents(card, IntegerArgumentType.getInteger(ctx, "money") * 100L);
                    return ok(ctx.getSource(), "卡余额已设置为 " + IntegerArgumentType.getInteger(ctx, "money") + ".00 元");
                })))
            .then(Commands.literal("add").requires(s -> s.hasPermission(2))
                .then(Commands.argument("amount", IntegerArgumentType.integer(0)).executes(ctx -> {
                    ItemStack card = held(ctx.getSource().getPlayerOrException());
                    if (!BankCardItem.isCard(card)) return fail(ctx.getSource(), "请手持银行卡");
                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                    BankCardItem.addCents(card, amount * 100L);
                    return ok(ctx.getSource(), "已添加 " + amount + ".00 元");
                })))
            .then(Commands.literal("remove").requires(s -> s.hasPermission(2))
                .then(Commands.argument("amount", IntegerArgumentType.integer(0)).executes(ctx -> {
                    ItemStack card = held(ctx.getSource().getPlayerOrException());
                    if (!BankCardItem.isCard(card)) return fail(ctx.getSource(), "请手持银行卡");
                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                    long cents = BankCardItem.balanceCents(card);
                    if (cents < amount * 100L) return fail(ctx.getSource(), "卡余额不足");
                    BankCardItem.setBalanceCents(card, cents - amount * 100L);
                    return ok(ctx.getSource(), "已减少 " + amount + ".00 元");
                })))
            .then(Commands.literal("amount").executes(ctx -> {
                ItemStack card = held(ctx.getSource().getPlayerOrException());
                if (!BankCardItem.isCard(card)) return fail(ctx.getSource(), "请手持银行卡");
                return ok(ctx.getSource(), "卡余额：" + String.format("%.2f", BankCardItem.balanceCents(card) / 100.0) + " 元");
            }))
            .then(Commands.literal("new")
                .then(Commands.argument("password", StringArgumentType.word())
                    .then(Commands.argument("confirm_password", StringArgumentType.word()).executes(ctx -> {
                        String pass = StringArgumentType.getString(ctx, "password");
                        String confirm = StringArgumentType.getString(ctx, "confirm_password");
                        if (!pass.equals(confirm)) return fail(ctx.getSource(), "两次密码不一致");
                        if (pass.length() < 4 || pass.length() > 32) return fail(ctx.getSource(), "密码需要 4-32 位");
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        ItemStack card = new ItemStack(VTXSupportMod.BANK_CARD);
                        String id = BankCardItem.createCard(card, pass);
                        player.getInventory().add(card);
                        return ok(ctx.getSource(), "新卡已创建：" + id + "，默认密码已设置");
                    }))))
            .then(Commands.literal("del")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("card_password", StringArgumentType.word())
                        .then(Commands.argument("confirm_card_password", StringArgumentType.word())
                            .then(Commands.argument("sure", BoolArgumentType.bool()).executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String id = StringArgumentType.getString(ctx, "card_id");
                                String pass = StringArgumentType.getString(ctx, "card_password");
                                String confirm = StringArgumentType.getString(ctx, "confirm_card_password");
                                if (!pass.equals(confirm)) return fail(ctx.getSource(), "两次卡密码不一致");
                                if (!BoolArgumentType.getBool(ctx, "sure")) return fail(ctx.getSource(), "请把 sure 设为 true 确认删除");
                                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                                    ItemStack stack = player.getInventory().getItem(i);
                                    if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(id) && BankCardItem.password(stack).equals(pass)) {
                                        player.getInventory().removeItem(i, 1);
                                        return ok(ctx.getSource(), "已删除银行卡 " + id + "，卡内余额已丢失");
                                    }
                                }
                                return fail(ctx.getSource(), "找不到卡号/密码匹配的银行卡");
                            }))))))
            .then(Commands.literal("transform")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("to_player", EntityArgument.player())
                        .then(Commands.argument("card_password", StringArgumentType.word()).executes(ctx -> {
                            ServerPlayer from = ctx.getSource().getPlayerOrException();
                            ServerPlayer to = EntityArgument.getPlayer(ctx, "to_player");
                            String id = StringArgumentType.getString(ctx, "card_id");
                            String pass = StringArgumentType.getString(ctx, "card_password");
                            for (int i = 0; i < from.getInventory().getContainerSize(); i++) {
                                ItemStack stack = from.getInventory().getItem(i);
                                if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(id) && BankCardItem.password(stack).equals(pass)) {
                                    from.getInventory().removeItem(i, 1);
                                    to.getInventory().add(stack.copy());
                                    return ok(ctx.getSource(), "银行卡 " + id + " 已转让给 " + to.getName().getString());
                                }
                            }
                            return fail(ctx.getSource(), "找不到卡号/密码匹配的银行卡");
                        })))))
            .then(Commands.literal("charge")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("vtx_account", StringArgumentType.word())
                        .then(Commands.argument("password", StringArgumentType.word())
                            .then(Commands.argument("amount", StringArgumentType.word()).executes(ctx -> {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                String cardId = StringArgumentType.getString(ctx, "card_id");
                                String account = StringArgumentType.getString(ctx, "vtx_account");
                                String password = StringArgumentType.getString(ctx, "password");
                                String amount = StringArgumentType.getString(ctx, "amount");
                                ItemStack card = findCard(player, cardId);
                                if (card == null) return fail(ctx.getSource(), "找不到银行卡 " + cardId);
                                try {
                                    if (password.equals(BankCardItem.password(card))) {
                                        VTXClient.credit(account, amount);
                                        long cents = Math.round(Double.parseDouble(amount) * 100);
                                        if (BankCardItem.balanceCents(card) < cents) return fail(ctx.getSource(), "卡余额不足");
                                        BankCardItem.addCents(card, -cents);
                                        return ok(ctx.getSource(), "已从卡提现 " + amount + " 元到 VTX 账户 " + account);
                                    }
                                    VTXClient.pay(account, password, amount, "Minecraft ATM 充值");
                                    BankCardItem.addCents(card, Math.round(Double.parseDouble(amount) * 100));
                                    return ok(ctx.getSource(), "已从 VTX 账户充值 " + amount + " 元进卡");
                                } catch (Exception e) {
                                    return fail(ctx.getSource(), "VTX 请求失败：" + e.getMessage());
                                }
                            }))))));
    }

    private static ItemStack held(ServerPlayer player) { return player.getMainHandItem(); }
    private static ItemStack findCard(ServerPlayer player, String id) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(id)) return stack;
        }
        return null;
    }
    private static int ok(CommandSourceStack source, String text) { source.sendSuccess(() -> Component.literal(text), false); return 1; }
    private static int fail(CommandSourceStack source, String text) { source.sendFailure(Component.literal(text)); return 0; }
}
