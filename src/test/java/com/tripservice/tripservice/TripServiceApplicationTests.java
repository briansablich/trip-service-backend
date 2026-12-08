package com.tripservice.tripservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class TripServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
