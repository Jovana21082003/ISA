package rs.ac.uns.ftn.springsecurityexample.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import rs.ac.uns.ftn.springsecurityexample.sync.ReplicaSyncProperties;

@Configuration
public class ReplicaSyncConfig {

    @Bean
    public RestTemplate replicaRestTemplate(ReplicaSyncProperties props) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(props.getSync().getConnectTimeoutMs());
        f.setReadTimeout(props.getSync().getReadTimeoutMs());
        return new RestTemplate(f);
    }
}
