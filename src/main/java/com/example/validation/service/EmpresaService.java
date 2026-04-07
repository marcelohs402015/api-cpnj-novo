package com.example.validation.service;

import com.example.validation.dto.EmpresaRequest;
import org.springframework.stereotype.Service;

@Service
public class EmpresaService {

    public String cadastrar(EmpresaRequest request) {
        return "Empresa cadastrada com sucesso";
    }
}
