package spring.jpa.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import Interfaces.IEntrepriseService;
import jakarta.transaction.Transactional;
import spring.jpa.exception.RegleMetierException;
import spring.jpa.exception.RessourceIntrouvableException;
import spring.jpa.model.Entreprise;
import spring.jpa.repository.EntrepriseRepository;
import spring.jpa.repository.StageRepository;

@Service
@Transactional
public class EntrepriseServiceImpl implements IEntrepriseService {

    @Autowired
    private EntrepriseRepository repo;

    @Autowired
    private StageRepository stages;

    public Entreprise ajouterEntreprise(Entreprise e) {
        raison(e.getRaisonSociale());
        return repo.save(e);
    }

    public Entreprise modifierEntreprise(Long id, Entreprise d) {
        Entreprise e = consulterEntreprise(id);
        if (!e.getRaisonSociale().equals(d.getRaisonSociale())) {
            raison(d.getRaisonSociale());
        }
        e.setRaisonSociale(d.getRaisonSociale());
        e.setSecteurActivite(d.getSecteurActivite());
        e.setAdresse(d.getAdresse());
        e.setTelephone(d.getTelephone());
        e.setEmailContact(d.getEmailContact());
        return repo.save(e);
    }

    public void supprimerEntreprise(Long id) {
        Entreprise e = consulterEntreprise(id);
        if (stages.existsByEntrepriseId(id)) {
            throw new RegleMetierException(
                    "Suppression impossible : des stages sont rattachés à cette entreprise.");
        }
        repo.delete(e);
    }

    public Entreprise consulterEntreprise(Long id) {
        return repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Entreprise", id));
    }

    public List<Entreprise> listerEntreprises() {
        return repo.findAll();
    }

    public Page<Entreprise> rechercherEntreprisesParRaisonSociale(String m, int p, int t) {
        return repo.findByRaisonSocialeLike("%" + m + "%", PageRequest.of(p, t));
    }

    private void raison(String r) {
        if (repo.existsByRaisonSociale(r)) {
            throw new RegleMetierException("L'entreprise « " + r + " » existe déjà.");
        }
    }
}
