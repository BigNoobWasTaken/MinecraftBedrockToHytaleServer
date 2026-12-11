package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageCodec;
import org.cloudburstmc.protocol.bedrock.netty.BedrockBatchWrapper;

import java.util.List;

public class NetherNetFrameCodec extends ByteToMessageCodec<BedrockBatchWrapper> {
    public static final String NAME = "nethernet-frame-codec";
    //public static final NetherNetFrameCodec INSTANCE = new NetherNetFrameCodec();

    @Override
    protected void encode(ChannelHandlerContext ctx, BedrockBatchWrapper msg, ByteBuf out) throws Exception {
        if (msg.getCompressed() == null) {
            throw new IllegalStateException("Bedrock batch was not compressed");
        }
        // Slice so the channel, which fragments by absolute index, always sees a reader index of 0
        out.writeBytes(msg.getCompressed().retainedSlice());
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        if (!msg.isReadable()) {
            return;
        }
        out.add(BedrockBatchWrapper.newInstance(msg.readRetainedSlice(msg.readableBytes()), null));
    }
}
