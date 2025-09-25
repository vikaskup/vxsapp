package com.example.vxscom.admin;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAdminServer
public class VxscomAdminApplication {
	public static void main(String[] args) {
		SpringApplication.run(VxscomAdminApplication.class, args);
	}
}
