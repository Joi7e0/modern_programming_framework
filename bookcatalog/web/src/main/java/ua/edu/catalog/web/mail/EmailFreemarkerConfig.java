package ua.edu.catalog.web.mail;

import freemarker.template.TemplateExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Окрема конфігурація FreeMarker лише для листів: шаблони лежать у resources/mail-templates/.
 * Сторінки сайту лишаються на Thymeleaf (templates/).
 */
@Configuration
public class EmailFreemarkerConfig {

    @Bean
    public freemarker.template.Configuration freemarkerEmailConfig() {
        freemarker.template.Configuration cfg =
                new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_32);
        cfg.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "/mail-templates/");
        cfg.setDefaultEncoding("UTF-8");
        // помилка в шаблоні -> виняток (а не текст помилки всередині листа)
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);
        return cfg;
    }
}
