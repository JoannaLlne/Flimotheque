package fr.eni.tp.filmotheque.dal;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;
import fr.eni.tp.filmotheque.bo.Participant;

@Repository
public class ParticipantDAOImpl implements ParticipantDAO {
	private final String FIND_BY_ID = "SELECT ID, NOM, PRENOM FROM participant WHERE ID = :id";
    private final String FIND_ALL = "SELECT ID, NOM, PRENOM FROM participant";
    private static final String INSERT = "INSERT INTO acteurs (id_film, id_participant)" + "VALUES (:idFilm, :idParticipant)";
	
    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;
    
	@Override
	public Participant read(long id) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        // Ajout valeur (nom paramètre et valeur fourni dans l'entrée de la méthode)
        namedParameters.addValue("id", id);

        return jdbcTemplate.queryForObject(FIND_BY_ID, namedParameters,
                                    new BeanPropertyRowMapper<>(Participant.class));
	}

	@Override
	public List<Participant> findAll() {
        return jdbcTemplate.query(FIND_ALL, new BeanPropertyRowMapper<>(Participant.class));

	}

	@Override
	public List<Participant> findActeurs(long id) {
		// Simplifie les appels de procédure
		SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate.getJdbcTemplate()).withProcedureName("FindActeurs").returningResultSet("acteurs", new BeanPropertyRowMapper<>(Participant.class) );
		
		// Paramètre entrée
        MapSqlParameterSource in = new MapSqlParameterSource();
        in.addValue("idFilm", id);
        
        // Paramètre sortie
       Map<String, Object> out = jdbcCall.execute(in);
       if(out.get("acteurs") != null) {
    	   List<Participant> acteurs = (List<Participant>) out.get("acteurs");
    	   return acteurs;
       }

        return null;
	}
	
	@Override
	public void createActeur(long idParticipant, long idFilm) {
        MapSqlParameterSource namedParameters = new MapSqlParameterSource();
        namedParameters.addValue("idParticipant", idParticipant);
        namedParameters.addValue("idFilm", idFilm );
   
        jdbcTemplate.update(INSERT, namedParameters);  

	}
}
