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
    public void testHttpIndexHandler() {
        EmbeddedChannel channel = createFullPipeline();

        FullHttpRequest request = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1, HttpMethod.GET, "/");

        // Write request to pipeline
        channel.writeInbound(request);

        // Read outbound response
        FullHttpResponse response = channel.readOutbound();
        assertNotNull(response, "Handler should produce a response");
        assertEquals(HttpResponseStatus.OK, response.status());

        String content = response.content().toString(StandardCharsets.UTF_8);
        assertTrue(content.contains("Welcome"), "Index page should contain welcome text");

        response.release();
        channel.finish();
    }

    @Test
    public void testHttpHelloWorldHandler() {
        EmbeddedChannel channel = createFullPipeline();

        FullHttpRequest request = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1, HttpMethod.GET, "/hello");

        channel.writeInbound(request);

        FullHttpResponse response = channel.readOutbound();
        assertNotNull(response, "Handler should produce a response");
        assertEquals(HttpResponseStatus.OK, response.status());

        String content = response.content().toString(StandardCharsets.UTF_8);
        assertTrue(content.contains("Hello"), "Response should contain greeting text");

        response.release();
        channel.finish();
    }

    @Test
    public void testHttpNotFoundHandler() {
        EmbeddedChannel channel = createFullPipeline();

        FullHttpRequest request = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1, HttpMethod.GET, "/nonexistent");

        channel.writeInbound(request);

        FullHttpResponse response = channel.readOutbound();
        assertNotNull(response, "Handler should produce a response");
        assertEquals(HttpResponseStatus.NOT_FOUND, response.status());

        String content = response.content().toString(StandardCharsets.UTF_8);
        assertTrue(content.contains("404"), "Response should indicate 404 not found");

        response.release();
        channel.finish();
    }

    // Metrics Endpoint Test
    
    @Test
    public void testMetricsHandler() {
        EmbeddedChannel channel = createFullPipeline();

        FullHttpRequest request = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1, HttpMethod.GET, "/metrics");

        // Write request to pipeline
        channel.writeInbound(request);

        // Read outbound response
        FullHttpResponse response = channel.readOutbound();
        assertNotNull(response, "Handler should produce a response");
        assertEquals(HttpResponseStatus.OK, response.status());

        String content = response.content().toString(StandardCharsets.UTF_8);
        assertTrue(content.contains("http_total_requests"), "Metrics should contain http_total_requests");
        assertTrue(content.contains("http_active_connections"), "Metrics should contain http_active_connections");

        response.release();
        channel.finish();
    }
}
