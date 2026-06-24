package fr.eni.tp.filmotheque.dal;

import java.util.List;
import fr.eni.tp.filmotheque.bo.Participant;


public interface ParticipantDAO {
	Participant read(long id);
	// Creation donc pas besoin de retour
	void createActeur(long idParticipant, long idFilm);
	
	List<Participant> findAll();
    List<Participant> findActeurs(long id);
}
