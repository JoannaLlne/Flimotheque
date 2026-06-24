package fr.eni.tp.filmotheque.bll;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import fr.eni.tp.exceptions.BusinessCode;
import fr.eni.tp.exceptions.BusinessException;
import fr.eni.tp.filmotheque.bo.Genre;
import fr.eni.tp.filmotheque.dal.GenreDAO;

@Service
public class GenreServiceImpl implements GenreService {
	private final GenreDAO genreDAO;

	public GenreServiceImpl(GenreDAO genreDAO) {
		this.genreDAO = genreDAO;
	}

	@Override
	public void creer(Genre genre) {
		// Validation du genre avant sauvegarde
		BusinessException be = new BusinessException();
		boolean isValid = validerTitreUnique(genre.getTitre(), be);

		if (isValid) {
			genreDAO.create(genre);
		} else {
			throw be;
		}
	}

	/**
	 * Unicité du titre
	 */
	private boolean validerTitreUnique(String titre, BusinessException be) {
		// Valider que le titre est unique
		try {
			int count = genreDAO.countGenre(titre);
			if (count > 0) {
				be.add(BusinessCode.VALIDATION_GENRE_UNIQUE);
				return false;
			}
		} catch (DataAccessException e) {
			// Erreur lors de la validation du genre
			be.add(BusinessCode.VALIDATION_GENRE_UNIQUE);
			return false;
		}
		return true;
	}
}
