package com.ucsal.ted_api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.boot.context.properties.ConfigurationPropertiesScan
public class TedApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(TedApiGatewayApplication.class, args);
	}

}
