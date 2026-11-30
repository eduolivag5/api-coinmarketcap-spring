package com.example.coinmarketcap.controller;

import com.example.coinmarketcap.service.CryptoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class CryptoController {

    private final CryptoService cryptoService;

    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @Operation(summary = "Endpoint de verificación", description = "Sirve para comprobar si la API está respondiendo en Render.")
    @GetMapping("/test")
    public String test() {
        return "Conexión OK";
    }

    // --- CATEGORÍA: CRIPTOMONEDAS ---

    @Tag(name = "Criptomonedas", description = "Consultas sobre precios, listados y metadatos de tokens")
    @Operation(summary = "Listado general", description = "Obtiene el ranking de criptomonedas por capitalización de mercado.")
    @GetMapping("/listings")
    public ResponseEntity<?> getListings(
            @RequestParam(defaultValue = "1") String start,
            @RequestParam(defaultValue = "100") String limit,
            @RequestParam(defaultValue = "USD") String convert) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/cryptocurrency/listings/latest",
                Map.of("start", start, "limit", limit, "convert", convert));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Criptomonedas")
    @Operation(summary = "Info por ID", description = "Metadatos detallados usando el ID interno.")
    @GetMapping("/crypto/info/id")
    public ResponseEntity<?> getInfoById(@RequestParam String id) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v2/cryptocurrency/info", Map.of("id", id));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Criptomonedas")
    @Operation(summary = "Cotizaciones por ID")
    @GetMapping("/crypto/quotes/id")
    public ResponseEntity<?> getQuotesById(@RequestParam String id) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v2/cryptocurrency/quotes/latest", Map.of("id", id));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Criptomonedas")
    @Operation(summary = "Cotizaciones históricas",
            description = "Precios de una o varias criptomonedas en un rango de fechas. " +
                    "Indica 'id' o 'symbol'. Fechas en ISO 8601 (2025-01-01 o 2025-01-01T00:00:00Z) o Unix timestamp. " +
                    "interval: 5m, 15m, 1h, 4h, hourly, daily, weekly, monthly, 1d, 7d, 30d... " +
                    "El rango disponible depende del plan de CoinMarketCap.")
    @GetMapping("/crypto/quotes/historical")
    public ResponseEntity<?> getHistoricalQuotes(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String symbol,
            @RequestParam(name = "time_start", required = false) String timeStart,
            @RequestParam(name = "time_end", required = false) String timeEnd,
            @RequestParam(required = false) String count,
            @RequestParam(defaultValue = "daily") String interval,
            @RequestParam(defaultValue = "USD") String convert) {
        if ((id == null || id.isBlank()) && (symbol == null || symbol.isBlank())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Debes indicar 'id' o 'symbol'"));
        }
        if (timeStart == null && timeEnd == null && count == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Indica 'time_start'/'time_end' o 'count'"));
        }

        // HashMap porque Map.of no admite valores null (los opcionales se omiten en callCmc)
        Map<String, String> params = new HashMap<>();
        params.put("id", id);
        params.put("symbol", id == null || id.isBlank() ? symbol : null);
        params.put("time_start", timeStart);
        params.put("time_end", timeEnd);
        params.put("count", count);
        params.put("interval", interval);
        params.put("convert", convert);

        ResponseEntity<Object> response = cryptoService.callCmc("/v3/cryptocurrency/quotes/historical", params);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Criptomonedas")
    @Operation(summary = "Mapa de símbolos", description = "Mapea Tickers (BTC) a IDs de CoinMarketCap.")
    @GetMapping("/crypto/map")
    public ResponseEntity<?> getCryptoMap(@RequestParam String symbol) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/cryptocurrency/map",
                Map.of("listing_status", "active", "symbol", symbol));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    // --- CATEGORÍA: SECTORES ---

    @Tag(name = "Sectores y Categorías", description = "Agrupaciones por ecosistemas (AI, DeFi, Memes...)")
    @Operation(summary = "Listar todas las categorías")
    @GetMapping("/categories")
    public ResponseEntity<?> getCategories() {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/cryptocurrency/categories", null);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Sectores y Categorías")
    @Operation(summary = "Detalles de una categoría")
    @GetMapping("/categories/details")
    public ResponseEntity<?> getCategoryDetails(@RequestParam String id) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/cryptocurrency/category", Map.of("id", id));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    // --- CATEGORÍA: EXCHANGES ---

    @Tag(name = "Exchanges", description = "Información sobre casas de intercambio")
    @Operation(summary = "Info de Exchange por Slug")
    @GetMapping("/exchange/info")
    public ResponseEntity<?> getExchangeInfo(@RequestParam String slug) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/exchange/info", Map.of("slug", slug));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Exchanges")
    @Operation(summary = "Activos en Exchange")
    @GetMapping("/exchange/assets")
    public ResponseEntity<?> getExchangeAssets(@RequestParam String id) {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/exchange/assets", Map.of("id", id));
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    // --- CATEGORÍA: MÉTRICAS GLOBALES ---

    @Tag(name = "Métricas Globales", description = "Datos generales del mercado y sentimiento")
    @Operation(summary = "Índice de Miedo y Codicia")
    @GetMapping("/fear-and-greed")
    public ResponseEntity<?> getFearAndGreed() {
        ResponseEntity<Object> response = cryptoService.callCmc("/v3/fear-and-greed/latest", null);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @Tag(name = "Métricas Globales")
    @Operation(summary = "Métricas globales del mercado")
    @GetMapping("/global-metrics")
    public ResponseEntity<?> getGlobalMetrics() {
        ResponseEntity<Object> response = cryptoService.callCmc("/v1/global-metrics/quotes/latest", null);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }
}