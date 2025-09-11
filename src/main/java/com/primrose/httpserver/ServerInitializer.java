package com.primrose.httpserver;

import com.primrose.httpserver.handlers.*;
import com.primrose.httpserver.metrics.*;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpRequestDecoder;
import io.netty.handler.codec.http.HttpResponseEncoder;
import io.netty.handler.codec.http.HttpServerCodec;

/**
 * Initializes the Netty channel pipeline for new connections.
 *
 * <p>Order of handlers:
 * 1. {@link HttpServerCodec} – Decodes HTTP requests and encodes responses.
 * 2. {@link HttpObjectAggregator} – Aggregates HTTP messages into FullHttpRequest/FullHttpResponse.
 * 3. {@link HttpIndexHandler} – Handles "/" requests.
 * 4. {@link HttpHelloWorldHandler} – Handles "/hello" requests.
 * 5. {@link MetricsHandler} – Handles "/metrics" endpoint for Prometheus.
 * 6. {@link StaticFileHandler} – Serves static HTML files from resources/static.
 * 7. {@link HttpNotFoundHandler} – Fallback for unmatched routes (404).
 * </p>
 */
public class ServerInitializer extends ChannelInitializer<SocketChannel> {

    @Override
protected void initChannel(SocketChannel ch) {
    ChannelPipeline p = ch.pipeline();
    
    p.addLast(new HttpRequestDecoder());
    p.addLast(new HttpObjectAggregator(65536));
    p.addLast(new HttpResponseEncoder());

    // Serve static pages
    p.addLast(new StaticFileHandler("/", "static/index.html"));
    p.addLast(new StaticFileHandler("/hello", "static/hello.html"));
    p.addLast(new StaticFileHandler("/about", "static/about.html"));
    p.addLast(new StaticFileHandler("/metrics-dashboard", "static/metrics-dashboard.html"));

    // Metrics endpoint
    p.addLast(new MetricsHandler());

    // Catch-all 404
    p.addLast(new StaticFileHandler("/404", "static/404.html"));
}

}
