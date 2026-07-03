package pe.edu.pe.venta_ms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class VentaMsApplication {

	public static void main(String[] args) {
		SpringApplication.run(VentaMsApplication.class, args);
	}

}
