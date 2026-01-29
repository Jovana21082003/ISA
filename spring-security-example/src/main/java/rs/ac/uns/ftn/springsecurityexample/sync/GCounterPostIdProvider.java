package rs.ac.uns.ftn.springsecurityexample.sync;

import java.util.Set;

public interface GCounterPostIdProvider {
    Set<Long> getKnownPostIds();
}
