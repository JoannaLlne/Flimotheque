package fr.eni.tp.filmotheque.bo;

public class Participant extends Personne {

	private static final long serialVersionUID = 1L;

	public Participant(long id, String nom, String prenom) {
		super(id, nom, prenom);
	}

	public Participant(String nom, String prenom) {
		super(nom, prenom);
	}
	
	public Participant() {
	}

	@Override
	public String toString() {
		return "Participant [id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", getId()=" + getId() + ", getNom()="
				+ getNom() + ", getPrenom()=" + getPrenom() + ", toString()=" + super.toString() + ", hashCode()="
				+ hashCode() + ", getClass()=" + getClass() + "]";
	}
	
	
}
