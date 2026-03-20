package dev.gui.moto_stock.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI motoStockOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Moto Stock API")
                        .description("API completa para gerenciamento de estoque, catálogo e vendas de motopeças.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Guilherme")
                                .email("guilhermefreires10@gmail.com")));
    }
}