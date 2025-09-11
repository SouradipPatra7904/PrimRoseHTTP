package com.primrose.httpserver;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;

/**
 * Entry point for the PrimRose HTTP server.
 *
 * <p>Sets up the Netty server, initializes the channel pipeline, and binds the server
 * to the specified port. The default port is 8080.</p>
 */
public final class App {

    private final int port;

    /**
     * Creates a new HTTP server instance.
     *
     * @param port the port on which the server should listen
     */
    public App(int port) {
        this.port = port;
    }

    /**
     * Starts the server and waits for shutdown.
     *
     * @throws InterruptedException if the server is interrupted while running
     */
    public void start() throws InterruptedException {
        EventLoopGroup bossGroup = new NioEventLoopGroup(1); // accepts incoming connections
        EventLoopGroup workerGroup = new NioEventLoopGroup(); // handles IO for each connection

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ServerInitializer())
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);

            ChannelFuture future = bootstrap.bind(port).sync();
            System.out.println("🚀 PrimRose HTTP Server started on port " + port);

            // Wait until server socket is closed
            future.channel().closeFuture().sync();
        } finally {
            // Shutdown gracefully
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    /**
     * Main entry point for running the server.
     *
     * @param args optional command-line arguments (port number)
     * @throws Exception if server fails to start
     */
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        new App(port).start();
    }
}
