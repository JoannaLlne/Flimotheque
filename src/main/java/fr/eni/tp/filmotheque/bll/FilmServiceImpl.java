package fr.eni.tp.filmotheque.bll;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.eni.tp.exceptions.BusinessCode;
import fr.eni.tp.exceptions.BusinessException;
import fr.eni.tp.filmotheque.bo.Avis;
import fr.eni.tp.filmotheque.bo.Film;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.bo.Membre;
import fr.eni.tp.filmotheque.bo.Participant;
import fr.eni.tp.filmotheque.dal.AvisDAO;
import fr.eni.tp.filmotheque.dal.FilmDAO;
import fr.eni.tp.filmotheque.dal.GenreDAO;
import fr.eni.tp.filmotheque.dal.MembreDAO;
import fr.eni.tp.filmotheque.dal.ParticipantDAO;

@Service
public class FilmServiceImpl implements FilmService {
	private FilmDAO filmDAO;
	private GenreDAO genreDAO;
	private ParticipantDAO participantDAO;
	private AvisDAO avisDAO;
	private MembreDAO membreDAO;

	public FilmServiceImpl(FilmDAO filmDAO, GenreDAO genreDAO, ParticipantDAO participantDAO, AvisDAO avisDAO,
			MembreDAO membreDAO) {
		this.filmDAO = filmDAO;
		this.genreDAO = genreDAO;
		this.participantDAO = participantDAO;
		this.avisDAO = avisDAO;
		this.membreDAO = membreDAO;
	}

	// Méthode de lecture simple
	@Override
	public List<Film> consulterFilms() {
		List<Film> films = filmDAO.findAll();

		// On vient faire un mapping pour remplacer les objets incomplets de la liste
		// avec les objets complets
		if (films != null) {
			films.forEach(f -> {
				chargerGenreEtRealisateur1Film(f);
			});
		}

		return films;
	}

	@Override
	public List<Genre> consulterGenres() {
		return genreDAO.findAll();
	}

	@Override
	public List<Participant> consulterParticipants() {
		return participantDAO.findAll();
	}

	// Consulter par ID avec la méthode read
	@Override
	public Genre consulterGenreParId(long id) {
		return genreDAO.read(id);
	}

	@Override
	public Participant consulterParticipantParId(long id) {
		return participantDAO.read(id);
	}

	@Override
	public String consulterTitreFilm(long id) {
		return filmDAO.findTitre(id);
	}

	// Besoin d'une méthode utilitaire pour charger les données dont on a besoin.
	// Alimente le BO pour avoir les détails et les mettre dans l'objet
	private void chargerGenreEtRealisateur1Film(Film f) {
		// Récupérer info réalisateur de la classe participant
		// & Lire les données avec les DAO dédiées
		Participant realisateur = participantDAO.read(f.getRealisateur().getId());
		// Récupérer le genre
		Genre genre = genreDAO.read(f.getGenre().getId());

		// On complète l'objet film avec les données obtenues
		f.setRealisateur(realisateur);
		f.setGenre(genre);
		// Et on pourra utiliser cette méthode privé dans les méthodes de lecture de
		// film par Genre
	}

	@Override
	public Film consulterFilmParId(long id) {
		Film f = filmDAO.read(id);

		if (f != null) {
			// on vient récupérer le genre et le réalisateur
			chargerGenreEtRealisateur1Film(f);

			List<Participant> acteurs = participantDAO.findActeurs(id);
			if (acteurs != null) {
				f.setActeurs(acteurs);
			}

			List<Avis> avis = avisDAO.findByFilm(id);
			if (avis != null) {
				avis.forEach(a -> {
					chargerMembre1Avis(a);
				});
				f.setAvis(avis);
			}
		}
		return f;
	}

	private void chargerMembre1Avis(Avis a) {
		Membre membre = membreDAO.read(a.getMembre().getId());
		a.setMembre(membre);

	}

