package fr.eni.tp.filmotheque.dal;

import java.util.List;
import fr.eni.tp.filmotheque.bo.Genre;

public interface GenreDAO {
	Genre read(long id);

	List<Genre> findAll();

	// Savoir si le titre du film existe en base de données
	/** Gestion des Genre par l'ADMIN
	 * @param titre & @return nombre de titre identique
	 */
	int countGenre(String titre);

	// Création du genre
	void create(Genre genre);
}