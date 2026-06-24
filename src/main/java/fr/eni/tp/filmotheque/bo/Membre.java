package fr.eni.tp.filmotheque.bo;

import java.util.Objects;

public class Membre extends Personne {
	private static final long serialVersionUID = 1L;
	private String pseudo;
	private String motDePasse;
	private boolean admin = false;
	
	public Membre() {
	}
	
	public Membre(String nom, String prenom) {
		super(nom, prenom);
	}
	
	public Membre(long id, String nom, String prenom) {
		super(nom, prenom);
	}
	
	public Membre(long id, String nom, String prenom, String pseudo, String motDePasse) {
		super(id, nom, prenom);
		this.pseudo = pseudo;
		this.motDePasse = motDePasse;
	}

	
	public Membre(String nom, String prenom, String pseudo, String motDePasse) {
		super(nom, prenom);
		this.pseudo = pseudo;
		this.motDePasse = motDePasse;
	}
	

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + Objects.hash(admin, motDePasse, pseudo);
		return result;
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Membre other = (Membre) obj;
		return admin == other.admin && Objects.equals(motDePasse, other.motDePasse)
				&& Objects.equals(pseudo, other.pseudo);
	}
	

	@Override
	public String toString() {
		return "Membre [pseudo=" + pseudo + ", motDePasse=" + motDePasse + ", admin=" + admin + ", id=" + id + ", nom="
				+ nom + ", prenom=" + prenom + "]";
	}

	// Accesseurs
	public String getPseudo() {
		return pseudo;
	}
	public void setPseudo(String pseudo) {
		this.pseudo = pseudo;
	}
	public String getMotDePasse() {
		return motDePasse;
	}
	public void setMotDePasse(String motDePasse) {
		this.motDePasse = motDePasse;
	}
	public boolean isAdmin() {
		return admin;
	}
	public void setAdmin(boolean admin) {
		this.admin = admin;
	}

	

	
}
