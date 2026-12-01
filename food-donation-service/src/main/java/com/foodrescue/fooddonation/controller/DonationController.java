package com.foodrescue.fooddonation.controller;

import com.foodrescue.fooddonation.dto.CreateDonationRequest;
import com.foodrescue.fooddonation.dto.DonationResponse;
import com.foodrescue.fooddonation.service.DonationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/donations")
@Tag(name = "Dons")
public class DonationController {

    private final DonationService service;

    public DonationController(DonationService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Creer un don : matching (gRPC) puis validation du partenaire (SOAP)",
            description = "Statuts possibles : COMPLETED, PENDING_VALIDATION (partenaire indisponible), "
                    + "FAILED (aucune association ou refus). 503 si le matching est indisponible.")
    public ResponseEntity<DonationResponse> create(@Valid @RequestBody CreateDonationRequest request) {
        DonationResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/donations/" + created.id())).body(created);
    }

    @PostMapping("/{id}/revalidate")
    @Operation(summary = "Rejouer la validation d'un don en attente (PENDING_VALIDATION)")
    public DonationResponse revalidate(@PathVariable String id) {
        return service.revalidate(id);
    }

    @GetMapping
    @Operation(summary = "Lister les dons")
    public List<DonationResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un don")
    public DonationResponse get(@PathVariable String id) {
        return service.get(id);
    }
}
