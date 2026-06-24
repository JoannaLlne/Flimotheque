package fr.eni.tp.filmotheque.controller.converter;

import org.springframework.core.convert.converter.Converter;
import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Participant;

public class StringToParticipantConverter implements Converter<String, Participant> {
	// Ajout couche métier
	private FilmService service;

	public StringToParticipantConverter(FilmService service) {
		this.service = service;
	}
	
	//Recherche de film par id et convertion
	@Override
	public Participant convert(String id) {
		Long theId = Long.parseLong(id);
		return service.consulterParticipantParId(theId);
	}
}
