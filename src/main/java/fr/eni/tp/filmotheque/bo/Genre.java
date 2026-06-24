package fr.eni.tp.filmotheque.bo;

import java.io.Serializable;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Genre implements Serializable {
	private static final long serialVersionUID = 1L;
	private long id;
	
	@NotBlank
    @Size(max=255)
	private String titre;
	
	private Film film;
	
	public Genre(long id, String titre, String string) {
		super();
		this.id = id;
		this.titre = titre;
	}
	
	public Genre(String titre, String string) {
		super();
		this.titre = titre;
	}
	
	public Genre() {
	}

	@Override
	public int hashCode() {
		return Objects.hash(film, id, titre);
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Genre other = (Genre) obj;
		return Objects.equals(film, other.film) && id == other.id && Objects.equals(titre, other.titre);
	}


	// Accesseurs
	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;
	}
	public String getTitre() {
		return titre;
	}
	public void setTitre(String titre) {
		this.titre = titre;
	}
	public Film getFilm() {
		return film;
	}
	public void setFilm(Film film) {
		this.film = film;
	}


	@Override
	public String toString() {
		return "Genre [id=" + id + ", titre=" + titre + ", film=" + film + "]";
	}

	
	
}
