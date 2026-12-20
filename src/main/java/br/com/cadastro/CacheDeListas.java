package br.com.cadastro;


import java.time.Duration;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.*;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

// O modo básico continua executando sem Redis.
@Configuration
@Profile("integracoes")
@EnableCaching
public class CacheDeListas {
    @Bean
    RedisCacheConfiguration configuracao(ObjectMapper json) {
        // O tipo explícito permite reconstruir a lista de DTOs sem guardar entidades ou senhas.
        var tipo = json.getTypeFactory().constructCollectionType(List.class, UsuarioResposta.class);
        var conversor = new Jackson2JsonRedisSerializer<List<UsuarioResposta>>(json, tipo);

        // Mesmo sem alterações, uma cópia expira depois de um minuto.
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(1))
                .serializeValuesWith(SerializationPair.fromSerializer(conversor));
    }
}
