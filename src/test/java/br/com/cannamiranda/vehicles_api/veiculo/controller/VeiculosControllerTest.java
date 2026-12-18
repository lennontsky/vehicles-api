package br.com.cannamiranda.vehicles_api.veiculo.controller;

import br.com.cannamiranda.vehicles_api.veiculo.model.Veiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.DadosVeiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.RelatorioMarcas;
import br.com.cannamiranda.vehicles_api.veiculo.processor.VeiculoProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeiculosControllerTest {

    @InjectMocks
    private VeiculosController controller;

    @Mock
    private VeiculoProcessor processor;

    private Veiculo sampleVeiculo;

    @BeforeEach
    void setUp() {
        sampleVeiculo = mock(Veiculo.class);
    }

    @Test
    void consultaTodosVeiculos_devePassarFiltrosParaProcessor() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<List<Veiculo>> page = new PageImpl<>(List.of(List.of(sampleVeiculo)));
        ResponseEntity<Page<List<Veiculo>>> expected = ResponseEntity.ok(page);

        when(processor.buscarVeiculos(eq(pageable), anyMap())).thenReturn(expected);

        ResponseEntity<Page<List<Veiculo>>> resp = controller.consultaTodosVeiculos(
                pageable, "1000", "20000"
        );

        assertSame(expected, resp);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, String>> captor = ArgumentCaptor.forClass(Map.class);
        verify(processor, times(1)).buscarVeiculos(eq(pageable), captor.capture());
        Map<String, String> filtros = captor.getValue();
        assertEquals("1000", filtros.get("valorMinimo"));
        assertEquals("20000", filtros.get("valorMaximo"));
    }

    @Test
    void consultaTodosVeiculos_semFiltros_devePassarMapaVazio() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<List<Veiculo>> page = new PageImpl<>(List.of(List.of(sampleVeiculo)));
        ResponseEntity<Page<List<Veiculo>>> expected = ResponseEntity.ok(page);

        when(processor.buscarVeiculos(eq(pageable), anyMap())).thenReturn(expected);

        ResponseEntity<Page<List<Veiculo>>> resp = controller.consultaTodosVeiculos(
                pageable, null, null
        );

        assertSame(expected, resp);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, String>> captor = ArgumentCaptor.forClass(Map.class);
        verify(processor).buscarVeiculos(eq(pageable), captor.capture());
        Map<String, String> filtros = captor.getValue();
        assertTrue(filtros.isEmpty());
    }

    @Test
    void detalhesVeiculo_delegatesToProcessor() {
        Long id = 42L;
        ResponseEntity<Veiculo> expected = ResponseEntity.ok(sampleVeiculo);
        when(processor.buscarVeiculoPorId(id)).thenReturn(expected);

        ResponseEntity<Veiculo> resp = controller.detalhesVeiculo(id);

        assertSame(expected, resp);
        verify(processor).buscarVeiculoPorId(id);
    }

    @Test
    void adicionarVeiculo_constroiUriComIdGeradoEDelegatesToProcessor() {
        DadosVeiculo dados = mock(DadosVeiculo.class);
        when(sampleVeiculo.getId()).thenReturn(42L);
        when(processor.adicionarVeiculo(dados)).thenReturn(sampleVeiculo);

        ResponseEntity<Veiculo> resp = controller.adicionarVeiculo(dados, UriComponentsBuilder.newInstance());

        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertSame(sampleVeiculo, resp.getBody());
        assertNotNull(resp.getHeaders().getLocation());
        assertEquals("/veiculos/42", resp.getHeaders().getLocation().toString());
        verify(processor).adicionarVeiculo(dados);
    }

    @Test
    void atualizarVeiculoCompletamente_delegatesComPathIdParaProcessor() {
        Long id = 10L;
        Veiculo toUpdate = sampleVeiculo;
        Veiculo updated = sampleVeiculo;
        ResponseEntity<Veiculo> expected = ResponseEntity.ok(updated);

        when(processor.atualizarVeiculoCompleto(id, toUpdate)).thenReturn(expected);

        ResponseEntity<Veiculo> resp = controller.atualizarVeiculoCompletamente(id, toUpdate);

        assertSame(expected, resp);
        verify(processor).atualizarVeiculoCompleto(id, toUpdate);
    }

    @Test
    void atualizarVeiculoParcialmente_delegatesToProcessor() {
        Veiculo toUpdate = sampleVeiculo;
        Veiculo updated = sampleVeiculo;
        ResponseEntity<Veiculo> expected = ResponseEntity.ok(updated);

        when(processor.atualizarVeiculoParcial(toUpdate)).thenReturn(expected);

        ResponseEntity<Veiculo> resp = controller.atualizarVeiculoParcialmente(toUpdate);

        assertSame(expected, resp);
        verify(processor).atualizarVeiculoParcial(toUpdate);
    }

    @Test
    void deletarVeiculo_delegatesToProcessor() {
        Long id = 7L;
        ResponseEntity<?> expected = ResponseEntity.noContent().build();
        when(processor.desativarVeiculo(id)).thenReturn((ResponseEntity<Object>) expected);

        ResponseEntity<?> resp = controller.deletarVeiculo(id);

        assertSame(expected, resp);
        verify(processor).desativarVeiculo(id);
    }
}