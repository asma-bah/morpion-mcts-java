

public class Game {

    private int[][] grille;
    private int indicateur = 1; // represente le numero du joueur courant
    private boolean partieTerminer = false;

    public Game(int taille) {
        this.grille = new int[taille][taille];
        initialisationGrille();
    }

    public void initialisationGrille() {
        for (int i = 0; i < this.grille.length; ++i)
            for (int j = 0; j < this.grille.length; ++j)
                this.grille[i][j] = 0; //on les initialise à 0 pour indiquer que les cases sont vides
    }

    // méthodes pour vérifier les alignements gagnants
    public boolean alignementLignes(int li) {
        for (int i = 0; i < this.grille[li].length; ++i)
            if (this.grille[li][i] != this.indicateur) return false;
        return true;
    }

    // vérifie si le joueur courant a aligné tous ses pions dans la colonne col
    public boolean alignementColonnes(int col) {
        for (int i = 0; i < this.grille[0].length; ++i)
            if (this.grille[i][col] != this.indicateur) return false;
        return true;
    }

    // vérifie si le joueur courant a aligné tous ses pions dans la diagonale principale
    public boolean alignementDiagonalePrincipal() {
        for (int i = 0; i < this.grille.length; ++i)
            if (this.grille[i][i] != this.indicateur) return false;
        return true;
    }

    // vérifie si le joueur courant a aligné tous ses pions dans la diagonale secondaire
    public boolean alignementDiagonaleSecondaire() {
        for (int i = this.grille.length - 1; i >= 0; --i)
            if (this.grille[i][this.grille.length - i - 1] != this.indicateur) return false;
        return true;
    }

    // vérifie si la partie est nulle (plus de cases libres)
    public boolean partieNulle() {
        for (int i = 0; i < this.grille.length; ++i)
            for (int j = 0; j < this.grille[i].length; ++j)
                if (this.grille[i][j] == 0) return false;
        return true;
    }

    // méthode qui joue un tour de jeu en (x, y) pour le joueur courant et retourne l'état du jeu après le coup
    public EtatJeu jouer(int x, int y) {
        // si la partie est déjà terminée, on ne peut plus jouer
        if (this.partieTerminer) return EtatJeu.PARTIE_TERMINEE;

        // vérifie que les coordonnées sont dans la grille
        int taille = this.grille.length;
        if (x < 0 || y < 0 || x >= taille || y >= taille) return EtatJeu.HORS_GRILLE;

        // vérifie que la case est libre
        if (this.grille[x][y] != 0) return EtatJeu.CASE_OCCUPEE;

        // joue le coup en plaçant le pion du joueur courant
        this.grille[x][y] = this.indicateur;

        // vérifie si le joueur courant a gagné
        if (aGagne(x, y)) {
            this.partieTerminer = true;
            return EtatJeu.VICTOIRE;
        }

        // vérifie si la partie est nulle (plus de cases libres)
        if (partieNulle()) {
            this.partieTerminer = true;
            return EtatJeu.MATCH_NUL;
        }

        // passe au joueur suivant
        this.indicateur = (this.indicateur == 1) ? 2 : 1;
        return EtatJeu.EN_COURS;
    }

    // vérifie si le joueur courant a gagné après avoir joué en (x, y)
    // on optimise en vérifiant les diagonales seulement si (x,y) est dessus
    private boolean aGagne(int x, int y) {
        return alignementLignes(x) 
            || alignementColonnes(y)
            || (x == y && alignementDiagonalePrincipal())
            || (x + y == this.grille.length - 1 && alignementDiagonaleSecondaire());
    }

    /// méthode pour afficher la grille dans la console (utile pour le mode console)
    public void afficherGrille() {
        for (int i = 0; i < this.grille.length; ++i) {
            for (int j = 0; j < this.grille[i].length; ++j)
                System.out.print(this.grille[i][j] + " | ");
            System.out.println();
        }
        System.out.println();
    }

    // getters et setters
    public int getIndicateur() { 
        return indicateur; 
    }
    public void setIndicateur(int indicateur) { 
        this.indicateur = indicateur; 
    }
    public int[][] getPlateau() { 
        return grille; 
    }
}