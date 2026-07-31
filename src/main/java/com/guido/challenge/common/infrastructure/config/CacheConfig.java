package com.guido.challenge.common.infrastructure.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
@EnableCaching
public class CacheConfig {

	private static final String TYPE_PROPERTY = "@class";

	@Bean
	public RedisCacheConfiguration cacheConfiguration(ObjectMapper objectMapper) {
		GenericJacksonJsonRedisSerializer writer = GenericJacksonJsonRedisSerializer.builder(objectMapper::rebuild)
			.enableDefaultTyping(BasicPolymorphicTypeValidator.builder().allowIfBaseType(Object.class).build())
			.build();

		ObjectMapper reader = objectMapper.rebuild().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

		return RedisCacheConfiguration.defaultCacheConfig()
			.entryTtl(Duration.ofMinutes(10))
			.serializeValuesWith(RedisSerializationContext.SerializationPair
				.fromSerializer(new CacheValueRedisSerializer(writer, reader)));
	}

	private static final class CacheValueRedisSerializer implements RedisSerializer<Object> {

		private final GenericJacksonJsonRedisSerializer writer;

		private final ObjectMapper reader;

		private CacheValueRedisSerializer(GenericJacksonJsonRedisSerializer writer, ObjectMapper reader) {
			this.writer = writer;
			this.reader = reader;
		}

		@Override
		public byte[] serialize(Object value) throws SerializationException {
			return writer.serialize(value);
		}

		@Override
		public Object deserialize(byte[] bytes) throws SerializationException {
			if (bytes == null || bytes.length == 0) {
				return null;
			}
			try {
				return deserializeNode(reader.readTree(bytes));
			}
			catch (Exception ex) {
				throw new SerializationException("Could not read JSON: %s".formatted(ex.getMessage()), ex);
			}
		}

		private Object deserializeNode(JsonNode node) throws Exception {
			if (node.isArray()) {
				List<Object> result = new ArrayList<>();
				for (JsonNode element : node) {
					result.add(deserializeNode(element));
				}
				return result;
			}

			JsonNode classNode = node.get(TYPE_PROPERTY);
			if (classNode != null && classNode.isString()) {
				return reader.treeToValue(node, Class.forName(classNode.asString()));
			}
			return reader.treeToValue(node, Object.class);
		}

	}

}