	@Override
	// Gestion de transation
	@Transactional
	public void creerFilm(Film film) {
		// Validation du film avant sauvegarde
		BusinessException be = new BusinessException();
		boolean isValid = true;
		isValid &= validerFilm(film, be);
		isValid &= validerTitre(film.getTitre(), be);
		isValid &= validerFilmUnique(film.getTitre(), be);
		isValid &= validerAnnee(film.getAnnee(), be);
		isValid &= validerGenre(film.getGenre(), be);
		isValid &= validerRealisateur(film.getRealisateur(), be);
		isValid &= validerActeurs(film.getActeurs(), be);
		isValid &= validerDuree(film.getDuree(), be);
		isValid &= validerSynopsis(film.getSynopsis(), be);

		// Penser à placer la valeur booléenne dans variable sinon valeur perdue, avec &
		// pour pouvoir cumuler les réponses et qu'elles ne soit pas écrasées
		isValid &= validerFilm(film, be);
		if (isValid) {
			filmDAO.create(film);
			
			// TEST Transation - Ajout acteur qui n'existe pas
// 				Participant acteur = new Participant();
//				acteur.setId(0);
//				film.getActeurs().add(acteur);
			

			// Attention, Il faut gérer l'insertion en base des acteurs
			// Récupération de la clef auto-généré pour le film
			long idFilm = film.getId();
			film.getActeurs().forEach(p -> {
				participantDAO.createActeur(p.getId(), idFilm);
			});

		} else {
			throw be;
		}
	}

	@Override
	public void publierAvis(Avis avis, long idFilm) {
		// TODO Auto-generated method stub

	}

	@Override
	public List<Avis> consulterAvis(long idFilm) {
		// TODO Auto-generated method stub
		return null;
	}

	// VALIDATION FILM
	// Vérifier et valider les données du film avant de le créer
	private boolean validerFilm(Film f, BusinessException be) {
		// D'abord on vérifie si la variable est null
		if (f == null) {
			// On transmet un message d'erreur depuis BusinessException si null
			be.add(BusinessCode.VALIDATION_FILM_NULL);
			return false;
		}
		return true;
	}

	// Titre doit être non nul, non vide et maximum 250 caractères
	private boolean validerTitre(String titre, BusinessException be) {
		// Test si non nul
		if (titre == null || titre.isBlank()) {
			be.add(BusinessCode.VALIDATION_FILM_TITRE_BLANK);
			return false;
		}
		// Puis test si longueur ok
		if (titre.length() > 250) {
			be.add(BusinessCode.VALIDATION_FILM_TITRE_LENGTH);
			return false;
		}
		return true;
	}

	// Année doit être au minimum de 1900
	private boolean validerAnnee(int annee, BusinessException be) {
		if (annee < 1900) {
			be.add(BusinessCode.VALIDATION_FILM_ANNEE);
			return false;
		}
		return true;
	}

	// Durée doit être au minimum 1 minute
	private boolean validerDuree(int duree, BusinessException be) {
		if (duree < 1) {
			be.add(BusinessCode.VALIDATION_FILM_DUREE);
			return false;
		}
		return true;
	}

	// Synopsis associé (entre 20 et 250 caractères)
	private boolean validerSynopsis(String synopsis, BusinessException be) {
		if (synopsis == null || synopsis.isBlank()) {
			be.add(BusinessCode.VALIDATION_FILM_SYNOPSIS_BLANK);
			return false;
		}
		if (synopsis.length() < 20 || synopsis.length() > 250) {
			be.add(BusinessCode.VALIDATION_FILM_SYNOPSIS_LENGTH);
			return false;
		}
		return true;
	}

