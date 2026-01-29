package rs.ac.uns.ftn.springsecurityexample.service.impl;
import rs.ac.uns.ftn.springsecurityexample.dto.GCounterStateDto;
import rs.ac.uns.ftn.springsecurityexample.model.GCounterEntry;
import rs.ac.uns.ftn.springsecurityexample.repository.GCounterEntryRepository;
import rs.ac.uns.ftn.springsecurityexample.service.GCounterService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GCounterServiceImpl implements GCounterService {

    private final GCounterEntryRepository repo;

    @Value("${replica.id}")
    private String localReplicaId;

    public GCounterServiceImpl(GCounterEntryRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public GCounterStateDto getState(Long postId) {
        Map<String, Long> counts = loadCounts(postId);
        return toDto(postId, counts);
    }

    @Override
    @Transactional
    public GCounterStateDto increment(Long postId) {
        // Inkrementiramo SAMO lokalnu komponentu (replica.id)
        GCounterEntry entry = repo.findForUpdate(postId, localReplicaId)
                .orElseGet(() -> repo.save(new GCounterEntry(postId, localReplicaId, 0L)));

        entry.setCount(entry.getCount() + 1);
        repo.save(entry);

        Map<String, Long> counts = loadCounts(postId);
        return toDto(postId, counts);
    }

    @Override
    @Transactional
    public GCounterStateDto merge(Long postId, Map<String, Long> incomingCounts) {
        if (incomingCounts == null) incomingCounts = Collections.emptyMap();

        for (Map.Entry<String, Long> e : incomingCounts.entrySet()) {
            String rid = e.getKey();
            Long incoming = safeNonNegative(e.getValue());

            // max(local, incoming) po replicaId
            GCounterEntry local = repo.findForUpdate(postId, rid)
                    .orElseGet(() -> repo.save(new GCounterEntry(postId, rid, 0L)));

            long merged = Math.max(local.getCount(), incoming);
            local.setCount(merged);
            repo.save(local);
        }

        Map<String, Long> counts = loadCounts(postId);
        return toDto(postId, counts);
    }

    private Map<String, Long> loadCounts(Long postId) {
        List<GCounterEntry> entries = repo.findByPostId(postId);
        Map<String, Long> map = new HashMap<>();
        for (GCounterEntry e : entries) {
            map.put(e.getReplicaId(), e.getCount());
        }
        return map;
    }

    private GCounterStateDto toDto(Long postId, Map<String, Long> counts) {
        long total = 0L;
        for (Long v : counts.values()) total += (v == null ? 0L : v);
        return new GCounterStateDto(postId, localReplicaId, counts, total);
    }

    private long safeNonNegative(Long v) {
        if (v == null) return 0L;
        return Math.max(0L, v);
    }
}

