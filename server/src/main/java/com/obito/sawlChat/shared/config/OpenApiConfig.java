package com.obito.sawlChat.shared.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.obito.sawlChat.message.dto.MessageRequest;
import com.obito.sawlChat.websocket.dto.WsEvent;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.models.media.Schema;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenApiCustomizer customOpenAPI() {
		return openAPI -> {
			openAPI.getComponents()
					.addSchemas(
							"MessageRequest",
							resolveSchema(MessageRequest.class))
					.addSchemas("WsEvent", resolveSchema(WsEvent.class));
		};
	}

	private Schema<?> resolveSchema(Class<?> clazz) {
		ResolvedSchema resolved = ModelConverters.getInstance()
				.resolveAsResolvedSchema(new AnnotatedType(clazz));
		return resolved.schema;
	}
}
