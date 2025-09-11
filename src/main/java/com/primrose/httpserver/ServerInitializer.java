package com.primrose.httpserver;

import com.primrose.httpserver.handlers.HttpIndexHandler;
import com.primrose.httpserver.handlers.HttpHelloWorldHandler;
import com.primrose.httpserver.handlers.HttpNotFoundHandler;
import com.primrose.httpserver.metrics.MetricsDashboardHandler;
import com.primrose.httpserver.metrics.MetricsHandler;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpRequestDecoder;
import io.netty.handler.codec.http.HttpResponseEncoder;

/**
 * Initializes the Netty channel pipeline.
 *
 * <p>All request handlers are chained here for automatic routing based on URI.</p>
 */
public class ServerInitializer extends ChannelInitializer<SocketChannel> {

    @Override
    protected void initChannel(SocketChannel ch) {
        ChannelPipeline pipeline = ch.pipeline();

        // --- HTTP codec ---
        pipeline.addLast(new HttpRequestDecoder());
        pipeline.addLast(new HttpObjectAggregator(65536));
        pipeline.addLast(new HttpResponseEncoder());

        // --- Metrics ---
        pipeline.addLast(new MetricsHandler());
        pipeline.addLast(new MetricsDashboardHandler());
        // --- Application handlers ---
        pipeline.addLast(new HttpIndexHandler());      // handles "/"
        pipeline.addLast(new HttpHelloWorldHandler()); // handles "/hello"
        pipeline.addLast(new HttpNotFoundHandler());   // fallback 404
    }
}
