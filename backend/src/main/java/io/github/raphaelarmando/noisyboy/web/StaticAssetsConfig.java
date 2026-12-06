package io.github.raphaelarmando.noisyboy.web;

import java.time.Duration;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// O Vite põe um hash do conteúdo no nome de cada arquivo de /assets, então um conteúdo novo
// sempre tem nome novo e o arquivo antigo pode ficar um ano no cache do navegador.
@Configuration
class StaticAssetsConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/assets/**")
			.addResourceLocations("classpath:/static/assets/")
			.setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
			.setUseLastModified(false);
	}

}
