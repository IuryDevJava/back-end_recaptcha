package com.iurydev.recaptcha.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Define o caminho da pasta onde os áudios serão salvos
        String uploadPath = Paths.get("uploads/audio").toFile().getAbsolutePath();

        // Mapeia a URL /audio/** para a pasta no disco
        registry.addResourceHandler("/audio/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}
