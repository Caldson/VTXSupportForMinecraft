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
        if (!level.isClientSide()) {
            var stack = player.getMainHandItem();
            if (stack.getItem() instanceof TicketItem && !TicketItem.ticketId(stack).isEmpty()) {
                stack.shrink(1);
                player.sendSystemMessage(Component.literal("票有效，安检门已打开。"));
            } else {
                player.sendSystemMessage(Component.literal("手中没有有效车票，安检门不打开。"));
            }
        }
        return InteractionResult.SUCCESS;
    }
    public int width() { return width; }
    public int depth() { return depth; }
}
