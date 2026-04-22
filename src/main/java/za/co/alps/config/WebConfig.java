package za.co.alps.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves the uploads/ directory as static resources so that files stored
 * on disk (application documents, signatures, register signatures, etc.)
 * can be served at /uploads/** URLs.
 *
 * Security note: The /uploads/** path is permitted in SecurityConfig so
 * admin pages can display documents and signature images inline without
 * requiring a JWT Authorization header (which is impossible for img src
 * and anchor href targets that open in a new tab).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /uploads/** URL to the uploads/ directory on disk
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
