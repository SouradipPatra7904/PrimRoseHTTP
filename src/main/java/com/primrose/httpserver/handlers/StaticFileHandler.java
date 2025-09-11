package com.primrose.httpserver.handlers;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Serves static files placed in resources/static directory.
 *
 * <p>Maps URIs directly to classpath resources:
 *   /metrics-dashboard → static/metrics-dashboard.html
 *   /about             → static/about.html
 * </p>
 */
public class StaticFileHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    private final String uri;
    private final String filePath;
    public StaticFileHandler(String uri, String filePath) {
        this.uri = uri;
        this.filePath = filePath;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        String uri = request.uri();
        if ("/".equals(uri)) {
            uri = "/index.html"; // default file
        } else if (!uri.endsWith(".html")) {
            uri = uri + ".html"; // auto-append extension
        }

        String resourcePath = "/static" + uri;

        try (InputStream stream = getClass().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                ctx.fireChannelRead(request.retain()); // pass along if not found
                return;
            }

            byte[] content = stream.readAllBytes();
            FullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1,
                    HttpResponseStatus.OK,
                    Unpooled.wrappedBuffer(content)
            );

            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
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



private String guessContentType(String uri) throws IOException {
        if (uri.endsWith(".html")) return "text/html; charset=UTF-8";
        if (uri.endsWith(".css")) return "text/css; charset=UTF-8";
        if (uri.endsWith(".js")) return "application/javascript";
        if (uri.endsWith(".png")) return "image/png";
        if (uri.endsWith(".jpg") || uri.endsWith(".jpeg")) return "image/jpeg";
        if (uri.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
