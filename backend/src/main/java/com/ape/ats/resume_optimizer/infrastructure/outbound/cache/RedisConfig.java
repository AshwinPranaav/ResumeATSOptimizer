package com.ape.ats.resume_optimizer.infrastructure.outbound.cache;

import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.ResumeTaskEntity;

// Jackson 3 keeps core mapping annotations in com.fasterxml
import com.fasterxml.jackson.annotation.JsonTypeInfo;

// Databind classes, builders, and the DefaultTyping enum move to tools.jackson
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.DefaultTyping; // <-- Correct Jackson 3 enum placement
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, ResumeTaskEntity> resumeTaskRedisTemplate(RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, ResumeTaskEntity> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 1. Keys should be standard Strings
        template.setKeySerializer(new StringRedisSerializer());

        // 2. Structurally permit all wrapper types & entities to emulate legacy LaissezFaire
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .build();

        // 3. Build the safe, immutable mapper replica in Jackson 3 using rebuild() 
        // Note: Jackson 3 removed ObjectMapper.copy(); use JsonMapper.builder(baseObjectMapper) instead.
        ObjectMapper redisObjectMapper = JsonMapper.builder()
                .activateDefaultTyping(
                        typeValidator,
                        DefaultTyping.NON_FINAL,
                        JsonTypeInfo.As.PROPERTY
                )
                .build();

        // 4. Values serialized using the new Spring Data Redis implementation
        GenericJacksonJsonRedisSerializer jsonSerializer = new GenericJacksonJsonRedisSerializer(redisObjectMapper);
        template.setValueSerializer(jsonSerializer);

        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }
}
