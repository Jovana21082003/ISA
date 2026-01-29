package rs.ac.uns.ftn.springsecurityexample.sync;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import rs.ac.uns.ftn.springsecurityexample.dto.GCounterMergeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.GCounterStateDto;
import rs.ac.uns.ftn.springsecurityexample.service.GCounterService;

import java.util.*;

@Component
public class ReplicaSyncScheduler {

    private final ReplicaSyncProperties props;
    private final GCounterService gCounterService;
    private final RestTemplate restTemplate;
    private final GCounterPostIdProvider postIdProvider;

    public ReplicaSyncScheduler(
            ReplicaSyncProperties props,
            GCounterService gCounterService,
            GCounterPostIdProvider postIdProvider,
            RestTemplate replicaRestTemplate
    ) {
        this.props = props;
        this.gCounterService = gCounterService;
        this.postIdProvider = postIdProvider;
        this.restTemplate = replicaRestTemplate;
    }

    @Scheduled(fixedDelayString = "${replica.sync.period-ms:7000}")
    public void sync() {
        if (!props.getSync().isEnabled()) return;
        if (props.getPeers() == null || props.getPeers().isEmpty()) return;

        Set<Long> postIds = postIdProvider.getKnownPostIds();
        if (postIds.isEmpty()) return;

        for (Long postId : postIds) {

            // pull + merge
            for (String peerBase : props.getPeers()) {
                try {
                    GCounterStateDto peerState = restTemplate.getForObject(
                            peerBase + "/api/replicas/videos/{id}/gcounter",
                            GCounterStateDto.class,
                            postId
                    );

                    if (peerState != null && peerState.getCounts() != null) {
                        gCounterService.merge(postId, peerState.getCounts());
                    }
                } catch (Exception ignored) {
                }
            }

            // push
            GCounterStateDto local = gCounterService.getState(postId);

            GCounterMergeRequest req = new GCounterMergeRequest();
            req.setCounts(local.getCounts());

            for (String peerBase : props.getPeers()) {
                try {
                    restTemplate.postForEntity(
                            peerBase + "/api/replicas/videos/{id}/gcounter/merge",
                            req,
                            Void.class,
                            postId
                    );
                } catch (Exception ignored) {
                }
            }
        }
    }
}
