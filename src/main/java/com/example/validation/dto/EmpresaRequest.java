package com.example.validation.dto;

import com.example.validation.annotation.CNPJ;
import jakarta.validation.constraints.NotBlank;

public record EmpresaRequest(
        @NotBlank(message = "nome e obrigatorio")
        String nome,
        @NotBlank(message = "cnpj e obrigatorio")
        @CNPJ
        String cnpj
) {
}
