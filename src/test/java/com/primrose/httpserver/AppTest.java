package com.primrose.httpserver;

import com.primrose.httpserver.handlers.HttpHelloWorldHandler;
import com.primrose.httpserver.handlers.HttpIndexHandler;
import com.primrose.httpserver.handlers.HttpNotFoundHandler;
import com.primrose.httpserver.handlers.HttpServerHandler;
import com.primrose.httpserver.metrics.MetricsHandler;

import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.http.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PrimRoseHTTP server handlers using EmbeddedChannel.
 *
 * <p>Includes the full Netty pipeline for accurate request simulation.</p>
 */
public class AppTest {

    /**
     * Creates a full Netty pipeline for testing, including decoders, encoders,
     * pass-through middleware, and all HTTP handlers.
     */
    private EmbeddedChannel createFullPipeline() {
        return new EmbeddedChannel(
                new HttpRequestDecoder(),
                new HttpObjectAggregator(65536),
                // new HttpResponseEncoder(),
                new HttpServerHandler(),      // optional pass-through / global middleware
                new MetricsHandler(),
                new HttpIndexHandler(),
                new HttpHelloWorldHandler(),
                new HttpNotFoundHandler()
        );
    }

   @Test
    public void testHttpHelloWorldHandler() {
        EmbeddedChannel channel = createFullPipeline();

        // Test both /hello and /hello/
        String[] uris = {"/hello", "/hello/"};

        for (String uri : uris) {
            FullHttpRequest request = new DefaultFullHttpRequest(
                    HttpVersion.HTTP_1_1, HttpMethod.GET, uri);

            channel.writeInbound(request);

            FullHttpResponse response = channel.readOutbound();
            assertNotNull(response, "Handler should produce a response for " + uri);
            assertEquals(HttpResponseStatus.OK, response.status(), "Status should be 200 for " + uri);

            String content = response.content().toString(StandardCharsets.UTF_8);
            assertTrue(content.contains("Hello"), "Response should contain greeting text for " + uri);

            response.release();
        }

        channel.finish();
    }

    @Test
    public void testHttpIndexHandler() {
        EmbeddedChannel channel = createFullPipeline();

        // Test "/", "/index", and "/index/"
        String[] uris = {"/", "/index", "/index/"};

        for (String uri : uris) {
            FullHttpRequest request = new DefaultFullHttpRequest(
                    HttpVersion.HTTP_1_1, HttpMethod.GET, uri);

            channel.writeInbound(request);

            FullHttpResponse response = channel.readOutbound();
            assertNotNull(response, "Handler should produce a response for " + uri);
            assertEquals(HttpResponseStatus.OK, response.status(), "Status should be 200 for " + uri);

            String content = response.content().toString(StandardCharsets.UTF_8);
            assertTrue(content.contains("Welcome"), "Index page should contain welcome text for " + uri);

            response.release();
        }

        channel.finish();
    }


    @Test
    public void testHttpNotFoundHandler() {
        EmbeddedChannel channel = createFullPipeline();

        // Test both /nonexistent and /nonexistent/
        String[] uris = {"/nonexistent", "/nonexistent/"};

        for (String uri : uris) {
            FullHttpRequest request = new DefaultFullHttpRequest(
                    HttpVersion.HTTP_1_1, HttpMethod.GET, uri);

            channel.writeInbound(request);

            FullHttpResponse response = channel.readOutbound();
            assertNotNull(response, "Handler should produce a response for " + uri);
            assertEquals(HttpResponseStatus.NOT_FOUND, response.status(),
                    "Should return 404 for " + uri);

            String content = response.content().toString(StandardCharsets.UTF_8);
            assertTrue(content.contains("404"),
                    "Response should indicate 404 not found for " + uri);

            response.release();
        }

        channel.finish();
    }


    // Metrics Endpoint Test
    
    @Test
    public void testMetricsHandler() {
        EmbeddedChannel channel = createFullPipeline();

        // Test both /metrics and /metrics/
        String[] uris = {"/metrics", "/metrics/"};

        for (String uri : uris) {
            FullHttpRequest request = new DefaultFullHttpRequest(
                    HttpVersion.HTTP_1_1, HttpMethod.GET, uri);

            channel.writeInbound(request);

            FullHttpResponse response = channel.readOutbound();
            assertNotNull(response, "Handler should produce a response for " + uri);
            assertEquals(HttpResponseStatus.OK, response.status(), "Status should be 200 for " + uri);

            String content = response.content().toString(StandardCharsets.UTF_8);
            assertTrue(content.contains("http_total_requests"),
                    "Metrics should contain http_total_requests for " + uri);
            assertTrue(content.contains("http_active_connections"),
                    "Metrics should contain http_active_connections for " + uri);

            response.release();
        }

        channel.finish();
    }
}
