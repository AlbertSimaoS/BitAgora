package com.ifsp.plataforma;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsservico forum-service: Bounded Context Forum extraido do monolito.
 * As camadas (controller, service, repository, domain, dto, exception) foram movidas
 * sem alteracao de logica, mantendo os mesmos pacotes com.ifsp.plataforma.forum.*.
 */
@SpringBootApplication
public class ForumServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ForumServiceApplication.class, args);
    }
}
