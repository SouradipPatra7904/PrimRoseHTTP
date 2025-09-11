package com.primrose.httpserver.metrics;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import static io.netty.handler.codec.http.HttpResponseStatus.OK;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

import java.nio.file.Files;
import java.nio.file.Paths;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * Serves a simple HTML dashboard for metrics visualization.
 */
public class MetricsDashboardHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest msg) throws Exception {
        if ("/metrics-dashboard".equals(msg.uri())) {

            byte[] content = Files.readAllBytes(Paths.get("src/main/resources/static/metrics-dashboard.html"));
            ByteBuf buffer = Unpooled.wrappedBuffer(content);

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HTTP_1_1,
                    OK,
                    buffer
                    //ctx.alloc().buffer().writeBytes(html.getBytes())
            );
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");

            ctx.writeAndFlush(response);
        } else {
            ctx.fireChannelRead(msg.retain());
        }
    }

    }


    