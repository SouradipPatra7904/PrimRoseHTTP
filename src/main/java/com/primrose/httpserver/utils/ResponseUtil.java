package com.primrose.httpserver.utils;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;

import java.nio.charset.StandardCharsets;

/**
 * Utility methods for creating HTTP responses.
 *
 * <p>Provides convenience methods for generating standard
 * HTTP responses such as 200 OK and 404 Not Found.</p>
 */
public class ResponseUtil {

    /**
     * Creates a 200 OK response with HTML content.
     *
     * @param content the HTML body to return
     * @return a {@link FullHttpResponse} representing the response
     */
    public static FullHttpResponse createOkResponse(String content) {
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.OK,
                Unpooled.copiedBuffer(content, StandardCharsets.UTF_8)
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
        return response;
    }

    /**
     * Creates a 404 Not Found response with default HTML.
     *
     * @return a {@link FullHttpResponse} representing the response
     */
    public static FullHttpResponse createNotFoundResponse() {
        String content = "<h1>404 - Page Not Found</h1>";
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.NOT_FOUND,
                Unpooled.copiedBuffer(content, StandardCharsets.UTF_8)
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");
        return response;
    }
}
