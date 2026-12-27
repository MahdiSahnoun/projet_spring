package spring.jpa.service;

import java.util.LinkedHashMap;
import java.util.Map;

import spring.jpa.model.StatutStage;

public class StatistiquesStages {
    private long nombreTotalStages;
    private long nombrePropositionsSansEncadrant;
    private long nombreStagesEnRetard;
    private double tauxEtapesValidees;

    private Map<StatutStage, Long> nombreStagesParStatut = new LinkedHashMap<>();
    private Map<String, Long> nombreStagesParEntreprise = new LinkedHashMap<>();
    private Map<String, Long> nombreStagesParEncadrant = new LinkedHashMap<>();

    public long getNombreTotalStages() {
        return nombreTotalStages;
    }

    public void setNombreTotalStages(long v) {
        nombreTotalStages = v;
    }

    public long getNombrePropositionsSansEncadrant() {
        return nombrePropositionsSansEncadrant;
    }

    public void setNombrePropositionsSansEncadrant(long v) {
        nombrePropositionsSansEncadrant = v;
    }

    public long getNombreStagesEnRetard() {
        return nombreStagesEnRetard;
    }

    public void setNombreStagesEnRetard(long v) {
        nombreStagesEnRetard = v;
    }

    public double getTauxEtapesValidees() {
        return tauxEtapesValidees;
    }

    public void setTauxEtapesValidees(double v) {
        tauxEtapesValidees = v;
    }

    public Map<StatutStage, Long> getNombreStagesParStatut() {
        return nombreStagesParStatut;
    }

    public void setNombreStagesParStatut(Map<StatutStage, Long> v) {
        nombreStagesParStatut = v;
    }

    public Map<String, Long> getNombreStagesParEntreprise() {
        return nombreStagesParEntreprise;
    }

    public void setNombreStagesParEntreprise(Map<String, Long> v) {
        nombreStagesParEntreprise = v;
    }

    public Map<String, Long> getNombreStagesParEncadrant() {
        return nombreStagesParEncadrant;
    }

    public void setNombreStagesParEncadrant(Map<String, Long> v) {
        nombreStagesParEncadrant = v;
    }
}
