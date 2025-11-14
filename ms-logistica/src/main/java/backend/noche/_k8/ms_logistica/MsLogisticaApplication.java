package backend.noche._k8.ms_logistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "backend.noche._k8.ms_logistica.entidades")
@EnableJpaRepositories(basePackages = "backend.noche._k8.ms_logistica.repositorios")
public class MsLogisticaApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsLogisticaApplication.class, args);
	}

}
