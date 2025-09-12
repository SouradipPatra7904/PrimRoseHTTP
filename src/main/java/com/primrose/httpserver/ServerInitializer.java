package com.primrose.httpserver;

import com.primrose.httpserver.handlers.*;
import com.primrose.httpserver.metrics.*;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpRequestDecoder;
import io.netty.handler.codec.http.HttpResponseEncoder;
//import io.netty.handler.codec.http.HttpServerCodec;

/**
 * Initializes the Netty channel pipeline for new connections.
 */
public class ServerInitializer extends ChannelInitializer<SocketChannel> {

    @Override
    protected void initChannel(SocketChannel ch) {
        ChannelPipeline p = ch.pipeline();

        p.addLast(new HttpRequestDecoder());
        p.addLast(new HttpObjectAggregator(65536));
        p.addLast(new HttpResponseEncoder());

        // Serve static files (index.html, about.html, 404.html, assets, etc.)
        p.addLast(new StaticFileHandler());

        // Metrics endpoint
        p.addLast(new MetricsHandler());

        // Optional: custom 404 fallback if StaticFileHandler misses
        p.addLast(new HttpNotFoundHandler());
    }
}
