package com.api.api.service;

import com.api.api.exeception.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.api.api.model.Cours;
import com.api.api.repository.CoursRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CoursService {

    private final CoursRepository repository;
    private final ObjectMapper objectMapper;

    public CoursService(CoursRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }


    private void verifierReglesMetier(Cours cours) {
        if (cours.getVolumeHoraire() == null || cours.getVolumeHoraire() <= 0) {
            throw new BusinessValidationException("Le volume horaire doit être strictement supérieur à 0");
        }
    }


    @Transactional(readOnly = true)
    public Page<Cours> listerCours(int page, int size) {
        int pageIndex = Math.max(page - 1, 0);
        int pageSize = Math.max(size, 1);
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by("id").ascending());
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Cours lireCours(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CoursNotFoundException(id));
    }

    public Cours creerCours(Cours cours) {
        cours.setId(null);
        verifierReglesMetier(cours);
        return repository.save(cours);
    }

    public Cours remplacerCours(Long id, Cours nouveauCours) {
        Cours existant = lireCours(id);
        verifierReglesMetier(nouveauCours);

        existant.setTitre(nouveauCours.getTitre());
        existant.setEnseignant(nouveauCours.getEnseignant());
        existant.setVolumeHoraire(nouveauCours.getVolumeHoraire());
        existant.setActif(nouveauCours.getActif());
        return repository.save(existant);
    }

    public Cours modifierPartiellement(Long id, JsonPatch patch) {
        Cours existant = lireCours(id);
        try {
            JsonNode cible = objectMapper.convertValue(existant, JsonNode.class);
            JsonNode modifie = patch.apply(cible);
            Cours coursMaj = objectMapper.treeToValue(modifie, Cours.class);
            coursMaj.setId(id); // Protège l'identifiant

            if (coursMaj.getTitre() == null || coursMaj.getTitre().isBlank()) {
                throw new BusinessValidationException("Le titre ne peut pas être vide");
            }
            if (coursMaj.getEnseignant() == null || coursMaj.getEnseignant().isBlank()) {
                throw new BusinessValidationException("L'enseignant ne peut pas être vide");
            }
            verifierReglesMetier(coursMaj);

            return repository.save(coursMaj);
        } catch (JsonPatchException e) {
            throw new BusinessValidationException("Opération JSON Patch invalide : " + e.getMessage());
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new BusinessValidationException("Données JSON invalides après patch");
        }
    }

    public void supprimerCours(Long id) {
        Cours existant = lireCours(id);
        repository.delete(existant);
    }
}