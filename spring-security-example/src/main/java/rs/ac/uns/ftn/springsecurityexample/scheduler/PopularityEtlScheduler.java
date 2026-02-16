package rs.ac.uns.ftn.springsecurityexample.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.springsecurityexample.service.PopularityEtlService;

@Component
public class PopularityEtlScheduler {

    private final PopularityEtlService etl;

    public PopularityEtlScheduler(PopularityEtlService etl) {
        this.etl = etl;
    }

    // svaki dan u 04:00
    @Scheduled(cron = "0 0 4 * * *")
    public void runDaily() {
        System.out.println("ETL RUN STARTED");
        etl.runDailyEtl();
    }
}