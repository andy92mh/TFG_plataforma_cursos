package com.tfg.cursos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest(properties = {
		"app.h2.tcp.enabled=false"
})
public class CursosApplicationTests {

	@Test
	void contextLoads() {
	}

}
