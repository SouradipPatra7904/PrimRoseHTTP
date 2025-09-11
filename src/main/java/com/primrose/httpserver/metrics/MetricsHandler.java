package com.primrose.httpserver.metrics;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import java.util.concurrent.atomic.AtomicInteger;

import static io.netty.handler.codec.http.HttpResponseStatus.OK;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

/**
 * Handles metrics collection for the HTTP server.
 * Counts total requests and active connections.
 */
public class MetricsHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    private static final AtomicInteger totalRequests = new AtomicInteger();
    private static final AtomicInteger activeConnections = new AtomicInteger();

    // Getters for metrics
    public static int getTotalRequests() {
        return totalRequests.get();
    }

    public static int getActiveConnections() {
        return activeConnections.get();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        activeConnections.incrementAndGet();
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        activeConnections.decrementAndGet();
        super.channelInactive(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest msg) throws Exception {
        totalRequests.incrementAndGet();

        if ("/metrics".equals(msg.uri())) {
            String metrics = PrometheusExporter.exportMetrics(totalRequests.get(), activeConnections.get());
            FullHttpResponse response = new DefaultFullHttpResponse(
                    HTTP_1_1,
                    OK,
                    ctx.alloc().buffer().writeBytes(metrics.getBytes())
            );
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; version=0.0.4");
            ctx.writeAndFlush(response);
        } else {
            ctx.fireChannelRead(msg.retain());
        }
    }
}
