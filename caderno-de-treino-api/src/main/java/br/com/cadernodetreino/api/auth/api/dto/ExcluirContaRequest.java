package br.com.cadernodetreino.api.auth.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Pede a senha de novo: excluir a conta é irreversível, um token roubado não deve bastar. */
public record ExcluirContaRequest(@NotBlank String senha) {
}
