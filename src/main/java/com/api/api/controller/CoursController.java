package com.api.api.controller;

import com.api.api.model.Cours;
import com.api.api.service.CoursService;
import com.github.fge.jsonpatch.JsonPatch;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

    private final CoursService coursService;

    public CoursController(CoursService coursService) {
        this.coursService = coursService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> lister(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Page<Cours> resultat = coursService.listerCours(page, limit);

        Map<String, Object> pagination = new LinkedHashMap<>();
        pagination.put("page", page);
        pagination.put("limit", limit);
        pagination.put("totalItems", resultat.getTotalElements());
        pagination.put("totalPages", resultat.getTotalPages());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("data", resultat.getContent());
        response.put("pagination", pagination);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cours> lire(@PathVariable Long id) {
        return ResponseEntity.ok(coursService.lireCours(id));
    }

    @PostMapping
    public ResponseEntity<Cours> creer(@Valid @RequestBody Cours cours) {
        Cours cree = coursService.creerCours(cours);
        return ResponseEntity
                .created(URI.create("/api/cours/" + cree.getId()))
                .body(cree);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cours> modifierComplet(@PathVariable Long id, @Valid @RequestBody Cours cours) {
        return ResponseEntity.ok(coursService.remplacerCours(id, cours));
    }

    @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
    public ResponseEntity<Cours> modifierPartiel(@PathVariable Long id, @RequestBody JsonPatch patch) {
        return ResponseEntity.ok(coursService.modifierPartiellement(id, patch));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        coursService.supprimerCours(id);
        return ResponseEntity.noContent().build();
    }
}