package com.whs.securecoding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SecureCodingServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecureCodingServerApplication.class, args);
	}

}
