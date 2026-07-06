package com.sucursales;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void mainMethodRuns() {
        Application.main(new String[]{});
    }
}
