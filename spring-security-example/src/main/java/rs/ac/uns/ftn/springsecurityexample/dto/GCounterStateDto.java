package rs.ac.uns.ftn.springsecurityexample.dto;

import java.util.Map;

public class GCounterStateDto {
    private Long postId;
    private String replicaId;
    private Map<String, Long> counts;
    private long total;

    public GCounterStateDto() {}

    public GCounterStateDto(Long postId, String replicaId, Map<String, Long> counts, long total) {
        this.postId = postId;
        this.replicaId = replicaId;
        this.counts = counts;
        this.total = total;
    }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    public String getReplicaId() { return replicaId; }
    public void setReplicaId(String replicaId) { this.replicaId = replicaId; }

    public Map<String, Long> getCounts() { return counts; }
    public void setCounts(Map<String, Long> counts) { this.counts = counts; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
}
