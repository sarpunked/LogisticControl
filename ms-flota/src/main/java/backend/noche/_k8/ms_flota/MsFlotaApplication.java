package backend.noche._k8.ms_flota;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "backend.noche._k8.ms_flota.entidades")
@EnableJpaRepositories(basePackages = "backend.noche._k8.ms_flota.repository")
public class MsFlotaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsFlotaApplication.class, args);
    }
}
