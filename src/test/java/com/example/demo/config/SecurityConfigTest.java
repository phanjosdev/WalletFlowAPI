package com.example.demo.config;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.dto.ReceitaResponse;
import com.example.demo.security.JwtService;
import com.example.demo.service.ReceitaService;

@SpringBootTest(properties = {
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "jwt.expiration=86400000"
})
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ReceitaService receitaService;

    @Test
    void devePermitirAcessoAoLoginSemToken() throws Exception {

        mockMvc.perform(post("/api/walletflow/auth/login")
                .contentType("application/json")
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devePermitirCadastroSemToken() throws Exception {

        mockMvc.perform(post("/api/walletflow/usuarios")
                .contentType("application/json")
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveBloquearRotaProtegidaSemToken() throws Exception {

        mockMvc.perform(get("/api/walletflow/receitas"))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(receitaService);
    }

    @Test
    void deveBloquearRotaProtegidaComTokenInvalido() throws Exception {

        mockMvc.perform(get("/api/walletflow/receitas")
                .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(receitaService);
    }

    @Test
    void devePermitirAcessoComTokenValido() throws Exception {

        String token = jwtService.gerarToken(1);

        when(receitaService.listarReceitas())
                .thenReturn(List.<ReceitaResponse>of());

        mockMvc.perform(get("/api/walletflow/receitas")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(receitaService).listarReceitas();
    }

    @Test
    void deveManterRotasProtegidasQuandoTokenEstiverAusente()
            throws Exception {

        mockMvc.perform(post("/api/walletflow/receitas")
                .contentType("application/json")
                .content("{}"))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(receitaService);
    }
}
 
