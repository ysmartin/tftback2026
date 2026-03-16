package es.upm.dit.isst.tftback.common.application;

import java.time.*;

import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.context.annotation.*;

import es.upm.dit.isst.tftback.gestiondefensas.domain.*;
import es.upm.dit.isst.tftback.gestiontfts.domain.*;

@Configuration
public class ApplicationStubConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ReglaRequisitosInscripcion reglaRequisitosInscripcion() {
        return (expediente, matricula, planId) -> true;
    }

    @Bean
    @ConditionalOnMissingBean
    public ReglaRequisitosDefensa reglaRequisitosDefensa() {
        return (expediente, matricula, planId) -> true;
    }

    @Bean
    @ConditionalOnMissingBean
    public CalendarioAcademico calendarioAcademico() {
        return new CalendarioAcademico() {
            @Override
            public boolean programacionAbierta(Convocatoria convocatoria) {
                return true;
            }

            @Override
            public boolean esFechaSesionValida(Convocatoria convocatoria, LocalDate fechaCelebracion) {
                return true;
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public ReglaMatriculaHonor reglaMatriculaHonor() {
        return totalDefensas -> Integer.MAX_VALUE;
    }
}
