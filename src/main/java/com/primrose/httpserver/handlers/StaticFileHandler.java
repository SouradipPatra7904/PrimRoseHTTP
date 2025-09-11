package com.primrose.httpserver.handlers;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * A utility handler for serving static files from resources/static/.
 *
 * <p>Files are loaded from the classpath, under {@code src/main/resources/static}.
 * If the requested file is not found, a default 404 page is served.</p>
 */
public class StaticFileHandler {

    private static final Map<String, String> MIME_TYPES = new HashMap<>();

    static {
        MIME_TYPES.put("html", "text/html; charset=UTF-8");
        MIME_TYPES.put("css", "text/css; charset=UTF-8");
        MIME_TYPES.put("js", "application/javascript");
        MIME_TYPES.put("png", "image/png");
        MIME_TYPES.put("jpg", "image/jpeg");
        MIME_TYPES.put("jpeg", "image/jpeg");
        MIME_TYPES.put("gif", "image/gif");
        MIME_TYPES.put("txt", "text/plain; charset=UTF-8");
    }

    /**
     * Serves a file from the {@code static} resources directory.
     *
     * @param ctx Netty channel context
     * @param fileName the file to load (e.g. "index.html")
     */
    public void serve(ChannelHandlerContext ctx, String fileName) {
        String resourcePath = "static/" + fileName;
        byte[] content;

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                // fallback to 404.html
                serveNotFound(ctx);
                return;
            }
            content = in.readAllBytes();
        } catch (IOException e) {
            serveNotFound(ctx);
            return;
        }

        String ext = getExtension(fileName);
        String mime = MIME_TYPES.getOrDefault(ext, "application/octet-stream");

        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.OK,
                Unpooled.wrappedBuffer(content)
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, mime);
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, content.length);

        ctx.writeAndFlush(response);
    }

    /**
     * Serves the default 404 page.
     *
     * @param ctx Netty channel context
     */
    private void serveNotFound(ChannelHandlerContext ctx) {
        String resourcePath = "static/404.html";
        byte[] content;

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                content = "<h1>404 - Not Found</h1>".getBytes(StandardCharsets.UTF_8);
            } else {
                content = in.readAllBytes();
            }
        } catch (IOException e) {
            content = "<h1>404 - Not Found</h1>".getBytes(StandardCharsets.UTF_8);
        }

        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.NOT_FOUND,
                Unpooled.wrappedBuffer(content)
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, content.length);

        ctx.writeAndFlush(response);
    }

    private String getExtension(String fileName) {
        int i = fileName.lastIndexOf('.');
        if (i > 0 && i < fileName.length() - 1) {
            return fileName.substring(i + 1).toLowerCase();
        }
        return "";
    }
}