	// Validation du Genre
	private boolean validerGenre(Genre genre, BusinessException be) {
		if (genre == null) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_NULL);
			return false;
		}

		// Valider que l'identifiant du genre est valide
		if (genre.getId() <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
			return false;
		}

		// Valider que l'identifiant du genre existe en base
		// L'id doit exister - s'il n'existe pas il y aura levée de l'exception
		// DataAccessException
		// Il faut gérer les 2 cas
		try {
			Genre genreEnBase = genreDAO.read(genre.getId());
			if (genreEnBase == null) {
				be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
				return false;
			}
		} catch (DataAccessException e) {
			// Impossible de trouver le genre
			be.add(BusinessCode.VALIDATION_FILM_GENRE_ID_INCONNU);
			return false;
		}
		return true;
	}

	// Validation du Réalisateur
	private boolean validerRealisateur(Participant participant, BusinessException be) {
		if (participant == null) {
			be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_NULL);
			return false;
		}

		// Valider que l'identifiant du Réalisateur est valide
		if (participant.getId() <= 0) {
			be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
			return false;
		}

		// Valider que l'identifiant du Réalisateur existe en base
		try {
			Participant participantEnBase = participantDAO.read(participant.getId());
			if (participantEnBase == null) {
				be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
				return false;
			}
		} catch (DataAccessException e) {
			// Impossible de trouver le réalisateur
			be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
			return false;
		}
		return true;
	}

	// Validation des acteurs s'il y en a
	private boolean validerActeurs(List<Participant> acteurs, BusinessException be) {
		if (acteurs == null || acteurs.isEmpty()) {
			return true;// Pas de validation si aucun acteur dans la liste
		}

		// Valider que l'identifiant des acteurs est valide
		for (Participant participant : acteurs) {
			if (participant.getId() <= 0) {
				be.add(BusinessCode.VALIDATION_FILM_ACTEUR_ID_INCONNU);
				return false;
			} else {
				// Valider que l'identifiant de l'acteur existe en base
				try {
					Participant participantEnBase = participantDAO.read(participant.getId());
					if (participantEnBase == null) {
						be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
						return false;
					}
				} catch (DataAccessException e) {
					// Impossible de trouver l'acteur
					be.add(BusinessCode.VALIDATION_FILM_REALISATEUR_ID_INCONNU);
					return false;
				}
			}
		}
		return true;
	}

	// Validation de l'unicité du film par son titre
	private boolean validerFilmUnique(String titre, BusinessException be) {
		// Valider que le titre est unique
		try {
			boolean titreExiste = filmDAO.findTitre(titre);
			if (titreExiste) {
				be.add(BusinessCode.VALIDATION_FILM_UNIQUE);
				return false;
			}
		} catch (DataAccessException e) {
			// Impossible de trouver le film
			be.add(BusinessCode.VALIDATION_FILM_UNIQUE);
			return false;
		}
		return true;
	}

	// VALIDER UN AVIS
	private boolean validerAvis(Avis a, BusinessException be) {
		if (a == null) {
			be.add(BusinessCode.VALIDATION_AVIS_NULL);
			return false;
		}
		return true;
	}

	// Note donnée de 0 à 5
	private boolean validerNote(int note, BusinessException be) {
		if (note < 0 || note > 5) {
			be.add(BusinessCode.VALIDATION_AVIS_NOTE);
			return false;
		}
		return true;
	}

	// Commentaire associé (entre 1 et 250 caractères)
	private boolean validerCommentaire(String commentaire, BusinessException be) {
		if (commentaire == null || commentaire.isBlank()) {
			be.add(BusinessCode.VALIDATION_AVIS_COMMENTAIRE_BLANK);
			return false;
		}
		if (commentaire.length() < 1 || commentaire.length() > 250) {
			be.add(BusinessCode.VALIDATION_AVIS_COMMENTAIRE_LENGTH);
			return false;
		}
		return true;
	}

	// Publier un avis si et seulement si un membre est connecté
	private boolean validerMembre(Membre membre, BusinessException be) {
		if (membre == null) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_NULL);
			return false;
		}

		// Valider que l'identifiant du membre est valide
		if (membre.getId() <= 0) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_ID_INCONNU);
			return false;
		}

		// Valider que l'identifiant du membre existe en base
		try {
			Membre membreEnBase = membreDAO.read(membre.getId());
			if (membreEnBase == null) {
				be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
				return false;
			}

			// Valider que le membre correspond à celui de la base
			// Pour valider l'égalité du membre en session et de celui en base
			// Il faut valider tous les champs sauf le mot de passe
			// Redéfinir la méthode equals dans la classe Membre
			if (!membreEnBase.equals(membre)) {
				be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
				return false;
			}

		} catch (DataAccessException e) {
			be.add(BusinessCode.VALIDATION_AVIS_MEMBRE_INCONNU);
			return false;
		}

		return true;
	}

	// Valider l'identifiant du film associé
	private boolean validerIdFilm(long idFilm, BusinessException be) {
		if (idFilm < 0) {
			be.add(BusinessCode.VALIDATION_FILM_ID_INCONNU);
			return false;
		}
		try {
			String titre = filmDAO.findTitre(idFilm);
			if (titre == null) {
				be.add(BusinessCode.VALIDATION_FILM_INCONNU);
				return false;
			}
		} catch (DataAccessException e) {
			be.add(BusinessCode.VALIDATION_FILM_INCONNU);
			return false;
		}

		return true;
	}

	// Valider que le membre n'a pas donné d'avis sur le film
	private boolean validerAvisUnique(long idFilm, long idMembre, BusinessException be) {
		try {
			int count = avisDAO.countAvis(idFilm, idMembre);
			if (count > 0) {
				be.add(BusinessCode.VALIDATION_AVIS_UNIQUE);
				return false;
			}
		} catch (DataAccessException e) {
			be.add(BusinessCode.VALIDATION_AVIS_UNIQUE);
			return false;
		}

		return true;
	}

}
