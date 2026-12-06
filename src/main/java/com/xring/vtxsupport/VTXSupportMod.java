package com.xring.vtxsupport;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class VTXSupportMod implements ModInitializer {
    public static final String MOD_ID = "vtxsupport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Map<String, Item> MONEY = new LinkedHashMap<>();
    public static BankCardItem BANK_CARD;
    public static Block ATM, CASH_REGISTER, RECEIPT_PRINTER, TICKET_MACHINE, TICKET_GATE_1, TICKET_GATE_2, TICKET_GATE_3;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static Item register(String name, Item item) {
        return net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, id(name), item);
    }

    private static Block block(String name, Block block) {
        Item blockItem = new net.minecraft.world.item.BlockItem(block, new Item.Properties());
        register(name, blockItem);
        return net.minecraft.core.Registry.register(BuiltInRegistries.BLOCK, id(name), block);
    }

    @Override
    public void onInitialize() {
        BANK_CARD = (BankCardItem) register("bank_card", new BankCardItem(new Item.Properties().stacksTo(1)));

        String[][] money = {
            {"coin_001", "0.01 元硬币"}, {"coin_002", "0.02 元银币"}, {"coin_005", "0.05 元硬币"},
            {"coin_01", "0.1 元硬币"}, {"coin_02", "0.2 元硬币"}, {"coin_05", "0.5 元硬币"},
            {"coin_1", "1 元硬币"}, {"bill_01", "0.1 元纸币"}, {"bill_02", "0.2 元纸币"},
            {"bill_05", "0.5 元纸币"}, {"bill_1", "1 元纸币"}, {"bill_2", "2 元纸币"},
            {"bill_5", "5 元纸币"}, {"bill_10", "10 元纸币"}, {"bill_20", "20 元纸币"},
            {"bill_50", "50 元纸币"}, {"bill_100", "100 元纸币"}
        };
        for (String[] entry : money) {
            MONEY.put(entry[0], register(entry[0], new Item(new Item.Properties())));
        }

        BlockBehaviour.Properties unbreakable = BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F);
        ATM = block("atm", new ServiceBlock(unbreakable, "ATM", "右键打开 ATM：注册银行卡、充值、提现、查看余额"));
        CASH_REGISTER = block("cash_register", new ServiceBlock(unbreakable, "收款机", "右键设置密码和商品；管理员可设置店名和金额"));
        RECEIPT_PRINTER = block("receipt_printer", new ServiceBlock(unbreakable, "小票机", "与收款机一起使用"));
        TICKET_MACHINE = block("ticket_machine", new ServiceBlock(unbreakable, "售票机", "管理员设置 8 位票 ID"));
        TICKET_GATE_1 = block("ticket_gate_1", new TicketGateBlock(unbreakable, 1, 1));
        TICKET_GATE_2 = block("ticket_gate_2", new TicketGateBlock(unbreakable, 2, 1));
        TICKET_GATE_3 = block("ticket_gate_3", new TicketGateBlock(unbreakable, 2, 2));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(BANK_CARD);
            MONEY.values().forEach(entries::accept);
            entries.accept(ATM);
            entries.accept(CASH_REGISTER);
            entries.accept(RECEIPT_PRINTER);
            entries.accept(TICKET_MACHINE);
            entries.accept(TICKET_GATE_1);
            entries.accept(TICKET_GATE_2);
            entries.accept(TICKET_GATE_3);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> BankCommands.register(dispatcher));
        LOGGER.info("VTX Support for Minecraft loaded");
    }
}
