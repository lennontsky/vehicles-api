package br.com.cannamiranda.vehicles_api.veiculo.service;

import br.com.cannamiranda.vehicles_api.veiculo.model.CambioResponse;
import br.com.cannamiranda.vehicles_api.veiculo.model.FallbackResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@Getter
@Setter
public class ConversorMoedaService {


    @Value("${awsome-api.url}")
    private String apiUrl;

    @Value("${awsome-api.key}")
    private String accessKey;

    @Value("${fallback-api.url}")
    private String fallbackApiUrl;

    RestTemplate restTemplate = new RestTemplate();

    public Double obtemCotacaoDoDolar() {

        try {
            return obterCotacaoDaAwsomeApi();
        } catch (Exception e) {
            log.warn("Error connecting to AwesomeAPI; switching to fallback provider: {}", e.getMessage());
            return obterCotacaoFallback();
        }


    }

    private Double obterCotacaoDaAwsomeApi() {

        try {
            String url = (this.accessKey != null && !this.accessKey.isBlank())
                    ? this.apiUrl + "?token=" + this.accessKey
                    : this.apiUrl;
            log.debug("Requesting USD/BRL exchange rate from AwesomeAPI endpoint: {}", this.apiUrl);
            ResponseEntity<CambioResponse> response = restTemplate.getForEntity(url, CambioResponse.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null || response.getBody().getBid() == null) {
                log.warn("AwesomeAPI unavailable or returned an empty bid; switching to fallback provider.");
                return obterCotacaoFallback();

            }

            return response.getBody().getBid();

        }
        catch (Exception e) {
            throw new RuntimeException("Erro ao conectar na AWSOME API", e);

        }

    }

    private Double obterCotacaoFallback() {

        if(fallbackApiUrl == null){
            this.setFallbackApiUrl("https://api.frankfurter.app/latest?from=USD&to=BRL");
        }

        log.debug("Requesting USD/BRL exchange rate from fallback provider: {}", fallbackApiUrl);
        ResponseEntity<FallbackResponse> response = restTemplate.getForEntity(fallbackApiUrl, FallbackResponse.class);
        return response.getBody().getRates().get("BRL");

    }
}
