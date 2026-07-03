package pe.edu.ms.sales_systems.configs;


import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "shalom CRUD", version = "1.1.0", description = "this is a CRUD from management university"
        )
)
public class OpenApiConfig {
}
