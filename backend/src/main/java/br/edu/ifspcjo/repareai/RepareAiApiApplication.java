// Inicia o Spring Boot e carrega os componentes da API.
package br.edu.ifspcjo.repareai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// A anotação ativa a configuração automática e a descoberta dos componentes nos pacotes da aplicação.
@SpringBootApplication
public class RepareAiApiApplication {

    // O método main entrega ao Spring os argumentos usados para iniciar o servidor.
    public static void main(String[] args) {
        SpringApplication.run(RepareAiApiApplication.class, args);
    }
}
