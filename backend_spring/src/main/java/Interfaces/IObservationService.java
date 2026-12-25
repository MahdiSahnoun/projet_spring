package Interfaces;
import java.util.*; import spring.jpa.model.Observation;
public interface IObservationService {
    Observation ajouterObservation(Long stage, Long enseignant, Long reunion, Observation observation);
    List<Observation> consulterObservationsDuStage(Long stage);
}
