package com.primrose.httpserver.metrics;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;

import static io.netty.handler.codec.http.HttpResponseStatus.OK;
import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

/**
 * Serves a simple HTML dashboard for metrics visualization.
 */
public class MetricsDashboardHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest msg) throws Exception {
        if ("/metrics-dashboard".equals(msg.uri())) {
            String html = basicMetrics;

            FullHttpResponse response = new DefaultFullHttpResponse(
                    HTTP_1_1,
                    OK,
                    ctx.alloc().buffer().writeBytes(html.getBytes())
            );
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html; charset=UTF-8");

            ctx.writeAndFlush(response);
        } else {
            ctx.fireChannelRead(msg.retain());
        }
    }

    // Info Strings for HTML :

    private final String basicMetrics = 
                    "<html><head><title>PrimRoseHTTP Metrics</title></head><body>" +
                    "<h1>PrimRoseHTTP Metrics</h1>" +
                    "<ul>" +
                    "<li>Total Requests: " + MetricsHandler.getTotalRequests() + "</li>" +
                    "<li>Active Connections: " + MetricsHandler.getActiveConnections() + "</li>" +
                    "</ul>" +
                    "<p>Raw Prometheus endpoint: <a href='/metrics'>/metrics</a></p>" +
                    "</body></html>";

    private final String advancedMetrics_ChartJS = 
                    "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "  <title>PrimRoseHTTP Metrics Dashboard</title>\n" +
                    "  <script src=\"https://cdn.jsdelivr.net/npm/chart.js\"></script>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "<h1>PrimRoseHTTP Metrics</h1>\n" +
                    "<canvas id=\"requestsChart\" width=\"600\" height=\"200\"></canvas>\n" +
                    "<canvas id=\"connectionsChart\" width=\"600\" height=\"200\"></canvas>\n" +
                    "\n" +
                    "<script>\n" +
                    "const totalRequests = " + MetricsHandler.getTotalRequests() + ";\n" +
                    "const activeConnections = " + MetricsHandler.getActiveConnections() + ";\n" +

                    "const requestsCtx = document.getElementById('requestsChart').getContext('2d');\n" +
                    "const requestsChart = new Chart(requestsCtx, {\n" +
                    "    type: 'bar',\n" +
                    "    data: {\n" +
                    "        labels: ['Total Requests'],\n" +
                    "        datasets: [{\n" +
                    "            label: 'Requests',\n" +
                    "            data: [totalRequests],\n" +
                    "            backgroundColor: 'rgba(54, 162, 235, 0.5)'\n" +
                    "        }]\n" +
                    "    },\n" +
                    "    options: { scales: { y: { beginAtZero: true } } }\n" +
                    "});\n" +

                    "const connectionsCtx = document.getElementById('connectionsChart').getContext('2d');\n" +
                    "const connectionsChart = new Chart(connectionsCtx, {\n" +
                    "    type: 'bar',\n" +
                    "    data: {\n" +
                    "        labels: ['Active Connections'],\n" +
                    "        datasets: [{\n" +
                    "            label: 'Connections',\n" +
                    "            data: [activeConnections],\n" +
                    "            backgroundColor: 'rgba(255, 99, 132, 0.5)'\n" +
                    "        }]\n" +
                    "    },\n" +
                    "    options: { scales: { y: { beginAtZero: true } } }\n" +
                    "});\n" +

                    "// Auto-refresh every 5 seconds\n" +
                    "setInterval(() => { window.location.reload(); }, 5000);\n" +
                    "</script>\n" +
                    "\n" +
                    "<p>Raw Prometheus endpoint: <a href='/metrics'>/metrics</a></p>\n" +
                    "</body>\n" +
                    "</html>";


}


    