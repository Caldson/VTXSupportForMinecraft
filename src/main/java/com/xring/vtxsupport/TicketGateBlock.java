package com.xring.vtxsupport;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class TicketGateBlock extends Block {
    private final int width, depth;
    public TicketGateBlock(Properties properties, int width, int depth) { super(properties); this.width = width; this.depth = depth; }
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) player.sendSystemMessage(Component.literal("票安检门 " + width + "x" + depth + "：手持有效票右键可通过。"));
        return InteractionResult.SUCCESS;
    }
    public int width() { return width; }
    public int depth() { return depth; }
}
