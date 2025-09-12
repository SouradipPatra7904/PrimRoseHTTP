package com.primrose.httpserver.handlers;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Serves static files directly from resources/static directory.
 *
 * <p>Example mappings:
 *   /              -> static/index.html
 *   /about         -> static/about.html
 *   /about.html    -> static/about.html
 *   /assets/img.png -> static/assets/img.png
 * </p>
 */
public class StaticFileHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        String uri = sanitizeUri(request.uri());

        // Default to index.html
        if ("/".equals(uri)) {
            uri = "/index.html";
        }
        // Auto-append .html if no extension given
        else if (!uri.contains(".") && !uri.endsWith("/")) {
            uri = uri + ".html";
        }

        String resourcePath = "/static" + uri;

        try (InputStream stream = getClass().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                ctx.fireChannelRead(request.retain()); // let next handler handle 404
                return;
            }

            byte[] content = stream.readAllBytes();
            String contentType = guessContentType(uri);

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.OK,
                    Unpooled.wrappedBuffer(content)
            );

            response.headers().set(HttpHeaderNames.CONTENT_TYPE, contentType);
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, content.length);

            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        } catch (Exception e) {
            FullHttpResponse error = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.INTERNAL_SERVER_ERROR,
                    Unpooled.copiedBuffer("500 - Internal Server Error", StandardCharsets.UTF_8)
            );
            ctx.writeAndFlush(error).addListener(ChannelFutureListener.CLOSE);
        }
    }

    /**
     * Prevent directory traversal attacks (e.g. /../../etc/passwd).
     */
    private String sanitizeUri(String uri) {
        uri = uri.split("\\?")[0]; // remove query params
        uri = uri.replace("..", ""); // block path traversal
        return uri;
    }

    private String guessContentType(String uri) {
        if (uri.endsWith(".html")) return "text/html; charset=UTF-8";
        if (uri.endsWith(".css")) return "text/css; charset=UTF-8";
        if (uri.endsWith(".js")) return "application/javascript";
        if (uri.endsWith(".png")) return "image/png";
        if (uri.endsWith(".jpg") || uri.endsWith(".jpeg")) return "image/jpeg";
        if (uri.endsWith(".svg")) return "image/svg+xml";
        if (uri.endsWith(".json")) return "application/json; charset=UTF-8";
        if (uri.endsWith(".txt")) return "text/plain; charset=UTF-8";
        return "application/octet-stream";
    }
}
