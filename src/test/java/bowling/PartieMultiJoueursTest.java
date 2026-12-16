package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PartieMultiJoueursTest {

	private static final String[] PIERRE_ET_PAUL = { "Pierre", "Paul" };

	private IPartieMultiJoueurs partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	void exempleDeLEnonce() {
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(PIERRE_ET_PAUL));
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 2", partie.enregistreLancer(5));
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1", partie.enregistreLancer(3));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 1", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 2", partie.enregistreLancer(7));
		assertEquals("Prochain tir : joueur Paul, tour n° 2, boule n° 1", partie.enregistreLancer(3));
		assertEquals(18, partie.scorePour("Pierre"));
		assertEquals(10, partie.scorePour("Paul"));
	}

	@Test
	void joueurInconnu() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		IllegalArgumentException erreur = assertThrows(IllegalArgumentException.class,
				() -> partie.scorePour("Jacques"));
		assertEquals("Joueur inconnu", erreur.getMessage());
	}

	@Test
	void ilFautAuMoinsUnJoueur() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(null));
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(new String[0]));
	}

	@Test
	void deuxJoueursNePeuventPasAvoirLeMemeNom() {
		String[] doublon = { "Pierre", "Pierre" };
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(doublon));
	}

	@Test
	void pasDeLancerAvantLeDebutDeLaPartie() {
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	void unJoueurSeulEnchaineSesTours() {
		partie.demarreNouvellePartie(new String[] { "Pierre" });
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 1", partie.enregistreLancer(10));
	}

	@Test
	void laPartieSeTermineApresLeDernierJoueur() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		lancerPlusieurs(38, 1); //il reste le dernier tour de Paul
		assertEquals("Prochain tir : joueur Paul, tour n° 10, boule n° 2", partie.enregistreLancer(1));
		assertEquals("Partie terminée", partie.enregistreLancer(1));
		assertEquals(20, partie.scorePour("Pierre"));
		assertEquals(20, partie.scorePour("Paul"));
	}

	@Test
	void unLancerApresLaFinNeChangeRien() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		lancerPlusieurs(40, 1);
		assertEquals("Partie terminée", partie.enregistreLancer(5));
		assertEquals(20, partie.scorePour("Pierre"));
	}

	@Test
	void unePartieParfaitePourTousLesJoueurs() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		lancerPlusieurs(18, 10); //Où on en est après 18 strikes
		partie.enregistreLancer(10);
		assertEquals("Prochain tir : joueur Pierre, tour n° 10, boule n° 3", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Paul, tour n° 10, boule n° 1", partie.enregistreLancer(10));
		lancerPlusieurs(2, 10);
		assertEquals("Partie terminée", partie.enregistreLancer(10));
		assertEquals(300, partie.scorePour("Pierre"));
		assertEquals(300, partie.scorePour("Paul"));
	}

	@Test
	void unLancerInvalideNeChangePasDeJoueur() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		partie.enregistreLancer(7);
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(5));
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1", partie.enregistreLancer(2));
		assertEquals(9, partie.scorePour("Pierre"));
	}

	@Test
	void onPeutRecommencerUnePartie() {
		partie.demarreNouvellePartie(PIERRE_ET_PAUL);
		partie.enregistreLancer(10);
		assertEquals("Prochain tir : joueur Marie, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(new String[] { "Marie", "Paul" }));
		assertEquals(0, partie.scorePour("Paul"));
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Pierre"));
	}

	//pour faciliter l'écriture des tests
	private void lancerPlusieurs(int n, int quilles) {
		for (int i = 0; i < n; i++) {
			partie.enregistreLancer(quilles);
		}
	}
}
