package fr.eni.tp.filmotheque.controller.converter;

import org.springframework.core.convert.converter.Converter;
import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Genre;

public class StringToGenreConverter implements Converter<String, Genre> {
	// Ajout couche métier
	private FilmService service;
	
	public StringToGenreConverter(FilmService service) {
		this.service = service;
	}

	//Recherche de film par id et convertion
	@Override
	public Genre convert(String id) {
		Long theId = Long.parseLong(id);
		return service.consulterGenreParId(theId);
	}
}
