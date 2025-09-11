package com.primrose.httpserver.handlers;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import java.nio.charset.StandardCharsets;

import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_LENGTH;
import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_TYPE;
import static io.netty.handler.codec.http.HttpResponseStatus.OK;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

/**
 * Handler for the root ("/") endpoint.
 *
 * <p>Serves a simple index page as plain HTML content.</p>
 */
public class HttpIndexHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        if ("/".equals(request.uri())) {
            String html = "<html><body><h1>Welcome to PrimRoseHTTP</h1></body></html>";

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HTTP_1_1,
                    OK,
                    Unpooled.copiedBuffer(html, StandardCharsets.UTF_8));

            response.headers().set(CONTENT_TYPE, "text/html; charset=UTF-8");
            response.headers().setInt(CONTENT_LENGTH, response.content().readableBytes());

            ctx.writeAndFlush(response);
        } else {
            ctx.fireChannelRead(request.retain()); // Pass to next handler
        }
    }
}
