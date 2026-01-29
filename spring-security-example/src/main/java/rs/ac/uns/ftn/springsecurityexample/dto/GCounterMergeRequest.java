package rs.ac.uns.ftn.springsecurityexample.dto;

import java.util.Map;

public class GCounterMergeRequest {
    private Map<String, Long> counts;

    public GCounterMergeRequest() {}

    public GCounterMergeRequest(Map<String, Long> counts) {
        this.counts = counts;
    }

    public Map<String, Long> getCounts() { return counts; }
    public void setCounts(Map<String, Long> counts) { this.counts = counts; }
}
