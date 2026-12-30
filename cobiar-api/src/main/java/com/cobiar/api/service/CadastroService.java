package com.cobiar.api.service;

import com.cobiar.api.dto.CadastroRequest;
import com.cobiar.api.entity.Administrador;
import com.cobiar.api.entity.Cabeleireiro;
import com.cobiar.api.entity.Cliente;
import com.cobiar.api.entity.Salao;
import com.cobiar.api.repository.AdministradorRepository;
import com.cobiar.api.repository.CabeleireiroRepository;
import com.cobiar.api.repository.ClienteRepository;
import com.cobiar.api.repository.SalaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class CadastroService {

    private final ClienteRepository clienteRepository;
    private final CabeleireiroRepository cabeleireiroRepository;
    private final AdministradorRepository administradorRepository;
    private final SalaoRepository salaoRepository;
    private final KeycloakAdminService keycloakAdminService;
    private final CodigoSalaoService codigoSalaoService;

    public CadastroService(
            ClienteRepository clienteRepository,
            CabeleireiroRepository cabeleireiroRepository,
            AdministradorRepository administradorRepository,
            SalaoRepository salaoRepository,
            KeycloakAdminService keycloakAdminService,
            CodigoSalaoService codigoSalaoService) {
        this.clienteRepository = clienteRepository;
        this.cabeleireiroRepository = cabeleireiroRepository;
        this.administradorRepository = administradorRepository;
        this.salaoRepository = salaoRepository;
        this.keycloakAdminService = keycloakAdminService;
        this.codigoSalaoService = codigoSalaoService;
    }

    @Transactional
    public String cadastrar(CadastroRequest request) {
        String perfil = request.perfil().trim().toLowerCase(Locale.ROOT);
        String role = switch (perfil) {
            case "cliente" -> "cliente";
            case "cabeleireiro" -> "cabeleireiro";
            case "administrador" -> "adm";
            default -> throw erro(HttpStatus.BAD_REQUEST,
                    "Selecione um perfil de cadastro válido.");
        };

        if (perfil.equals("cabeleireiro")) {
            exigir(request.codigoSalao(), "Informe o código do salão.");
            if (!salaoRepository.existsByCdSalao(request.codigoSalao().trim().toUpperCase(Locale.ROOT))) {
                throw erro(HttpStatus.NOT_FOUND,
                        "Não encontramos um salão com esse código. Confira o código e tente novamente.");
            }
        }
        if (perfil.equals("administrador")) {
            validarDadosSalao(request);
        }

        String nome = request.nome().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String idKeycloak = keycloakAdminService.cadastrarUsuario(
                nome, email, request.senha(), role);

        try {
            switch (perfil) {
                case "cliente" -> {
                    Cliente cliente = new Cliente();
                    cliente.setNmCliente(nome);
                    cliente.setIdKeycloak(idKeycloak);
                    clienteRepository.saveAndFlush(cliente);
                    return "Cadastro de cliente concluído. Você já pode entrar na sua conta.";
                }
                case "cabeleireiro" -> {
                    Cabeleireiro cabeleireiro = new Cabeleireiro();
                    cabeleireiro.setNmCabeleireiro(nome);
                    cabeleireiro.setIdKeycloak(idKeycloak);
                    cabeleireiro.setCdSalao(request.codigoSalao().trim().toUpperCase(Locale.ROOT));
                    cabeleireiroRepository.saveAndFlush(cabeleireiro);
                    return "Cadastro de cabeleireiro concluído. Você já pode entrar na sua conta.";
                }
                case "administrador" -> {
                    Administrador administrador = new Administrador();
                    administrador.setNmAdministrador(nome);
                    administrador.setIdKeycloak(idKeycloak);
                    Administrador salvo = administradorRepository.saveAndFlush(administrador);

                    Salao salao = new Salao();
                    salao.setCdSalao(codigoSalaoService.gerarCodigo());
                    salao.setNmSalao(request.nomeSalao().trim());
                    salao.setCdAdministrador(salvo.getCdAdministrador());
                    salao.setCep(request.cep().trim());
                    salao.setLogradouro(request.logradouro().trim());
                    salao.setNumero(request.numero().trim());
                    salao.setComplemento(vazioParaNull(request.complemento()));
                    salao.setBairro(request.bairro().trim());
                    salao.setCidade(request.cidade().trim());
                    salao.setEstado(request.estado().trim().toUpperCase(Locale.ROOT));
                    salaoRepository.saveAndFlush(salao);
                    return "Cadastro do salão concluído. Seu código de vínculo é "
                            + salao.getCdSalao() + ". Guarde esse código para compartilhar com sua equipe.";
                }
                default -> throw new IllegalStateException("Perfil já validado.");
            }
        } catch (RuntimeException e) {
            try {
                keycloakAdminService.excluirUsuario(idKeycloak);
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw e;
        }
    }

    private void validarDadosSalao(CadastroRequest request) {
        exigir(request.nomeSalao(), "Informe o nome do salão.");
        exigir(request.cep(), "Informe o CEP do salão.");
        exigir(request.logradouro(), "Informe o logradouro do salão.");
        exigir(request.numero(), "Informe o número do endereço.");
        exigir(request.bairro(), "Informe o bairro do salão.");
        exigir(request.cidade(), "Informe a cidade do salão.");
        exigir(request.estado(), "Selecione o estado do salão.");
        if (request.cep().replaceAll("\\D", "").length() != 8) {
            throw erro(HttpStatus.BAD_REQUEST, "Informe um CEP válido com 8 números.");
        }
        if (request.estado().trim().length() != 2) {
            throw erro(HttpStatus.BAD_REQUEST, "Selecione um estado válido.");
        }
    }

    private void exigir(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw erro(HttpStatus.BAD_REQUEST, mensagem);
        }
    }

    private String vazioParaNull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}
