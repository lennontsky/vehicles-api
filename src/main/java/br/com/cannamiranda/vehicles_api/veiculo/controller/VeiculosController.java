package br.com.cannamiranda.vehicles_api.veiculo.controller;


import br.com.cannamiranda.vehicles_api.veiculo.model.RelatorioMarcas;
import br.com.cannamiranda.vehicles_api.veiculo.processor.VeiculoProcessor;
import br.com.cannamiranda.vehicles_api.veiculo.model.Veiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.DadosVeiculo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/veiculos")

public class VeiculosController {

    @Autowired
    private VeiculoProcessor processor;

    @GetMapping
    @Operation(summary = "Lista todos os veiculos cadastrados no banco de dados", description = "Retorna json com todos os veículos cadastrados no banco de dados, com paginação e filtros opcionais.")
    public ResponseEntity<Page<List<Veiculo>>> consultaTodosVeiculos(@PageableDefault(size = 10) Pageable pageable,
                                                                     @RequestParam(required = false) String valorMinimo,
                                                                     @RequestParam(required = false) String valorMaximo) {
                                                                     // Todo: issue #7 Melhorias no sistema de filtros
                                                                     //@RequestParam(required = false) String cor,
                                                                     //@RequestParam(required = false) String marca,
                                                                     //@RequestParam(required = false) String ano) {

        Map<String, String> filtros = new java.util.HashMap<>();
        if (valorMinimo != null) filtros.put("valorMinimo", valorMinimo);
        if (valorMaximo != null) filtros.put("valorMaximo", valorMaximo);

        /*
        Todo: issue #7 Melhorias no sistema de filtros
            if (cor != null) filtros.put("cor", cor);
            if (marca != null) filtros.put("marca", marca);
            if (ano != null) filtros.put("ano", ano);
        */

        log.debug("Received vehicle query filters: {}", filtros);

        return processor.buscarVeiculos(pageable, filtros);
    }


    @GetMapping("/{id}")
    @Operation(summary = "Obtem dados do veiculo a partir do ID.", description = "Retorna os detalhes de um veículo específico com base no ID fornecido.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Veículo encontrado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    })
    public ResponseEntity<Veiculo> detalhesVeiculo(@PathVariable Long id) {
        return processor.buscarVeiculoPorId(id);
    }

    @GetMapping("/relatorios/por-marca")
    @Operation(summary = "Relatório de veículos por marca", description = "Gera um relatório informando o total de veiculos de cada marca.")
    public List<RelatorioMarcas> relatorioVeiculosPorMarca() {
       return processor.obterRelatorioVeiculosPorMarca();
    }

    @PostMapping
    @Transactional
    @Operation(summary = "Adiciona novo veiculo", description = "Recebe os dados de um novo veículo e o adiciona ao sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Veículo cadastrado com sucesso")
    })
    public ResponseEntity<Veiculo> adicionarVeiculo(@RequestBody @Valid DadosVeiculo dadosVeiculo, UriComponentsBuilder uriComponentsBuilder) {
        Veiculo veiculoCriado = processor.adicionarVeiculo(dadosVeiculo);
        var uri = uriComponentsBuilder.path("/veiculos/{id}").buildAndExpand(veiculoCriado.getId()).toUri();
        return ResponseEntity.created(uri).body(veiculoCriado);
    }


    @PutMapping("/{id}")
    @Transactional
    @Operation(summary = "Atualiza completamente um veículo", description = "Atualiza todos os campos de um veículo existente pelo ID.")
    public ResponseEntity<Veiculo> atualizarVeiculoCompletamente(@PathVariable Long id, @RequestBody @Valid Veiculo veiculo) {
        return processor.atualizarVeiculoCompleto(id, veiculo);
    }

    @PatchMapping
    @Transactional
    @Operation(summary = "Atualiza parcialmente um veículo", description = "Atualiza os campos kilometragem, ativo, preco e moeda de um veiculo existente.")
    public ResponseEntity<Veiculo> atualizarVeiculoParcialmente(@RequestBody @Valid Veiculo veiculo) {
        return processor.atualizarVeiculoParcial(veiculo);
    }


    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "Realiza soft delete de um veículo.", description = "Recebe id do veículo e altera o status do mesmo para false.")
    public ResponseEntity deletarVeiculo(@PathVariable Long id) {
        return processor.desativarVeiculo(id);
    }


}
