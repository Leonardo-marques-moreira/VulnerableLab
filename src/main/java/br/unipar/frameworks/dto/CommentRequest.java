package br.unipar.frameworks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Texto do comentario e obrigatorio")
        @Size(max = 500, message = "Comentario deve ter no maximo 500 caracteres")
        @Pattern(regexp = "^[^<>]*$", message = "Comentario nao pode conter tags HTML")
        String text,
        @NotNull(message = "Produto e obrigatorio")
        Long productId) {
}
