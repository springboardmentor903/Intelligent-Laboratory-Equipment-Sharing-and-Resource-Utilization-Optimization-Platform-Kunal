
package com.labresource.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class LabResourcePlatformApplication {

	public static void main(String[] args) {

		String configuredTimeZone = System.getenv("APP_TIME_ZONE");

		if (configuredTimeZone == null
				|| configuredTimeZone.isBlank()) {
			configuredTimeZone = "Asia/Kolkata";
		}

		TimeZone.setDefault(
				TimeZone.getTimeZone(
						ZoneId.of(configuredTimeZone)
				)
		);

		SpringApplication.run(
				LabResourcePlatformApplication.class,
				args
		);
	}
}
