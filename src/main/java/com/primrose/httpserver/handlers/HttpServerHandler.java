package com.primrose.httpserver.handlers;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpRequest;

/**
 * Pass-through HTTP server handler.
 *
 * <p>This handler no longer dispatches URIs manually. Requests are
 * forwarded to the next handlers in the pipeline (Index, HelloWorld, NotFound).</p>
 *
 * <p>You can use this handler to log requests, monitor metrics, or add
 * global exception handling.</p>
 */
public class HttpServerHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        // Simply pass the request to the next handler in the pipeline
        ctx.fireChannelRead(request.retain());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        // Global exception logging
        cause.printStackTrace();
        ctx.close();
    }
}
