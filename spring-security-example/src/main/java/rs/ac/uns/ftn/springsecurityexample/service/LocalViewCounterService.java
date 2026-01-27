package rs.ac.uns.ftn.springsecurityexample.service;

/**
 * Service for managing local view counters in a replica-specific manner.
 * Each replica maintains its own independent view counts.
 */
public interface LocalViewCounterService {

    /**
     * Increment the local view count for a post on this replica.
     * @param postId the post ID
     */
    void incrementLocalViewCount(Long postId);

    /**
     * Get the local view count for a post on this replica.
     * @param postId the post ID
     * @return the local view count
     */
    Long getLocalViewCount(Long postId);

    /**
     * Get the replica identifier.
     * @return the replica ID
     */
    String getReplicaId();
}

