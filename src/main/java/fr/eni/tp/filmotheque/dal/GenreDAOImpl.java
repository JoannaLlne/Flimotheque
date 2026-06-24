package fr.eni.tp.filmotheque.dal;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import fr.eni.tp.filmotheque.bo.Genre;

@Repository
public class GenreDAOImpl implements GenreDAO {
	private final String FIND_BY_ID = "SELECT ID, TITRE FROM genre WHERE ID = :id";
	private final String FIND_ALL = "SELECT ID, TITRE FROM GENRE";
	private final String INSERT = "INSERT INTO genre (titre) VALUES (:titre)";
	private final String COUNT_TITLE = "SELECT COUNT(*) FROM GENRE where titre = :titre";

	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Genre read(long id) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		// Ajout valeur (nom paramètre et valeur fourni dans l'entrée de la méthode)
		namedParameters.addValue("id", id);

		return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters, new BeanPropertyRowMapper<>(Genre.class));
	}

	@Override
	public List<Genre> findAll() {
		return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Genre.class));
	}

	@Override
	public int countGenre(String titre) {
		MapSqlParameterSource namedParameters = new MapSqlParameterSource();
		namedParameters.addValue("titre", titre);
		return jdbcTemplate.queryForObject(COUNT_TITLE, namedParameters, Integer.class);
	}

	@Override
	public void create(Genre genre) {
	// Clef générée
	KeyHolder keyHolder = new GeneratedKeyHolder();
	MapSqlParameterSource namedParameters = new MapSqlParameterSource();
	namedParameters.addValue("titre", genre.getTitre());
	jdbcTemplate.update(INSERT, namedParameters, keyHolder);
	
	if (keyHolder.getKey() != null && keyHolder.getKey().intValue() != 0) {
	genre.setId(keyHolder.getKey().longValue());
	}
	}
}
