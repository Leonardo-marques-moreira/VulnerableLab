package br.unipar.frameworks.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Nome e obrigatorio")
        @Size(max = 100, message = "Nome deve ter no maximo 100 caracteres")
        String name,
        @NotBlank(message = "Email e obrigatorio")
        @Email(message = "Email invalido")
        String email,
        @NotBlank(message = "Senha e obrigatoria")
        @Size(min = 8, max = 60, message = "Senha deve ter entre 8 e 60 caracteres")
        String password) {
}
