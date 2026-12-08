package es.luis.config.server;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActuatorHttpExchangesConfiguration {

    /**
     * Creates and configures an in-memory repository to store HTTP exchanges.
     * This enables the /http-exchanges endpoint in Spring Boot Actuator,
     * allowing inspection of HTTP requests and responses made by the application.
     *
     * @return An InMemoryHttpExchangeRepository instance
     */
    @Bean
    public HttpExchangeRepository httpTraceRepository() {
        return new InMemoryHttpExchangeRepository();
    }
}
