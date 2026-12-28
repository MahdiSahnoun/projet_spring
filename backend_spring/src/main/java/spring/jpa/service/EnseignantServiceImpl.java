package spring.jpa.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import Interfaces.IEnseignantService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.model.StatutStage;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.repository.ObservationRepository;
import spring.jpa.repository.PersonneRepository;
import spring.jpa.repository.StageRepository;

@Service
@Transactional
public class EnseignantServiceImpl implements IEnseignantService {

    @Autowired
    private EnseignantRepository repo;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private PersonneRepository personnes;

    @Autowired
    private StageRepository stages;

    @Autowired
    private ObservationRepository observations;

    public Enseignant ajouterEnseignant(Enseignant e) {
        email(e.getEmail());
        return repo.save(e);
    }

    public Enseignant modifierEnseignant(Long id, Enseignant d) {
        Enseignant e = consulterEnseignant(id);
        if (!e.getEmail().equals(d.getEmail())) {
            email(d.getEmail());
        }
        e.setNom(d.getNom());
        e.setPrenom(d.getPrenom());
        e.setEmail(d.getEmail());
        e.setGrade(d.getGrade());
        e.setDepartement(d.getDepartement());
        return repo.save(e);
    }

    public void supprimerEnseignant(Long id) {
        Enseignant e = consulterEnseignant(id);
        observations.deleteByAuteurId(id);
        List<Stage> stagesEncadres = stages.findByEncadrantIdOrderByDateDebutAsc(id);
        if (!stagesEncadres.isEmpty()) {
            stages.deleteAll(stagesEncadres);
            stages.flush();
        }
        repo.delete(e);
    }

    public Enseignant consulterEnseignant(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Enseignant", id));
    }

    public List<Enseignant> listerEnseignants() {
        return repo.findAll();
    }

    public Page<Enseignant> rechercherEnseignantsParNom(String m, int p, int t) {
        return repo.findByNomLike("%" + m + "%", PageRequest.of(p, t));
    }

    public List<Etudiant> consulterEtudiantsAffectes(Long id) {
        consulterEnseignant(id);
        return etudiants.findEtudiantsAffectes(id, StatutStage.statutsActifs());
    }

    private void email(String e) {
        if (personnes.existsByEmail(e)) {
            throw new RegleMetierException("L'email « " + e + " » est déjà utilisé.");
        }
    }
}
