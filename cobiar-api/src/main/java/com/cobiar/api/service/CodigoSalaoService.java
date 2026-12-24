package com.cobiar.api.service;

import com.cobiar.api.repository.SalaoRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class CodigoSalaoService {

    private final SalaoRepository salaoRepository;
    private final SecureRandom random = new SecureRandom();

    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int TAMANHO_CODIGO = 10;

    public CodigoSalaoService(SalaoRepository salaoRepository) {
        this.salaoRepository = salaoRepository;
    }

    public String gerarCodigo() {

        String codigo;

        do {
            codigo = gerarCodigoAleatorio();
        } while (salaoRepository.existsByCdSalao(codigo));

        return codigo;
    }

    private String gerarCodigoAleatorio() {

        StringBuilder codigo = new StringBuilder(TAMANHO_CODIGO);

        for (int i = 0; i < TAMANHO_CODIGO; i++) {
            int indice = random.nextInt(CARACTERES.length());
            codigo.append(CARACTERES.charAt(indice));
        }

        return codigo.toString();
    }
}