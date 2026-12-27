package spring.jpa.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import Interfaces.IEtudiantService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.Etudiant;
import spring.jpa.model.Stage;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.repository.PersonneRepository;
import spring.jpa.repository.StageRepository;

@Service
@Transactional
public class EtudiantServiceImpl implements IEtudiantService {

    @Autowired
    private EtudiantRepository repo;

    @Autowired
    private PersonneRepository personnes;

    @Autowired
    private StageRepository stages;

    public Etudiant ajouterEtudiant(Etudiant e) {
        email(e.getEmail());
        matricule(e.getMatricule());
        return repo.save(e);
    }

    public Etudiant modifierEtudiant(Long id, Etudiant d) {
        Etudiant e = consulterEtudiant(id);
        if (!e.getEmail().equals(d.getEmail())) {
            email(d.getEmail());
        }
        if (!e.getMatricule().equals(d.getMatricule())) {
            matricule(d.getMatricule());
        }
        e.setNom(d.getNom());
        e.setPrenom(d.getPrenom());
        e.setEmail(d.getEmail());
        e.setMatricule(d.getMatricule());
        e.setNiveau(d.getNiveau());
        return repo.save(e);
    }

    public void supprimerEtudiant(Long id) {
        Etudiant e = consulterEtudiant(id);
        List<Stage> stagesEtudiant = stages.findByEtudiantIdOrderByDateCreationDesc(id);
        if (!stagesEtudiant.isEmpty()) {
            stages.deleteAll(stagesEtudiant);
            stages.flush();
        }
        repo.delete(e);
    }

    public Etudiant consulterEtudiant(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Étudiant", id));
    }

    public List<Etudiant> listerEtudiants() {
        return repo.findAll();
    }

    public Page<Etudiant> rechercherEtudiantsParNom(String m, int p, int t) {
        return repo.findByNomLike("%" + m + "%", PageRequest.of(p, t));
    }

    private void email(String e) {
        if (personnes.existsByEmail(e)) {
            throw new RegleMetierException("L'email « " + e + " » est déjà utilisé.");
        }
    }

    private void matricule(String m) {
        if (repo.existsByMatricule(m)) {
            throw new RegleMetierException("Le matricule « " + m + " » est déjà utilisé.");
        }
    }
}
