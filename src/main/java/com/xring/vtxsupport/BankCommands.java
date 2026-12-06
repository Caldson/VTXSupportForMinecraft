package com.xring.vtxsupport;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class BankCommands {
    private BankCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("bank")
            .then(Commands.literal("set")
                .then(Commands.argument("money", IntegerArgumentType.integer(0))
                    .executes(c -> set(c.getSource(), IntegerArgumentType.getInteger(c, "money")))))
            .then(Commands.literal("add")
                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                    .executes(c -> add(c.getSource(), IntegerArgumentType.getInteger(c, "amount")))))
            .then(Commands.literal("remove")
                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                    .executes(c -> remove(c.getSource(), IntegerArgumentType.getInteger(c, "amount")))))
            .then(Commands.literal("amount").executes(c -> amount(c.getSource())))
            .then(Commands.literal("new")
                .then(Commands.argument("password", StringArgumentType.word())
                    .then(Commands.argument("confirm_password", StringArgumentType.word())
                        .executes(c -> newCard(c.getSource(), StringArgumentType.getString(c, "password"), StringArgumentType.getString(c, "confirm_password"))))))
            .then(Commands.literal("del")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("card_password", StringArgumentType.word())
                        .then(Commands.argument("confirm_card_password", StringArgumentType.word())
                            .then(Commands.argument("sure", BoolArgumentType.bool())
                                .executes(c -> del(c.getSource(), StringArgumentType.getString(c, "card_id"), StringArgumentType.getString(c, "card_password"), StringArgumentType.getString(c, "confirm_card_password"), BoolArgumentType.getBool(c, "sure"))))))))
            .then(Commands.literal("transform")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("to_player", EntityArgument.player())
                        .then(Commands.argument("card_password", StringArgumentType.word())
                            .executes(c -> transform(c.getSource(), StringArgumentType.getString(c, "card_id"), EntityArgument.getPlayer(c, "to_player"), StringArgumentType.getString(c, "card_password")))))))
            .then(Commands.literal("charge")
                .then(Commands.argument("card_id", StringArgumentType.word())
                    .then(Commands.argument("vtx_account", StringArgumentType.word())
                        .then(Commands.argument("password", StringArgumentType.word())
                            .then(Commands.argument("amount", StringArgumentType.word())
                                .executes(c -> charge(c.getSource(), StringArgumentType.getString(c, "card_id"), StringArgumentType.getString(c, "vtx_account"), StringArgumentType.getString(c, "password"), StringArgumentType.getString(c, "amount"))))))))
        );
    }

    private static int set(CommandSourceStack s, int money) throws CommandSyntaxException {
        ItemStack card = held(s);
        if (!BankCardItem.isCard(card)) return fail(s, "请手持银行卡");
        BankCardItem.setBalanceCents(card, money * 100L);
        return ok(s, "卡余额已设置为 " + money + ".00 元");
    }
    private static int add(CommandSourceStack s, int amount) throws CommandSyntaxException {
        ItemStack card = held(s);
        if (!BankCardItem.isCard(card)) return fail(s, "请手持银行卡");
        BankCardItem.addCents(card, amount * 100L);
        return ok(s, "已添加 " + amount + ".00 元");
    }
    private static int remove(CommandSourceStack s, int amount) throws CommandSyntaxException {
        ItemStack card = held(s);
        if (!BankCardItem.isCard(card)) return fail(s, "请手持银行卡");
        if (BankCardItem.balanceCents(card) < amount * 100L) return fail(s, "卡余额不足");
        BankCardItem.addCents(card, -amount * 100L);
        return ok(s, "已减少 " + amount + ".00 元");
    }
    private static int amount(CommandSourceStack s) throws CommandSyntaxException {
        ItemStack card = held(s);
        if (!BankCardItem.isCard(card)) return fail(s, "请手持银行卡");
        return ok(s, "卡余额：" + String.format("%.2f", BankCardItem.balanceCents(card) / 100.0) + " 元");
    }
    private static int newCard(CommandSourceStack s, String pass, String confirm) throws CommandSyntaxException {
        if (!pass.equals(confirm)) return fail(s, "两次密码不一致");
        if (pass.length() < 4 || pass.length() > 32) return fail(s, "密码需要 4-32 位");
        ServerPlayer player = s.getPlayerOrException();
        ItemStack card = new ItemStack(VTXSupportMod.BANK_CARD);
        String id = BankCardItem.createCard(card, pass);
        player.getInventory().add(card);
        return ok(s, "新卡已创建：" + id);
    }
    private static int del(CommandSourceStack s, String id, String pass, String confirm, boolean sure) throws CommandSyntaxException {
        if (!pass.equals(confirm)) return fail(s, "两次卡密码不一致");
        if (!sure) return fail(s, "请把 sure 设为 true 确认删除");
        ServerPlayer player = s.getPlayerOrException();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(id) && BankCardItem.password(stack).equals(pass)) {
                player.getInventory().removeItem(i, 1);
                return ok(s, "已删除银行卡 " + id);
            }
        }
        return fail(s, "找不到卡号/密码匹配的银行卡");
    }
    private static int transform(CommandSourceStack s, String id, ServerPlayer to, String pass) throws CommandSyntaxException {
        ServerPlayer from = s.getPlayerOrException();
        for (int i = 0; i < from.getInventory().getContainerSize(); i++) {
            ItemStack stack = from.getInventory().getItem(i);
            if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(id) && BankCardItem.password(stack).equals(pass)) {
                from.getInventory().removeItem(i, 1);
                to.getInventory().add(stack.copy());
                return ok(s, "银行卡 " + id + " 已转让给 " + to.getName().getString());
            }
        }
        return fail(s, "找不到卡号/密码匹配的银行卡");
    }
    private static int charge(CommandSourceStack s, String cardId, String account, String password, String amount) throws CommandSyntaxException {
        ServerPlayer player = s.getPlayerOrException();
        ItemStack card = null;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (BankCardItem.isCard(stack) && BankCardItem.cardId(stack).equalsIgnoreCase(cardId)) { card = stack; break; }
        }
        if (card == null) return fail(s, "找不到银行卡 " + cardId);
        try {
            long cents = Math.round(Double.parseDouble(amount) * 100);
            if (cents <= 0) return fail(s, "金额必须大于 0");
            if (password.equals(BankCardItem.password(card))) {
                if (BankCardItem.balanceCents(card) < cents) return fail(s, "卡余额不足");
                VTXClient.credit(account, password, amount);
                BankCardItem.addCents(card, -cents);
                return ok(s, "已从卡提现 " + amount + " 元到 VTX 账户 " + account);
            }
            VTXClient.pay(account, password, amount, "Minecraft ATM 充值");
            BankCardItem.addCents(card, cents);
            return ok(s, "已从 VTX 账户充值 " + amount + " 元进卡");
        } catch (Exception e) {
            return fail(s, "VTX 请求失败：" + e.getMessage());
        }
    }

    private static ItemStack held(CommandSourceStack s) throws CommandSyntaxException { return s.getPlayerOrException().getMainHandItem(); }
    private static int ok(CommandSourceStack s, String text) { s.sendSuccess(() -> Component.literal(text), false); return 1; }
    private static int fail(CommandSourceStack s, String text) { s.sendFailure(Component.literal(text)); return 0; }
}
