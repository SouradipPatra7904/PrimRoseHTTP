package com.primrose.httpserver.handlers;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_LENGTH;
import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_TYPE;
import static io.netty.handler.codec.http.HttpResponseStatus.NOT_FOUND;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

/**
 * Handles 404 Not Found responses by serving a static 404.html page if available.
 */
public class HttpNotFoundHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    private static final String STATIC_DIR = "src/main/resources/static";

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) throws Exception {
        byte[] fileBytes = load404Page();
        ByteBuf content = Unpooled.wrappedBuffer(fileBytes);

        FullHttpResponse response = new DefaultFullHttpResponse(
                HTTP_1_1,
                NOT_FOUND,
                content
        );
        response.headers().set(CONTENT_TYPE, "text/html; charset=UTF-8");
        response.headers().set(CONTENT_LENGTH, content.readableBytes());

        ctx.writeAndFlush(response);
    }

    private byte[] load404Page() {
        try {
            return Files.readAllBytes(Paths.get(STATIC_DIR, "404.html"));
        } catch (IOException e) {
            // fallback if no custom 404.html exists
            return "<html><body><h1>404 - Page Not Found</h1></body></html>".getBytes();
        }
    }
}
