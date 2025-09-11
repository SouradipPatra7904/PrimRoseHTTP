package com.primrose.httpserver.metrics;

/**
 * Utility class to export metrics in Prometheus text format.
 */
public class PrometheusExporter {

    public static String exportMetrics(int totalRequests, int activeConnections) {
        StringBuilder sb = new StringBuilder();
        sb.append("# HELP http_total_requests Total number of HTTP requests received\n");
        sb.append("# TYPE http_total_requests counter\n");
        sb.append("http_total_requests ").append(totalRequests).append("\n\n");

        sb.append("# HELP http_active_connections Current number of active connections\n");
        sb.append("# TYPE http_active_connections gauge\n");
        sb.append("http_active_connections ").append(activeConnections).append("\n");

        return sb.toString();
    }
}
