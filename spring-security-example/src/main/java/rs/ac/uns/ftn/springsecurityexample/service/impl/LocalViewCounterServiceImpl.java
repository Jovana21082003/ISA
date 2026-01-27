package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.springsecurityexample.model.LocalViewCounter;
import rs.ac.uns.ftn.springsecurityexample.repository.LocalViewCounterRepository;
import rs.ac.uns.ftn.springsecurityexample.service.LocalViewCounterService;

@Service
public class LocalViewCounterServiceImpl implements LocalViewCounterService {

    @Autowired
    private LocalViewCounterRepository localViewCounterRepository;

    @Value("${replica.id:default}")
    private String replicaId;

    @Override
    @Transactional
    public void incrementLocalViewCount(Long postId) {
        // Try to find existing counter with pessimistic lock
        LocalViewCounter counter = localViewCounterRepository.findByPostIdWithLock(postId)
                .orElseGet(() -> {
                    // Create new counter if it doesn't exist
                    LocalViewCounter newCounter = new LocalViewCounter(postId);
                    return localViewCounterRepository.save(newCounter);
                });

        counter.incrementViewCount();
        localViewCounterRepository.save(counter);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getLocalViewCount(Long postId) {
        return localViewCounterRepository.findByPostId(postId)
                .map(LocalViewCounter::getViewCount)
                .orElse(0L);
    }

    @Override
    public String getReplicaId() {
        return replicaId;
    }
}

