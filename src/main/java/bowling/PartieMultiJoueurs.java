package bowling;

import java.util.*;

public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	//la liste serait vide si la partie n'est pas démarrée
	private final List<String> joueurs = new ArrayList<>();
	//la partie de chaque joueur retrouvée par son nom 
	private final Map<String, PartieMonoJoueur> parties = new HashMap<>();
	private int indiceJoueurCourant;

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur");
		}
		if (new HashSet<>(Arrays.asList(nomsDesJoueurs)).size() < nomsDesJoueurs.length) {
			throw new IllegalArgumentException("Deux joueurs ne peuvent pas avoir le même nom");
		}

		//pour effacer la partie precedente 
		joueurs.clear();
		parties.clear();
		indiceJoueurCourant = 0;

		for (String nom : nomsDesJoueurs) {
			joueurs.add(nom);
			parties.put(nom, new PartieMonoJoueur());
		}
		return prochainTir();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (joueurs.isEmpty()) {
			throw new IllegalStateException("La partie n'est pas démarrée");
		}
		if (!estTerminee()) {
			boolean leTourContinue = partieCourante().enregistreLancer(nombreDeQuillesAbattues);
			if (!leTourContinue) {
				passeAuJoueurSuivant();
			}
		}
		return prochainTir();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		PartieMonoJoueur partie = parties.get(nomDuJoueur);
		if (partie == null) {
			throw new IllegalArgumentException("Joueur inconnu");
		}
		return partie.score();
	}

	//Après le dernier joueur, on revient au premier 
	private void passeAuJoueurSuivant() {
		indiceJoueurCourant = (indiceJoueurCourant + 1) % joueurs.size();
	}
	private boolean estTerminee() {
		return partieCourante().estTerminee();
	}

	private PartieMonoJoueur partieCourante() {
		return parties.get(joueurs.get(indiceJoueurCourant));
	}

	//renvoie le message qui annonce le prochain tir ou bien la fin de la partie 
	private String prochainTir() {
		if (estTerminee()) {
			return "Partie terminée";
		}
		return String.format("Prochain tir : joueur %s, tour n° %d, boule n° %d",
				joueurs.get(indiceJoueurCourant),
				partieCourante().numeroTourCourant(),
				partieCourante().numeroProchainLancer());
	}
}
