package back.mk1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class Mk1backApplication {

    public static void main(String[] args) {
        SpringApplication.run(Mk1backApplication.class, args);
    }

}
