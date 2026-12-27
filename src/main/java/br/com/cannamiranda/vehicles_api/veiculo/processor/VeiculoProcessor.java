package br.com.cannamiranda.vehicles_api.veiculo.processor;

import br.com.cannamiranda.vehicles_api.exceptions.PlacaRepetidaException;
import br.com.cannamiranda.vehicles_api.exceptions.VeiculoInexistente;
import br.com.cannamiranda.vehicles_api.veiculo.model.DadosVeiculo;
import br.com.cannamiranda.vehicles_api.veiculo.model.RelatorioMarcas;
import br.com.cannamiranda.vehicles_api.veiculo.model.Veiculo;
import br.com.cannamiranda.vehicles_api.veiculo.repository.VeiculoRepository;
import br.com.cannamiranda.vehicles_api.veiculo.service.ConversorMoedaService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
@Service
public class VeiculoProcessor {

    @Autowired
    VeiculoRepository repository;

    @Autowired
    ConversorMoedaService conversorMoedaService;

    public ResponseEntity<Veiculo> buscarVeiculoPorId(Long id) {
        var veiculoOptional = repository.findById(id);
        if (veiculoOptional.isPresent()) {
            return ResponseEntity.ok(veiculoOptional.get());
        } else {
            String msg = "Veículo com ID " + id + " não encontrado.";
            log.warn("Vehicle lookup failed: {}", msg);
           throw new VeiculoInexistente(msg);
        }
    }


    public ResponseEntity<Page<List<Veiculo>>> buscarVeiculos(@Parameter(hidden = true) Pageable pageable, Map<String, String> filtros) {

        log.debug("Searching vehicles with filters: {}", filtros);

        if( filtros != null && filtros.containsKey("valorMinimo") && filtros.containsKey("valorMaximo")) {
            Double valorMinimo = Double.valueOf(filtros.get("valorMinimo"));
            Double valorMaximo = Double.valueOf(filtros.get("valorMaximo"));
            var page = repository.findByPrecoBetween(valorMinimo, valorMaximo, pageable);
            return ResponseEntity.ok(page);
        }

        else{
            var page = repository.findAll(pageable).map(veiculo -> List.of(veiculo));
            return ResponseEntity.ok(page);
        }


    }

    public ResponseEntity<Veiculo> atualizarVeiculoCompleto(Long id, @Valid Veiculo veiculo) {

        buscarVeiculoNoBanco(id);
        veiculo.setId(id);

        if (veiculo.precisaAtualizarCotacaoDoPreco()) {
            Double valorEmDolar = conversorMoedaService.obtemCotacaoDoDolar() * veiculo.getPreco();
            veiculo.setPreco(valorEmDolar);
            veiculo.setMoeda("USD");
            veiculo.setUltimaAtualizacao(LocalDateTime.now());
        }

        log.info("Updating vehicle in database: id={}", id);
        return ResponseEntity.ok(repository.save(veiculo));

    }

    public Veiculo adicionarVeiculo(@Valid DadosVeiculo dadosVeiculo) {

        var veiculoExistente = repository.findByPlaca(dadosVeiculo.placa());
        if (veiculoExistente != null) {
            throw new PlacaRepetidaException(dadosVeiculo.placa());
        }

        var novoVeiculo = new Veiculo(dadosVeiculo);
        if (novoVeiculo.precisaAtualizarCotacaoDoPreco()) {
            Double valorEmDolar = conversorMoedaService.obtemCotacaoDoDolar() * dadosVeiculo.preco();
            novoVeiculo.setPreco(valorEmDolar);
            novoVeiculo.setMoeda("USD");
            novoVeiculo.setUltimaAtualizacao(LocalDateTime.now());
        }

        return repository.save(novoVeiculo);

    }

    public ResponseEntity<Object> desativarVeiculo(Long id) {

        Optional<Veiculo> veiculo = repository.findById(id);

        if(veiculo.isPresent()){
            var veiculoExistente = veiculo.get();
            veiculoExistente.setAtivo(false);

            repository.save(veiculoExistente);
            log.info("Soft-deleted vehicle: id={}", id);

            return ResponseEntity.noContent().build();

        } else {
            throw new VeiculoInexistente("Veículo com ID " + id + " não encontrado.");
        }

    }

        public List<RelatorioMarcas> obterRelatorioVeiculosPorMarca() {

            List<RelatorioMarcas> relatorio = repository.relatorioDeVeiculosPorMarca();

            if (relatorio == null || relatorio.isEmpty()) {
                return null;
            }

            return relatorio;

        }

    public ResponseEntity<Veiculo> atualizarVeiculoParcial(@Valid Veiculo dadosParciais) {

        Veiculo veiculoDB = buscarVeiculoNoBanco(dadosParciais.getId());
        Double cotacao = dadosParciais.precisaAtualizarCotacaoDoPreco()
                ? conversorMoedaService.obtemCotacaoDoDolar()
                : null;

        Veiculo veiculoAtualizado = veiculoDB.atualizarInformacoesParciais(dadosParciais, veiculoDB, cotacao);

        repository.save(veiculoAtualizado);
        return ResponseEntity.ok(veiculoAtualizado);

    }

    private Veiculo buscarVeiculoNoBanco(Long id) {
        Optional<Veiculo> veiculoOptional = repository.findById(id);
        if (veiculoOptional.isPresent()) {
            return veiculoOptional.get();
        } else {
            String msg = "Veículo com ID " + id + " não encontrado.";
            log.warn("Vehicle lookup failed: {}", msg);
            throw new VeiculoInexistente(msg);
        }
    }


}
