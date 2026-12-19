package com.devtec.stages.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    //declaration d'un object clock géré par spring
    @Bean
    public Clock clock() {
    	// return une horloge base date heur de systéme 
        return Clock.systemDefaultZone();
    }


    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info().title("DevTec — API Gestion des stages")
                        .version("1.0.0")
                        .description("TP Génie Logiciel LFI3 — FSEGS. Connectez-vous via POST /api/auth/login, "
                                + "puis cliquez sur « Authorize » et collez le jeton."))
                //declaration de mecanisme authentfication JWT
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                // dit a qwagger dutiliser ce mecanisme de sécurité 
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
