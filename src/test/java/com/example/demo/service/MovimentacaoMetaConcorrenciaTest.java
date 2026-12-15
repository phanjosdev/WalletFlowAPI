
package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.MovimentacaoMetaRequest;
import com.example.demo.enums.TipoMovimentacaoMeta;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;
import com.example.demo.repository.MovimentacaoMetaRepository;
import com.example.demo.repository.UsuarioRepository;

@SpringBootTest(properties = {
    "jwt.secret=dGVzdGUtd2FsbGV0Zmxvdy1zZWNyZXQtMzItYnl0ZXM=",
    "jwt.expiration=86400000"
})
class MovimentacaoMetaConcorrenciaTest {

    @Autowired
    private MovimentacaoMetaService service;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MetaFinanceiraRepository metaRepository;

    @Autowired
    private MovimentacaoMetaRepository movimentacaoRepository;

    private Usuario usuario;
    private MetaFinanceira meta;

    @BeforeEach
    void configurarDados() {
        usuario = new Usuario();
        usuario.setNomeUsuario("Usuario Teste");
        usuario.setEmailUsuario(
                "teste-" + UUID.randomUUID() + "@example.com"
        );
        usuario.setSenhaUsuario("senha-ficticia");
        usuario.setDataNascimento(LocalDate.of(2000, 1, 1));

        usuario = usuarioRepository.save(usuario);

        meta = new MetaFinanceira();
        meta.setNomeMeta("Meta de teste concorrente");
        meta.setValorObjetivo(new BigDecimal("1000.00"));
        meta.setUsuario(usuario);

        meta = metaRepository.save(meta);

        MovimentacaoMeta adicao = new MovimentacaoMeta();
        adicao.setValor(new BigDecimal("100.00"));
        adicao.setData(LocalDate.now());
        adicao.setTipoMovimentacao(TipoMovimentacaoMeta.ADICAO);
        adicao.setMetaFinanceira(meta);

        movimentacaoRepository.save(adicao);
    }

    @AfterEach
    void limparDados() {
        if (meta != null) {
            movimentacaoRepository
                    .findByMetaFinanceira(meta)
                    .forEach(movimentacaoRepository::delete);

            metaRepository.delete(meta);
        }

        if (usuario != null) {
            usuarioRepository.delete(usuario);
        }

        SecurityContextHolder.clearContext();
    }

    @Test
    void deveImpedirDuasRetiradasConcorrentesAcimaDoSaldo() throws Exception {

        CountDownLatch prontas = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> primeira = executor.submit(
                    () -> executarRetirada(prontas, iniciar)
            );

            Future<Boolean> segunda = executor.submit(
                    () -> executarRetirada(prontas, iniciar)
            );

            assertTrue(
                    prontas.await(10, TimeUnit.SECONDS),
                    "As duas requisições não ficaram prontas."
            );

            iniciar.countDown();

            boolean resultadoPrimeira =
                    primeira.get(15, TimeUnit.SECONDS);

            boolean resultadoSegunda =
                    segunda.get(15, TimeUnit.SECONDS);

            int aprovadas = 0;

            if (resultadoPrimeira) {
                aprovadas++;
            }

            if (resultadoSegunda) {
                aprovadas++;
            }

            assertEquals(
                    1,
                    aprovadas,
                    "Somente uma retirada deve ser aprovada."
            );

            List<MovimentacaoMeta> movimentacoes =
                    movimentacaoRepository.findByMetaFinanceira(meta);

            List<MovimentacaoMeta> retiradas = movimentacoes.stream()
                    .filter(m -> m.getTipoMovimentacao()
                            == TipoMovimentacaoMeta.RETIRADA)
                    .toList();

            assertEquals(1, retiradas.size());

            BigDecimal saldoFinal = movimentacoes.stream()
                    .map(m -> m.getTipoMovimentacao()
                            == TipoMovimentacaoMeta.ADICAO
                            ? m.getValor()
                            : m.getValor().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            assertEquals(
                    0,
                    saldoFinal.compareTo(new BigDecimal("20.00")),
                    "O saldo final deve ser R$ 20,00."
            );

        } finally {
            iniciar.countDown();
            executor.shutdownNow();
        }
    }

    private boolean executarRetirada(
            CountDownLatch prontas,
            CountDownLatch iniciar) throws InterruptedException {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        usuario.getIdUsuario(),
                        null,
                        List.of()
                )
        );

        try {
            prontas.countDown();

            if (!iniciar.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Tempo limite aguardando início das requisições."
                );
            }

            MovimentacaoMetaRequest request =
                    new MovimentacaoMetaRequest();

            request.setValor(new BigDecimal("80.00"));
            request.setData(LocalDate.now());
            request.setTipoMovimentacao(
                    TipoMovimentacaoMeta.RETIRADA
            );

            service.criarMovimentacao(meta.getIdMeta(), request);

            return true;

        } catch (RuntimeException e) {
            return false;

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
