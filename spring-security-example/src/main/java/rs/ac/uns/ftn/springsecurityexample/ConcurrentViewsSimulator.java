package rs.ac.uns.ftn.springsecurityexample;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Standalone Java script to simulate concurrent video views.
 * This can be run independently of the test suite to demonstrate the view counter functionality.
 *
 * Usage:
 * 1. Make sure the Spring Boot application is running on http://localhost:8082
 * 2. Make sure you have at least one post in the database
 * 3. Update POST_ID below with an actual post ID from your database
 * 4. Run this class as a Java application
 *
 * The script will simulate multiple users viewing the same video simultaneously
 * and report the results.
 */
public class ConcurrentViewsSimulator {

    // Configuration
    private static final String BASE_URL = "http://localhost:8082";
    private static final Long POST_ID = 1L; // Change this to match an actual post ID in your database
    private static final int NUMBER_OF_CONCURRENT_USERS = 100;
    private static final int THREAD_POOL_SIZE = 50;

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     Concurrent Video Views Simulation Script             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();

        ConcurrentViewsSimulator simulator = new ConcurrentViewsSimulator();

        try {
            // First, check if the server is running
            if (!simulator.checkServerConnection()) {
                System.err.println("Cannot connect to server at " + BASE_URL);
                System.err.println("Please make sure the Spring Boot application is running.");
                return;
            }

            System.out.println("✓ Server connection OK");
            System.out.println();

            // Get initial view count
            Long initialViewCount = simulator.getCurrentViewCount();
            if (initialViewCount == null) {
                System.err.println("Cannot get post with ID " + POST_ID);
                System.err.println("Please update POST_ID in the script to match an actual post in your database.");
                return;
            }

            System.out.println("Post ID: " + POST_ID);
            System.out.println("Initial View Count: " + initialViewCount);
            System.out.println("Simulating " + NUMBER_OF_CONCURRENT_USERS + " concurrent users...");
            System.out.println();

            // Run the simulation
            SimulationResult result = simulator.runSimulation();

            // Get final view count
            Long finalViewCount = simulator.getCurrentViewCount();

            // Print results
            simulator.printResults(initialViewCount, finalViewCount, result);

            // Verify correctness
            long expectedViewCount = initialViewCount + NUMBER_OF_CONCURRENT_USERS;
            if (finalViewCount.equals(expectedViewCount)) {
                System.out.println("\nSUCCESS: View counter is working correctly!");
                System.out.println("All " + NUMBER_OF_CONCURRENT_USERS + " concurrent views were accurately counted.");
                System.out.println("No increments were lost due to race conditions.");
            } else {
                System.out.println("\nFAILURE: View count mismatch!");
                System.out.println("Expected: " + expectedViewCount + ", but got: " + finalViewCount);
                System.out.println("Lost increments: " + (expectedViewCount - finalViewCount));
            }

        } catch (Exception e) {
            System.err.println("\nError during simulation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean checkServerConnection() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/posts"))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private Long getCurrentViewCount() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/posts/" + POST_ID))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Parse JSON to extract viewCount
                String body = response.body();
                System.out.println("DEBUG - Post response: " + body.substring(0, Math.min(200, body.length())) + "...");
                String viewCountStr = body.split("\"viewCount\":")[1].split(",")[0].trim();
                return Long.parseLong(viewCountStr);
            } else {
                System.err.println("⚠️  GET /api/posts/" + POST_ID + " returned status: " + response.statusCode());
                System.err.println("Response: " + response.body());
            }
            return null;
        } catch (Exception e) {
            System.err.println("⚠️  Error getting view count: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private SimulationResult runSimulation() throws InterruptedException, ExecutionException {
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        List<Future<ViewResult>> futures = new ArrayList<>();

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        List<Long> responseTimes = new CopyOnWriteArrayList<>();

        long startTime = System.currentTimeMillis();

        // Submit tasks
        for (int i = 0; i < NUMBER_OF_CONCURRENT_USERS; i++) {
            final int userId = i;
            Future<ViewResult> future = executorService.submit(() -> {
                return incrementView(userId);
            });
            futures.add(future);
        }

        // Collect results
        for (Future<ViewResult> future : futures) {
            ViewResult result = future.get();
            if (result.success) {
                successCount.incrementAndGet();
                responseTimes.add(result.responseTime);
            } else {
                failureCount.incrementAndGet();
            }

            // Print progress
            int completed = successCount.get() + failureCount.get();
            if (completed % 10 == 0 || completed == NUMBER_OF_CONCURRENT_USERS) {
                System.out.print("\rProgress: " + completed + "/" + NUMBER_OF_CONCURRENT_USERS +
                    " (" + successCount.get() + " success, " + failureCount.get() + " failed)");
            }
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        long totalTime = System.currentTimeMillis() - startTime;
        System.out.println(); // New line after progress

        return new SimulationResult(successCount.get(), failureCount.get(), totalTime, responseTimes);
    }

    private ViewResult incrementView(int userId) {
        long startTime = System.currentTimeMillis();
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/posts/" + POST_ID + "/views"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            long responseTime = System.currentTimeMillis() - startTime;

            // Debug: Print first failure details
            if (response.statusCode() != 200 && userId == 0) {
                System.err.println("\n⚠️  First request failed!");
                System.err.println("Status Code: " + response.statusCode());
                System.err.println("Response Body: " + response.body());
                System.err.println("Request URL: " + BASE_URL + "/api/posts/" + POST_ID + "/views");
            }

            return new ViewResult(response.statusCode() == 200, responseTime);
        } catch (Exception e) {
            if (userId == 0) {
                System.err.println("\n⚠️  First request exception: " + e.getMessage());
                e.printStackTrace();
            }
            return new ViewResult(false, System.currentTimeMillis() - startTime);
        }
    }

    private void printResults(Long initialCount, Long finalCount, SimulationResult result) {
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                    Simulation Results                      ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("┌─ View Statistics ─────────────────────────────────────────┐");
        System.out.println("│ Initial View Count:     " + String.format("%10d", initialCount) + "                        │");
        System.out.println("│ Final View Count:       " + String.format("%10d", finalCount) + "                        │");
        System.out.println("│ Expected Increase:      " + String.format("%10d", NUMBER_OF_CONCURRENT_USERS) + "                        │");
        System.out.println("│ Actual Increase:        " + String.format("%10d", finalCount - initialCount) + "                        │");
        System.out.println("└───────────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("┌─ Request Statistics ──────────────────────────────────────┐");
        System.out.println("│ Total Requests:         " + String.format("%10d", NUMBER_OF_CONCURRENT_USERS) + "                        │");
        System.out.println("│ Successful Requests:    " + String.format("%10d", result.successCount) + "                        │");
        System.out.println("│ Failed Requests:        " + String.format("%10d", result.failureCount) + "                        │");
        System.out.println("│ Success Rate:           " + String.format("%9.1f", (result.successCount * 100.0 / NUMBER_OF_CONCURRENT_USERS)) + "%                        │");
        System.out.println("└───────────────────────────────────────────────────────────┘");
        System.out.println();

        if (!result.responseTimes.isEmpty()) {
            long minTime = result.responseTimes.stream().min(Long::compare).orElse(0L);
            long maxTime = result.responseTimes.stream().max(Long::compare).orElse(0L);
            double avgTime = result.responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            double throughput = NUMBER_OF_CONCURRENT_USERS * 1000.0 / result.totalTime;

            System.out.println("┌─ Performance Metrics ─────────────────────────────────────┐");
            System.out.println("│ Total Duration:         " + String.format("%10d", result.totalTime) + " ms                     │");
            System.out.println("│ Min Response Time:      " + String.format("%10d", minTime) + " ms                     │");
            System.out.println("│ Max Response Time:      " + String.format("%10d", maxTime) + " ms                     │");
            System.out.println("│ Avg Response Time:      " + String.format("%10.2f", avgTime) + " ms                     │");
            System.out.println("│ Throughput:             " + String.format("%10.2f", throughput) + " views/sec              │");
            System.out.println("└───────────────────────────────────────────────────────────┘");
        }
    }

    // Helper classes
    private static class ViewResult {
        boolean success;
        long responseTime;

        ViewResult(boolean success, long responseTime) {
            this.success = success;
            this.responseTime = responseTime;
        }
    }

    private static class SimulationResult {
        int successCount;
        int failureCount;
        long totalTime;
        List<Long> responseTimes;

        SimulationResult(int successCount, int failureCount, long totalTime, List<Long> responseTimes) {
            this.successCount = successCount;
            this.failureCount = failureCount;
            this.totalTime = totalTime;
            this.responseTimes = responseTimes;
        }
    }
}

