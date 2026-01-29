package rs.ac.uns.ftn.springsecurityexample.service;

import rs.ac.uns.ftn.springsecurityexample.dto.GCounterStateDto;

import java.util.Map;

public interface GCounterService {
    GCounterStateDto getState(Long postId);
    GCounterStateDto increment(Long postId);
    GCounterStateDto merge(Long postId, Map<String, Long> incomingCounts);
}
