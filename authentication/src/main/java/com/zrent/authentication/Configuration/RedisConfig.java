package com.zrent.authentication.Configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    private String REDIS_HOST;
    private int REDIS_PORT;
    private String REDIS_USERNAME;
    private String REDIS_PASSWORD;
    public RedisConfig( @Value("${REDIS_HOST}") String REDIS_HOST, @Value("${REDIS_PORT}") int REDIS_PORT, @Value("${REDIS_USERNAME}") String REDIS_USERNAME, @Value("${REDIS_PASSWORD}") String REDIS_PASSWORD) {
        this.REDIS_HOST = REDIS_HOST;
        this.REDIS_PORT = REDIS_PORT;
        this.REDIS_USERNAME = REDIS_USERNAME;
        this.REDIS_PASSWORD = REDIS_PASSWORD;
    } 
    @Bean
    public JedisConnectionFactory connectionFactory() {
        RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
        configuration.setHostName(REDIS_HOST);
        configuration.setPort((int) REDIS_PORT);
        configuration.setUsername(REDIS_USERNAME);
        configuration.setPassword(REDIS_PASSWORD);
        return new JedisConnectionFactory(configuration);

    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());

        template.afterPropertiesSet();
        return template;
    }
}
