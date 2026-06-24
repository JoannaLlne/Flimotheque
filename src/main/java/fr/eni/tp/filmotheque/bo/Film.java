package fr.eni.tp.filmotheque.bo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.*;

public class Film implements Serializable {
	private static final long serialVersionUID = 1L;
	private long id;
	
	@NotBlank
    @Size(max=250)
	private String titre;
	
	@NotBlank
    @Min(value=1900)
	private int annee;
	
    @Min(value=1)
	private int duree;
	
	@NotBlank
    @Size(min=20, max=250)
	private String synopsis;
	
	// Relation d'association
	@NotNull
	private Genre genre;
	
	@NotNull
	private Participant realisateur;
	
	private List<Participant> acteurs = new ArrayList<>();
	private List<Avis> avis= new ArrayList<>();
	
	public long getId() {
		return id;
	}
	
	public Film(long id, String titre, int annee, int duree, String synopsis, Genre genre, Participant realisateur,
			List<Participant> acteurs, List<Avis> avis) {
		this.id = id;
		this.titre = titre;
		this.annee = annee;
		this.duree = duree;
		this.synopsis = synopsis;
		this.genre = genre;
		this.realisateur = realisateur;
		this.acteurs = acteurs;
		this.avis = avis;
	}
	
	public Film(String titre, int annee, int duree, String synopsis, Genre genre, Participant realisateur,
			List<Participant> acteurs, List<Avis> avis) {
		this.titre = titre;
		this.annee = annee;
		this.duree = duree;
		this.synopsis = synopsis;
		this.genre = genre;
		this.realisateur = realisateur;
		this.acteurs = acteurs;
		this.avis = avis;
	}	
	
	
	public Film(long id, String titre, int annee, int duree, String synopsis) {
		this.id = id;
		this.titre = titre;
		this.annee = annee;
		this.duree = duree;
		this.synopsis = synopsis;
	}

	public Film() {
	}

	@Override
	public int hashCode() {
		return Objects.hash(acteurs, annee, avis, duree, genre, id, realisateur, synopsis, titre);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Film other = (Film) obj;
		return Objects.equals(acteurs, other.acteurs) && annee == other.annee && Objects.equals(avis, other.avis)
				&& duree == other.duree && Objects.equals(genre, other.genre) && id == other.id
				&& Objects.equals(realisateur, other.realisateur) && Objects.equals(synopsis, other.synopsis)
				&& Objects.equals(titre, other.titre);
	}
	
	

	@Override
	public String toString() {
		return "Film [id=" + id + ", titre=" + titre + ", annee=" + annee + ", duree=" + duree + ", synopsis="
				+ synopsis + ", genre=" + genre + ", realisateur=" + realisateur + ", acteurs=" + acteurs + ", avis="
				+ avis + "]";
	}

	// Accesseurs
	public void setId(long id) {
		this.id = id;
	}
	public String getTitre() {
		return titre;
	}
	public void setTitre(String titre) {
		this.titre = titre;
	}
	public int getAnnee() {
		return annee;
	}
	public void setAnnee(int annee) {
		this.annee = annee;
	}
	public int getDuree() {
		return duree;
	}
	public void setDuree(int duree) {
		this.duree = duree;
	}
	public String getSynopsis() {
		return synopsis;
	}
	public void setSynopsis(String synopsis) {
		this.synopsis = synopsis;
	}
	public Genre getGenre() {
		return genre;
	}
	public void setGenre(Genre genre) {
		this.genre = genre;
	}
	public Participant getRealisateur() {
		return realisateur;
	}
	public void setRealisateur(Participant realisateur) {
		this.realisateur = realisateur;
	}
	public List<Participant> getActeurs() {
		return acteurs;
	}
	public void setActeurs(List<Participant> acteurs) {
		this.acteurs = acteurs;
	}
	public List<Avis> getAvis() {
		return avis;
	}
	public void setAvis(List<Avis> avis) {
		this.avis = avis;
	}
}
