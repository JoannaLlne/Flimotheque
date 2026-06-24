package fr.eni.tp.filmotheque.controller.security;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;
import fr.eni.tp.filmotheque.bll.contexte.ContexteService;
import fr.eni.tp.filmotheque.bo.Membre;

@Controller
@SessionAttributes({ "membreEnSession" })
public class LoginController {
	private ContexteService service;
	
    public LoginController(ContexteService service) {
		this.service = service;
	}

	@GetMapping("/login")
    String login() {
        return "login";
    }
    
	// Permet de charger des membres en session
	@GetMapping("/session")
	public String chargerMembreEnSession(@ModelAttribute("membreEnSession") Membre membreEnSession,
			Principal principal) {
		String email = principal.getName();
		
		Membre aCharger = service.charger(email);
		if (aCharger != null) {
			membreEnSession.setId(aCharger.getId());
			membreEnSession.setNom(aCharger.getNom());
			membreEnSession.setPrenom(aCharger.getPrenom());
			membreEnSession.setPseudo(aCharger.getPseudo());
			membreEnSession.setAdmin(aCharger.isAdmin());
		} else {
			membreEnSession.setId(0);
			membreEnSession.setNom(null);
			membreEnSession.setPrenom(null);
			membreEnSession.setPseudo(null);
			membreEnSession.setAdmin(false);
		}
		
		System.out.println(membreEnSession);
		// Evidemment on évite de mettre un mot de passe en session (surtout non chiffré)
		return "redirect:/films";
	}
    
	// Cette méthode met par défaut un nouveau membre en session
	@ModelAttribute("membreEnSession")
	public Membre membreEnSession() {
		System.out.println("Add Attribut Session");
		return new Membre();
	}
}