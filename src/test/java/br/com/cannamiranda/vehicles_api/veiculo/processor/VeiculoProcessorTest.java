package br.com.cannamiranda.vehicles_api.veiculo.processor;

import br.com.cannamiranda.vehicles_api.exceptions.PlacaRepetidaException;
import br.com.cannamiranda.vehicles_api.exceptions.VeiculoInexistente;
import br.com.cannamiranda.vehicles_api.veiculo.model.DadosVeiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.RelatorioMarcas;
import br.com.cannamiranda.vehicles_api.veiculo.model.TipoVeiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.Veiculo;
import br.com.cannamiranda.vehicles_api.veiculo.repository.VeiculoRepository;
import br.com.cannamiranda.vehicles_api.veiculo.service.ConversorMoedaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeiculoProcessorTest {

    @InjectMocks
    private VeiculoProcessor processor;

    @Mock
    private VeiculoRepository repository;

    @Mock
    private ConversorMoedaService conversorMoedaService;

    private DadosVeiculo sampleDadosVeiculo(String moeda) {
        return new DadosVeiculo(
                "ABC1D23",
                "9BWZZZ377VT004251",
                "Civic",
                "Honda",
                2024,
                15000,
                TipoVeiculo.CARRO,
                10000.0,
                true,
                null,
                moeda
        );
    }

    private Veiculo sampleVeiculo(Long id, String moeda) {
        Veiculo v = new Veiculo(sampleDadosVeiculo(moeda));
        v.setId(id);
        return v;
    }

    @Test
    void buscarVeiculoPorId_retornaOkQuandoExiste() {
        Veiculo veiculo = sampleVeiculo(1L, "USD");
        when(repository.findById(1L)).thenReturn(Optional.of(veiculo));

        ResponseEntity<Veiculo> resp = processor.buscarVeiculoPorId(1L);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertSame(veiculo, resp.getBody());
    }

    @Test
    void buscarVeiculoPorId_lancaExcecaoQuandoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(VeiculoInexistente.class, () -> processor.buscarVeiculoPorId(99L));
    }

    @Test
    void adicionarVeiculo_convertePrecoESalvaQuandoMoedaNaoUsd() {
        DadosVeiculo dados = sampleDadosVeiculo("BRL");
        when(repository.findByPlaca("ABC1D23")).thenReturn(null);
        when(conversorMoedaService.obtemCotacaoDoDolar()).thenReturn(0.2);
        when(repository.save(any(Veiculo.class))).thenAnswer(inv -> {
            Veiculo saved = inv.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        Veiculo criado = processor.adicionarVeiculo(dados);

        assertEquals(42L, criado.getId());
        assertEquals(2000.0, criado.getPreco());
        assertEquals("USD", criado.getMoeda());
        assertNotNull(criado.getUltimaAtualizacao());
        verify(conversorMoedaService).obtemCotacaoDoDolar();
        verify(repository).save(any(Veiculo.class));
    }

    @Test
    void adicionarVeiculo_lancaExcecaoQuandoPlacaDuplicada() {
        DadosVeiculo dados = sampleDadosVeiculo("USD");
        when(repository.findByPlaca("ABC1D23")).thenReturn(sampleVeiculo(1L, "USD"));

        assertThrows(PlacaRepetidaException.class, () -> processor.adicionarVeiculo(dados));
        verify(repository, never()).save(any());
    }

    @Test
    void atualizarVeiculoCompleto_aplicaIdDoPathESalva() {
        Veiculo existente = sampleVeiculo(10L, "USD");
        Veiculo payload = sampleVeiculo(999L, "USD");
        when(repository.findById(10L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Veiculo.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<Veiculo> resp = processor.atualizarVeiculoCompleto(10L, payload);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertEquals(10L, resp.getBody().getId());
        verify(repository).save(payload);
    }

    @Test
    void desativarVeiculo_fazSoftDeleteERetornaNoContent() {
        Veiculo existente = sampleVeiculo(7L, "USD");
        when(repository.findById(7L)).thenReturn(Optional.of(existente));

        ResponseEntity<Object> resp = processor.desativarVeiculo(7L);

        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
        assertFalse(existente.getAtivo());
        verify(repository).save(existente);
    }

    @Test
    void desativarVeiculo_lancaExcecaoQuandoNaoExiste() {
        when(repository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(VeiculoInexistente.class, () -> processor.desativarVeiculo(77L));
    }

    @Test
    void obterRelatorioVeiculosPorMarca_retornaListaOuNull() {
        List<RelatorioMarcas> esperado = List.of(new RelatorioMarcas("Honda", 3L));
        when(repository.relatorioDeVeiculosPorMarca()).thenReturn(esperado);

        assertEquals(esperado, processor.obterRelatorioVeiculosPorMarca());

        when(repository.relatorioDeVeiculosPorMarca()).thenReturn(List.of());
        assertNull(processor.obterRelatorioVeiculosPorMarca());
    }
}
