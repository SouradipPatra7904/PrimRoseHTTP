package com.primrose.httpserver.metrics;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import io.netty.util.CharsetUtil;

public class MetricsHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    // Metrics counters
    public static final AtomicLong totalRequests = new AtomicLong(0);
    public static final AtomicInteger activeConnections = new AtomicInteger(0);

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        activeConnections.incrementAndGet();  // Increment when connection opens
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        activeConnections.decrementAndGet();  // Decrement when connection closes
        super.channelInactive(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        totalRequests.incrementAndGet();  // Increment total requests

        String uri = request.uri();

        if (uri.equals("/metrics") || uri.equals("/metrics/")) {
            String content =
                "# HELP http_total_requests The total number of HTTP requests\n" +
                "# TYPE http_total_requests counter\n" +
                "http_total_requests " + totalRequests.get() + "\n\n" +
                "# HELP http_active_connections The current number of active connections\n" +
                "# TYPE http_active_connections gauge\n" +
                "http_active_connections " + activeConnections.get() + "\n";

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.OK,
                    Unpooled.copiedBuffer(content, CharsetUtil.UTF_8)
            );

            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
            response.headers().setInt(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());

            ctx.writeAndFlush(response);
        } else {
            ctx.fireChannelRead(request.retain());
        }
    }
}
