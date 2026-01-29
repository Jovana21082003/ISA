package rs.ac.uns.ftn.springsecurityexample.sync;

import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.springsecurityexample.repository.GCounterEntryRepository;

import java.util.HashSet;
import java.util.Set;

@Component
public class DbGCounterPostIdProvider implements GCounterPostIdProvider {

    private final GCounterEntryRepository repo;

    public DbGCounterPostIdProvider(GCounterEntryRepository repo) {
        this.repo = repo;
    }

    @Override
    public Set<Long> getKnownPostIds() {
        return new HashSet<>(repo.findDistinctPostIds());
    }
}
