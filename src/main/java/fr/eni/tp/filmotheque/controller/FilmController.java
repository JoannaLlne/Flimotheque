package fr.eni.tp.filmotheque.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import fr.eni.tp.exceptions.BusinessException;
import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Film;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Membre;
import fr.eni.tp.filmotheque.bo.Participant;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/films")
@SessionAttributes({"genresEnSession", "membreEnSession", "participantsEnSession"})
public class FilmController {

	private FilmService filmService;

	public FilmController(FilmService filmService) {
		this.filmService = filmService;
	}

// La méthode réagit à l'URL /films et la méthode get du protocole HTTP
	// model pour injecter des données à la vue, et retourne l'alias de la page à afficher
	@GetMapping
	public String afficherFilms(Model model) {
		List<Film> films = filmService.consulterFilms();
		// Ajout des films dans le model
		model.addAttribute("films", films);
		return "view-films";
	}

	@GetMapping("/detail")
	public String afficherUnFilm(@RequestParam(name = "id", required = true) long id, Model model) {
		if (id > 0) {
			Film film = filmService.consulterFilmParId(id);
			if (film != null) {
				// Ajout de l'instance dans le modèle
				model.addAttribute("film", film);
				return "view-films-detail";
			} else {
				System.out.println("Film inconnu");
			}
		} else {
			System.out.println("Identifiant inconnu");
		}
		// Par défaut, redirection vers l'url pour afficher les films
		return "redirect:/films";
	}
	
	
	@PostMapping("/creer")
	public String creerFilm(@Valid @ModelAttribute("film") Film film, BindingResult bindingResult, @ModelAttribute("membreEnSession") Membre membreEnSession) {
		// Méthode non atteignable si personne non connectée
		if(membreEnSession != null && membreEnSession.getId() >= 1 && membreEnSession.isAdmin()) {
			// Il y a un membre en session et c'est un administrateur
			if (!bindingResult.hasErrors()) {
				try {
					System.out.println(film);
					filmService.creerFilm(film);
					return "redirect:/films";
				} catch (BusinessException e) {
					// On prend les erreurs, les clés d'exceptions et avec un forEach j'alimente les messages d'erreur
					e.getClefsExternalisations().forEach(key -> {
						ObjectError error = new ObjectError("globalError", key);
						bindingResult.addError(error);
					});
				}
			} else {
				// Il y a des erreurs dans le formulaire donc retour vers le formulaire
				//return "redirect:/view-film-form";
			}	
		} else {
	System.out.println("Aucun membre en session");
		}
		return "redirect:/films";	
	}
	
	@ModelAttribute("genresEnSession")
	public List<Genre> chargerGenres() {
		System.out.println("Charger les genres en session");
		return filmService.consulterGenres();
	}

	@ModelAttribute("participantsEnSession")
	public List<Participant> chargerParticipants() {
		System.out.println("Chargement en Session - Participants");
		return filmService.consulterParticipants();
		}
}
