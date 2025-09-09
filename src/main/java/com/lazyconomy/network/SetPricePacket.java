package com.lazyconomy.network;

import com.lazyconomy.LazyConomy;
import com.lazyconomy.block.ShopChestBlockEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record SetPricePacket(BlockPos pos, int slot, int price) implements CustomPayload {
    
    public static final Id<SetPricePacket> ID = new Id<>(LazyConomy.id("set_price"));
    
    public static final PacketCodec<PacketByteBuf, SetPricePacket> CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeBlockPos(value.pos());
            buf.writeInt(value.slot());
            buf.writeInt(value.price());
        },
        buf -> new SetPricePacket(buf.readBlockPos(), buf.readInt(), buf.readInt())
    );
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
    
    public void handle(ServerPlayerEntity player) {
        // Validate that the player is the owner of the shop
        if (player.getWorld().getBlockEntity(pos) instanceof ShopChestBlockEntity shopChest) {
            if (shopChest.isOwner(player.getUuid())) {
                shopChest.setShopPrice(price);
                shopChest.markDirty();
            }
        }
    }
}
