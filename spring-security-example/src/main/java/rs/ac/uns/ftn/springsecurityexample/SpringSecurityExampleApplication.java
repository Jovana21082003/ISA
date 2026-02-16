package rs.ac.uns.ftn.springsecurityexample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.retry.annotation.EnableRetry;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import rs.ac.uns.ftn.springsecurityexample.sync.ReplicaSyncProperties;

@SpringBootApplication
@EnableConfigurationProperties(ReplicaSyncProperties.class)
@EnableScheduling
@EnableCaching
@EnableRetry

public class SpringSecurityExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSecurityExampleApplication.class, args);
	}

}
