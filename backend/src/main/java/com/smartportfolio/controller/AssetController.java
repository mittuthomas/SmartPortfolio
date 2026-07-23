package com.smartportfolio.controller;

import com.smartportfolio.dto.request.AssetRequest;
import com.smartportfolio.dto.response.AssetResponse;
import com.smartportfolio.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolios/{portfolioId}/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) { this.assetService = assetService; }

    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAll(
            @PathVariable Long portfolioId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(assetService.getAssetsByPortfolio(portfolioId, userDetails.getUsername()));
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<AssetResponse> getById(
            @PathVariable Long portfolioId,
            @PathVariable Long assetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(assetService.getAsset(portfolioId, assetId, userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<AssetResponse> create(
            @PathVariable Long portfolioId,
            @Valid @RequestBody AssetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetService.addAsset(portfolioId, request, userDetails.getUsername()));
    }

    @PutMapping("/{assetId}")
    public ResponseEntity<AssetResponse> update(
            @PathVariable Long portfolioId,
            @PathVariable Long assetId,
            @Valid @RequestBody AssetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(assetService.updateAsset(portfolioId, assetId, request, userDetails.getUsername()));
    }

    @PatchMapping("/{assetId}/price")
    public ResponseEntity<AssetResponse> updatePrice(
            @PathVariable Long portfolioId,
            @PathVariable Long assetId,
            @RequestBody Map<String, BigDecimal> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        BigDecimal newPrice = body.get("currentPrice");
        return ResponseEntity.ok(assetService.updatePrice(portfolioId, assetId, newPrice, userDetails.getUsername()));
    }

    @DeleteMapping("/{assetId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long portfolioId,
            @PathVariable Long assetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        assetService.deleteAsset(portfolioId, assetId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
