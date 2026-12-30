package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import tn.esprit.autoloc.service.IReservationService;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("demo")
class AutolocApiApplicationTests {

    @Autowired
    private IReservationService reservationService;

    @Test
    void contextLoads() {
        assertThat(reservationService).isNotNull();
    }

    @Test
    void serviceIsInterceptedByAop() {
        assertThat(AopUtils.isAopProxy(reservationService)).isTrue();
    }

}
