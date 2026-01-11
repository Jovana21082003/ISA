package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import rs.ac.uns.ftn.springsecurityexample.dto.PostResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Post;
import rs.ac.uns.ftn.springsecurityexample.repository.PostRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to simulate concurrent video views and verify that the view counter
 * works correctly with multiple simultaneous users viewing the same video.
 *
 * This demonstrates the thread-safety of the view counting mechanism using
 * pessimistic locking to ensure accurate counting under concurrent load.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConcurrentViewsSimulationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PostRepository postRepository;

    /**
     * Test simulating 50 concurrent users viewing the same video.
     * Verifies that all view increments are properly recorded.
     */
    @Test
    public void testConcurrentViewsOnSingleVideo() throws InterruptedException, ExecutionException {
        // Find a post to test with (assuming posts exist in the database)
        List<Post> posts = postRepository.findAll();
        if (posts.isEmpty()) {
            System.out.println("No posts found in database. Please create at least one post before running this test.");
            return;
        }

        Post testPost = posts.get(0);
        Long postId = testPost.getId();
        Long initialViewCount = testPost.getViewCount();

        System.out.println("\n=== Concurrent Views Simulation Test ===");
        System.out.println("Post ID: " + postId);
        System.out.println("Post Title: " + testPost.getTitle());
        System.out.println("Initial View Count: " + initialViewCount);

        // Number of concurrent users
        int numberOfConcurrentUsers = 50;

        // Create a thread pool
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfConcurrentUsers);
        List<Future<Boolean>> futures = new ArrayList<>();

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Record start time
        long startTime = System.currentTimeMillis();

        // Submit tasks for concurrent execution
        for (int i = 0; i < numberOfConcurrentUsers; i++) {
            final int userId = i;
            Future<Boolean> future = executorService.submit(() -> {
                try {
                    // Simulate a user viewing the video by calling the increment endpoint
                    String url = "http://localhost:" + port + "/api/posts/" + postId + "/views";
                    ResponseEntity<Void> response = restTemplate.postForEntity(url, null, Void.class);

                    if (response.getStatusCode() == HttpStatus.OK) {
                        successCount.incrementAndGet();
                        System.out.println("User " + userId + " viewed the video successfully");
                        return true;
                    } else {
                        failureCount.incrementAndGet();
                        System.err.println("User " + userId + " failed with status: " + response.getStatusCode());
                        return false;
                    }
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.err.println("User " + userId + " encountered error: " + e.getMessage());
                    return false;
                }
            });
            futures.add(future);
        }

        // Wait for all tasks to complete
        for (Future<Boolean> future : futures) {
            future.get(); // This will block until the task completes
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Verify the final view count
        Post updatedPost = postRepository.findById(postId).orElseThrow();
        Long finalViewCount = updatedPost.getViewCount();
        Long expectedViewCount = initialViewCount + numberOfConcurrentUsers;

        System.out.println("\n=== Test Results ===");
        System.out.println("Concurrent Users: " + numberOfConcurrentUsers);
        System.out.println("Successful Views: " + successCount.get());
        System.out.println("Failed Views: " + failureCount.get());
        System.out.println("Initial View Count: " + initialViewCount);
        System.out.println("Expected View Count: " + expectedViewCount);
        System.out.println("Actual View Count: " + finalViewCount);
        System.out.println("Test Duration: " + duration + "ms");
        System.out.println("Average time per view: " + (duration / numberOfConcurrentUsers) + "ms");

        // Assert that the view count is correct
        assertEquals(expectedViewCount, finalViewCount,
            "View count should be exactly " + expectedViewCount + " after " + numberOfConcurrentUsers + " concurrent views");

        assertEquals(numberOfConcurrentUsers, successCount.get(),
            "All " + numberOfConcurrentUsers + " users should successfully increment the view count");

        System.out.println("\n✓ Test PASSED: View counter handled " + numberOfConcurrentUsers +
            " concurrent views correctly with no lost increments!");
    }

    /**
     * Test simulating concurrent views on multiple different videos.
     * Verifies that the locking mechanism doesn't cause deadlocks or conflicts
     * when different videos are being viewed simultaneously.
     */
    @Test
    public void testConcurrentViewsOnMultipleVideos() throws InterruptedException, ExecutionException {
        List<Post> posts = postRepository.findAll();
        if (posts.size() < 3) {
            System.out.println("Need at least 3 posts for this test. Skipping.");
            return;
        }

        System.out.println("\n=== Multiple Videos Concurrent Views Test ===");

        // Take first 3 posts
        List<Post> testPosts = posts.subList(0, Math.min(3, posts.size()));
        int viewsPerPost = 20;

        ExecutorService executorService = Executors.newFixedThreadPool(viewsPerPost * testPosts.size());
        List<Future<Boolean>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        // For each post, submit multiple concurrent view tasks
        for (Post post : testPosts) {
            Long initialCount = post.getViewCount();
            System.out.println("Post " + post.getId() + " '" + post.getTitle() + "' - Initial views: " + initialCount);

            for (int i = 0; i < viewsPerPost; i++) {
                final Long postId = post.getId();
                Future<Boolean> future = executorService.submit(() -> {
                    try {
                        String url = "http://localhost:" + port + "/api/posts/" + postId + "/views";
                        ResponseEntity<Void> response = restTemplate.postForEntity(url, null, Void.class);
                        return response.getStatusCode() == HttpStatus.OK;
                    } catch (Exception e) {
                        return false;
                    }
                });
                futures.add(future);
            }
        }

        // Wait for all tasks to complete
        int totalSuccess = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                totalSuccess++;
            }
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        long endTime = System.currentTimeMillis();

        System.out.println("\n=== Results ===");
        System.out.println("Total concurrent views processed: " + totalSuccess);
        System.out.println("Total duration: " + (endTime - startTime) + "ms");

        // Verify each post's view count
        boolean allCorrect = true;
        for (Post originalPost : testPosts) {
            Post updatedPost = postRepository.findById(originalPost.getId()).orElseThrow();
            Long expected = originalPost.getViewCount() + viewsPerPost;
            Long actual = updatedPost.getViewCount();

            System.out.println("Post " + updatedPost.getId() + ": Expected " + expected + ", Actual " + actual +
                (expected.equals(actual) ? " ✓" : " ✗"));

            if (!expected.equals(actual)) {
                allCorrect = false;
            }
        }

        assertTrue(allCorrect, "All posts should have correct view counts");
        System.out.println("\n✓ Test PASSED: Multiple videos handled concurrent views correctly!");
    }

    /**
     * Performance test: Measures throughput of view counting under high load.
     */
    @Test
    public void testViewCounterPerformance() throws InterruptedException, ExecutionException {
        List<Post> posts = postRepository.findAll();
        if (posts.isEmpty()) {
            System.out.println("No posts found. Skipping performance test.");
            return;
        }

        Post testPost = posts.get(0);
        Long postId = testPost.getId();

        System.out.println("\n=== View Counter Performance Test ===");
        System.out.println("Testing with 100 concurrent views...");

        int numberOfViews = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(50);
        List<Future<Long>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < numberOfViews; i++) {
            Future<Long> future = executorService.submit(() -> {
                long requestStart = System.currentTimeMillis();
                try {
                    String url = "http://localhost:" + port + "/api/posts/" + postId + "/views";
                    restTemplate.postForEntity(url, null, Void.class);
                    return System.currentTimeMillis() - requestStart;
                } catch (Exception e) {
                    return -1L;
                }
            });
            futures.add(future);
        }

        List<Long> responseTimes = new ArrayList<>();
        for (Future<Long> future : futures) {
            Long responseTime = future.get();
            if (responseTime > 0) {
                responseTimes.add(responseTime);
            }
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        long totalTime = System.currentTimeMillis() - startTime;

        // Calculate statistics
        long minTime = responseTimes.stream().min(Long::compare).orElse(0L);
        long maxTime = responseTimes.stream().max(Long::compare).orElse(0L);
        double avgTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);

        System.out.println("\n=== Performance Results ===");
        System.out.println("Total views processed: " + responseTimes.size());
        System.out.println("Total time: " + totalTime + "ms");
        System.out.println("Throughput: " + (responseTimes.size() * 1000.0 / totalTime) + " views/second");
        System.out.println("Min response time: " + minTime + "ms");
        System.out.println("Max response time: " + maxTime + "ms");
        System.out.println("Avg response time: " + String.format("%.2f", avgTime) + "ms");

        assertTrue(avgTime < 1000, "Average response time should be less than 1 second");
        System.out.println("\n✓ Performance test PASSED!");
    }
}

