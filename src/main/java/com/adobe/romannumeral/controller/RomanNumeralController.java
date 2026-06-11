package com.adobe.romannumeral.controller;

import com.adobe.romannumeral.converter.RomanNumeralConverter;
import com.adobe.romannumeral.dto.RangeConversionResponse;
import com.adobe.romannumeral.dto.SingleConversionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/romannumeral")
public class RomanNumeralController {

    private static final Logger log = LoggerFactory.getLogger(RomanNumeralController.class);

    private final RomanNumeralConverter converter;

    public RomanNumeralController(RomanNumeralConverter converter) {
        this.converter = converter;
    }

    @GetMapping(params = "query")
    public ResponseEntity<SingleConversionResponse> convert(
            @RequestParam("query") int query) {

        log.info("Single conversion request: query={}", query);
        validateRange(query);

        String roman = converter.convert(query);
        log.info("Converted {} -> {}", query, roman);
        return ResponseEntity.ok(new SingleConversionResponse(String.valueOf(query), roman));
    }

    @GetMapping(params = {"min", "max"})
    public ResponseEntity<RangeConversionResponse> convertRange(
            @RequestParam("min") int min,
            @RequestParam("max") int max) {

        log.info("Range conversion request: min={}, max={}", min, max);

        validateRange(min);
        validateRange(max);

        if (min >= max) {
            throw new IllegalArgumentException("min must be less than max");
        }

        // Spawn one CompletableFuture per value; join all before returning
        List<CompletableFuture<SingleConversionResponse>> futures = IntStream
                .rangeClosed(min, max)
                .mapToObj(n -> CompletableFuture.supplyAsync(() ->
                        new SingleConversionResponse(String.valueOf(n), converter.convert(n))))
                .toList();

        List<SingleConversionResponse> conversions = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        log.info("Range conversion complete: {} entries", conversions.size());
        return ResponseEntity.ok(new RangeConversionResponse(conversions));
    }

    private void validateRange(int value) {
        if (value < RomanNumeralConverter.MIN || value > RomanNumeralConverter.MAX) {
            throw new IllegalArgumentException(
                "Value must be between " + RomanNumeralConverter.MIN
                + " and " + RomanNumeralConverter.MAX + ", got: " + value);
        }
    }
}
