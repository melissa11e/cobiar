package com.cobiar.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SalaoRequest(
        @NotBlank(message = "Informe o nome do salÃ£o.")
        @Size(max = 150, message = "O nome do salÃ£o deve ter no mÃ¡ximo 150 caracteres.")
        String nmSalao,

        @NotBlank(message = "Informe o CEP do salÃ£o.")
        @Size(max = 9, message = "O CEP deve ter no mÃ¡ximo 9 caracteres.")
        String cep,

        @NotBlank(message = "Informe o logradouro do salÃ£o.")
        @Size(max = 150, message = "O logradouro deve ter no mÃ¡ximo 150 caracteres.")
        @Pattern(regexp = "^[^0-9]*$", message = "O logradouro nÃ£o pode conter nÃºmeros.")
        String logradouro,

        @NotBlank(message = "Informe o nÃºmero do endereÃ§o.")
        @Size(max = 20, message = "O nÃºmero deve ter no mÃ¡ximo 20 caracteres.")
        String numero,

        @Size(max = 100, message = "O complemento deve ter no mÃ¡ximo 100 caracteres.")
        String complemento,

        @NotBlank(message = "Informe o bairro do salÃ£o.")
        @Size(max = 100, message = "O bairro deve ter no mÃ¡ximo 100 caracteres.")
        String bairro,

        @NotBlank(message = "Informe a cidade do salÃ£o.")
        @Size(max = 100, message = "A cidade deve ter no mÃ¡ximo 100 caracteres.")
        @Pattern(regexp = "^[^0-9]*$", message = "A cidade nÃ£o pode conter nÃºmeros.")
        String cidade,

        @NotBlank(message = "Selecione o estado do salÃ£o.")
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "Selecione um estado vÃ¡lido.")
        String estado
) {}
