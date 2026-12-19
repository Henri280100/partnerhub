package com.example.partnerhub_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.DataRedisReactiveAutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.health.DataRedisHealthContributorAutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.health.DataRedisReactiveHealthContributorAutoConfiguration;
import org.springframework.boot.data.redis.autoconfigure.observation.LettuceObservationAutoConfiguration;

// Redis is on the classpath for a later phase, but must not block offline startup.
@SpringBootApplication(exclude = {
		DataRedisAutoConfiguration.class,
		DataRedisReactiveAutoConfiguration.class,
		DataRedisRepositoriesAutoConfiguration.class,
		DataRedisHealthContributorAutoConfiguration.class,
		DataRedisReactiveHealthContributorAutoConfiguration.class,
		LettuceObservationAutoConfiguration.class
})
public class PartnerhubApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(PartnerhubApiApplication.class, args);
	}

}
