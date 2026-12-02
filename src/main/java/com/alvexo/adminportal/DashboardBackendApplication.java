package com.alvexo.adminportal;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DashboardBackendApplication {

	public static void main(String[] args) {
		// The server JVM runs in UTC; saved times (created at, audit) must be Indian time,
		// the same as the booking API.
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(DashboardBackendApplication.class, args);
	}

}
