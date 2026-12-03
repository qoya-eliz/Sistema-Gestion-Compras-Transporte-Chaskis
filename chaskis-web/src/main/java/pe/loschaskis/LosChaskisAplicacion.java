package pe.loschaskis;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import pe.loschaskis.configuracion.PropiedadesEmpresa;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(PropiedadesEmpresa.class)
public class LosChaskisAplicacion {

    public static void main(String[] args) {
        // Todo el sistema trabaja con la hora de Lima
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
        SpringApplication.run(LosChaskisAplicacion.class, args);
    }
}
