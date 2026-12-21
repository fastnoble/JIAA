package com.benjamin.jiaa.jiaa;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

class JiaaApplicationTest {

    @Test
    void mainStartsSpringApplication() {
        String[] args = {"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            JiaaApplication.main(args);
            spring.verify(() -> SpringApplication.run(JiaaApplication.class, args));
        }
    }

    @Test
    void initCompletes() {
        new JiaaApplication().init();
    }
}
