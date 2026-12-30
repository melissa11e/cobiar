
package com.cobiar.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequest(

        @NotBlank(message = "Informe seu nome completo.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        @Pattern(regexp = "^[^0-9]*$", message = "O nome não pode conter números.")
        String nome,

        @NotBlank(message = "Informe seu e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        @NotBlank(message = "Informe uma senha.")
        @Size(min = 8, max = 128, message = "A senha deve ter entre 8 e 128 caracteres.")
        String senha,

        @NotBlank(message = "Selecione um perfil de cadastro.")
        String perfil,

        // Dados específicos do cabeleireiro
        @Size(max = 20, message = "O código do salão deve ter no máximo 20 caracteres.")
        String codigoSalao,

        // Dados específicos do administrador
        @Size(max = 150, message = "O nome do salão deve ter no máximo 150 caracteres.")
        String nomeSalao,
        @Size(max = 9, message = "O CEP deve ter no máximo 9 caracteres.")
        String cep,
        @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres.")
        @Pattern(regexp = "^[^0-9]*$", message = "O logradouro não pode conter números.")
        String logradouro,
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
        String numero,
        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres.")
        String complemento,
        @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
        String bairro,
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres.")
        @Pattern(regexp = "^[^0-9]*$", message = "A cidade não pode conter números.")
        String cidade,
        @Size(max = 2, message = "Selecione um estado válido.")
        String estado

) {}
