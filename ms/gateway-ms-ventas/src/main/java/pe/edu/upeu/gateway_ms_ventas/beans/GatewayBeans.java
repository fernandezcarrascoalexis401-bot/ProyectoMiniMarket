package pe.edu.upeu.gateway_ms_ventas.beans;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import pe.edu.upeu.gateway_ms_ventas.filters.AuthFilter;

@Configuration
public class GatewayBeans {

    private final AuthFilter authFilter;

    public GatewayBeans(AuthFilter authFilter) {
        this.authFilter = authFilter;
    }

    @Bean
    @Profile("eureka-off")
    public RouteLocator routeLocatorEurekaOff(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(route -> route
                        .path("/cliente/**")
                        .filters(f -> f.rewritePath("/cliente/(?<segment>.*)", "/cliente/${segment}"))
                        .uri("http://localhost:8084"))
                .route(route -> route
                        .path("/venta/**")
                        .filters(f -> f.rewritePath("/venta/(?<segment>.*)", "/venta/${segment}"))
                        .uri("http://localhost:8086"))
                .route(route -> route
                        .path("/producto/**")
                        .filters(f -> f.rewritePath("/producto/(?<segment>.*)", "/producto/${segment}"))
                        .uri("http://localhost:8085"))
                .route(route -> route
                        .path("/ms-auth/**")
                        .filters(f -> f.rewritePath("/ms-auth/(?<segment>.*)", "/ms-auth/${segment}"))
                        .uri("http://localhost:3030"))
                .build();
    }

    @Bean
    @Profile("eureka-on")
    public RouteLocator routeLocatorEurekaOn(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(route -> route
                        .path("/cliente/**")
                        .filters(f -> f.rewritePath("/cliente/(?<segment>.*)", "/cliente/${segment}"))
                        .uri("lb://ms-cliente"))
                .route(route -> route
                        .path("/venta/**")
                        .filters(f -> f.rewritePath("/venta/(?<segment>.*)", "/venta/${segment}"))
                        .uri("lb://venta-ms"))
                .route(route -> route
                        .path("/producto/**")
                        .filters(f -> f.rewritePath("/producto/(?<segment>.*)", "/producto/${segment}"))
                        .uri("lb://ms-producto"))
                .route(route -> route
                        .path("/ms-auth/**")
                        .filters(f -> f.rewritePath("/ms-auth/(?<segment>.*)", "/ms-auth/${segment}"))
                        .uri("lb://ms-auth"))
                .build();
    }

    @Bean
    @Profile("oauth2")
    public RouteLocator routeLocatorOauth2(RouteLocatorBuilder builder) {
        return builder.routes()
                // FIX: ms-auth va PRIMERO y SIN AuthFilter (si no, el login nunca pasa)
                .route(route -> route
                        .path("/ms-auth/**")
                        .filters(f -> f.rewritePath("/ms-auth/(?<segment>.*)", "/ms-auth/${segment}"))
                        .uri("http://ms-auth:3030"))
                .route(route -> route
                        .path("/cliente/**")
                        .filters(f -> f
                                .rewritePath("/cliente/(?<segment>.*)", "/cliente/${segment}")
                                .filter(this.authFilter))
                        .uri("http://ms-cliente:8084"))
                .route(route -> route
                        .path("/venta/**")
                        .filters(f -> f
                                .rewritePath("/venta/(?<segment>.*)", "/venta/${segment}")
                                .filter(this.authFilter))
                        .uri("http://venta-ms:8086"))        // FIX: nombre correcto del contenedor
                .route(route -> route
                        .path("/producto/**")
                        .filters(f -> f
                                .rewritePath("/producto/(?<segment>.*)", "/producto/${segment}")
                                .filter(this.authFilter))
                        .uri("http://ms-producto:8085"))
                .build();
    }
}