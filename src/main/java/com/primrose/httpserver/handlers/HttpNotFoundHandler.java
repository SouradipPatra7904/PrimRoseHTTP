package com.primrose.httpserver.handlers;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import java.nio.charset.StandardCharsets;

import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_LENGTH;
import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_TYPE;
import static io.netty.handler.codec.http.HttpResponseStatus.NOT_FOUND;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

/**
 * Handler for unmatched endpoints.
 *
 * <p>Returns a 404 Not Found response with a simple error page.</p>
 */
public class HttpNotFoundHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        String html = "<html><body><h1>404 - Page Not Found</h1></body></html>";

        FullHttpResponse response = new DefaultFullHttpResponse(
                HTTP_1_1,
                NOT_FOUND,
                Unpooled.copiedBuffer(html, StandardCharsets.UTF_8));

        response.headers().set(CONTENT_TYPE, "text/html; charset=UTF-8");
        response.headers().setInt(CONTENT_LENGTH, response.content().readableBytes());

        ctx.writeAndFlush(response);
    }
}
