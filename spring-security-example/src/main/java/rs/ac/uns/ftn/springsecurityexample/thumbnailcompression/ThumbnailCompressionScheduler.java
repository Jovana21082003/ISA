package rs.ac.uns.ftn.springsecurityexample.thumbnailcompression;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.springsecurityexample.service.ThumbnailCompressionService;

@Component
public class ThumbnailCompressionScheduler {

    private final ThumbnailCompressionService service;

    public ThumbnailCompressionScheduler(ThumbnailCompressionService service) {
        this.service = service;
    }
    // svaki dan u 03:00
    @Scheduled(cron = "0 0 3 * * *")
    public void runDaily() {
        int count = service.compressThumbnailsOlderThanOneMonth();
    }
}