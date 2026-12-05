package br.com.cadernodetreino.api.auth.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrarRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email @Size(max = 255) String email,
        // bcrypt ignora o que passa de 72 bytes, então limitamos aqui
        @NotBlank @Size(min = 8, max = 72) String senha) {
}
