package fr.eni.tp.filmotheque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import fr.eni.tp.filmotheque.bll.FilmService;
import fr.eni.tp.filmotheque.bo.Avis;
import fr.eni.tp.filmotheque.bo.Membre;

@Controller
@RequestMapping("/avis")
@SessionAttributes({"membreEnSession"})

public class AvisController {
	// Besoin accès à la couche métier pour afficher film sélectionné par
	// utilisateur
	private FilmService filmService;

	// Relier un URL à une méthode
	@GetMapping("/creer")
	public String creerAvis(@RequestParam("idFilm") long idFilm, Model model, @ModelAttribute("membreEnSession") Membre membreEnSession) {
		if (membreEnSession != null && membreEnSession.getId() >= 1) {
			Avis avis = new Avis();
			// Récupère le titre et le stock dans une variable
			String titre = filmService.consulterTitreFilm(idFilm);
			// On transmet cette info à la vue par le biais du modele donc ajouter Model en
			// param
			model.addAttribute("titreFilm", titre);
			model.addAttribute("idFilm", idFilm);
			model.addAttribute("avis", avis);
			// Affichage en faisant un retour vers la vue affichée
			return "view-avis-form";
		}
		return "redirect:/films";
	}

	// Création de la méthode POST pour récupérer données du formulaire
	@PostMapping("/creer")

	public String creerAvis(@ModelAttribute("avis") Avis avis, @RequestParam("idFilm") long idFilm, @ModelAttribute("membreEnSession") Membre membreEnSession) {
		if (membreEnSession != null && membreEnSession.getId() >= 1) {
			// Préciser le membre relié à l'avis grâce à un Setter
			avis.setMembre(membreEnSession);
			// Transmettre éléments à la base de données par la couche métier
			filmService.publierAvis(avis, idFilm);
		}
		return "redirect:/films";
	}
}
