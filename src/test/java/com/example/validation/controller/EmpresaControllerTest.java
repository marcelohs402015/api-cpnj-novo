package com.example.validation.controller;

import com.example.validation.service.EmpresaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = EmpresaController.class)
class EmpresaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmpresaService empresaService;

    @Test
    void shouldReturnCreatedWhenRequestIsValid() throws Exception {
        given(empresaService.cadastrar(any())).willReturn("Empresa cadastrada com sucesso");
        String payload = """
                {
                  "nome": "Empresa XPTO",
                  "cnpj": "11.222.333/0001-81"
                }
                """;
        mockMvc.perform(post("/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensagem").value("Empresa cadastrada com sucesso"));
    }

    @Test
    void shouldReturnBadRequestWhenCnpjIsInvalid() throws Exception {
        String payload = """
                {
                  "nome": "Empresa XPTO",
                  "cnpj": "11.222.333/0001-82"
                }
                """;
        mockMvc.perform(post("/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erros[0].campo").value("cnpj"));
    }
}
