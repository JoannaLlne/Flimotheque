package fr.eni.tp.filmotheque.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import fr.eni.tp.exceptions.BusinessCode;
import fr.eni.tp.exceptions.BusinessException;
import fr.eni.tp.filmotheque.bll.GenreService;
import fr.eni.tp.filmotheque.bll.contexte.ContexteService;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Membre;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/genres")
public class GenreController {

	private final ContexteService contexteService;
	private final GenreService genreService;

	public GenreController(ContexteService contexteService, GenreService genreService) {
		this.contexteService = contexteService;
		this.genreService = genreService;
	}


	@GetMapping
	public String creerGenre(Model model, Principal principal) {
		if (principal == null) {
			// redirection vers la page de connexion
			return "redirect:/login";
		} else {
			Membre membreConnecte = getPrincipal(principal);
			if (membreConnecte.isAdmin()) {
				model.addAttribute(new Genre());
				return "view-genre-form";
			} else {
				// redirection vers la page de connexion
				return "redirect:/login";
			}
		}
	}

	// Principal pour récupérer utilisateur connecté de façon sécurisée
	private Membre getPrincipal(Principal principal) {
		String username = principal.getName();
		Membre membreConnecte = contexteService.charger(username);
		return membreConnecte;
	}

	@PostMapping
	public String creerGenre(@Valid @ModelAttribute("genre") Genre nvlGenre, BindingResult bindingResult,
			Principal principal) {
		if (principal == null) {
			// redirection vers la page de connexion
			return "redirect:/login";
		} else {
			Membre membreConnecte = getPrincipal(principal);
			if (membreConnecte.isAdmin()) {
				// Il y a un membre en session et c'est un administrateur
				if (!bindingResult.hasErrors()) {
					try {
						genreService.creer(nvlGenre);
						return "redirect:/films";
					} catch (BusinessException e) {
						// Afficher les messages d’erreur - il faut les injecter dans le contexte de
						// BindingResult
						e.getClefsExternalisations().forEach(key -> {
							ObjectError error = new ObjectError("globalError", key);
							bindingResult.addError(error);
						});
					}
				}
				
			} else {
				ObjectError error = new ObjectError("globalError", BusinessCode.VALIDATION_MEMBRE_ADMIN);
				bindingResult.addError(error);
			}
			return "view-genre-form";
		}
	}
}
