package com.xring.vtxsupport;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ServiceBlock extends Block {
    private final String title;
    private final String hint;
    public ServiceBlock(Properties properties, String title, String hint) { super(properties); this.title = title; this.hint = hint; }
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendSystemMessage(Component.literal(title + "：" + hint));
        return InteractionResult.SUCCESS;
    }
}
