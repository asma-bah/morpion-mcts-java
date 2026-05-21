import java.util.ArrayList;
import java.util.List;

/**
 * L'IA est basé sur le principe de Monte Carlo Tree Search (MCTS) 
 * Avec une heuristique de sécurité avant le mcts : 
 *  1 - Si l'IA peut gagner immédiatement, elle joue cette case
 *  2 - Si le joueur peut gagner au prochain tour, elle bloque cette case
 * 3 - Si aucune des deux conditions n'est vérifiée, elle utilise le MCTS pour choisir le meilleur coup
 */



public class StrategieIA {

    //nombre de simulations pour le MCTS
    private static final int NB_SIMULATIONS = 5000;

    //constante d'exploration pour le MCTS
    private static final double C = Math.sqrt(2);


    // ======= Heuristique de sécurité (gagner ou bloquer )=====
    public static int[] coupIA(Game game){
        int[][] grille = game.getPlateau();
        int joueurIA = game.getIndicateur(); //2 c'est le joueur IA,
        int joueurAdverse = (joueurIA == 2) ? 1 : 2; //si IA est 2, l'adversaire est 1 et vice versa


        // 1 -  verifie si l'IA peut gagner ce tour 
        for(int i = 0; i < grille.length; ++i){
            for(int j = 0; j < grille.length; ++j){
                if(grille[i][j] == 0 && estCoupGagnant(grille, i, j, joueurIA)){    
                    return new int[]{i, j}; //joue cette case pour gagner
                }
            }

        }
        //2 - verifie si le joueur adverse peut gagner au prochain tour et bloque cette case
        for(int i  = 0; i < grille.length; ++i){
            for(int j = 0; j < grille.length; ++j){
                if(grille[i][j] == 0 && estCoupGagnant(grille, i, j, joueurAdverse)){
                    return new int[]{i, j}; //bloque cette case pour eviter que l'adversaire gagne
                }
            }
        }

        //3 - si aucune des deux conditions n'est vérifiée, utilise le MCTS pour choisir le meilleur coup
        int[][] copie = copierGrille(grille);
        NoeudMCTS racine = new NoeudMCTS(copie, joueurIA, -1, -1, null);

        //entraine le MCTS en simulant plusieurs parties à partir de la racine
        for(int it = 0; it < NB_SIMULATIONS; ++it){
            NoeudMCTS noeud = selectionner(racine);
            double resultat = simuler(noeud);
            retropropager(noeud, resultat);
        }

        //le meilleure enfant est celui qui a été visité le plus de fois
        NoeudMCTS meilleurNoeud = null;
        for(NoeudMCTS enfant : racine.getEnfants()){
            if(meilleurNoeud == null || enfant.visites > meilleurNoeud.visites){
                meilleurNoeud = enfant;
            }
        }

        if(meilleurNoeud == null){
            return premiereCaseLibre(grille); //si aucun coup n'est trouvé, joue la premiere case libre
        }

        return new int[]{meilleurNoeud.ligne, meilleurNoeud.colonne}; //jouer coup choisi par le MCTS
    }

    //methode qui verifie si jouer le coup (x,y) pour le joueur donné permet de gagner la partie
    private static boolean estCoupGagnant(int[][] grille, int li, int col, int joueur){
        int n = grille.length;
        grille[li][col] = joueur; //joue le coup sur la grille 'juste de maniere temporaire pour verifier si c'est gagnant
        boolean gagne = false;

        //verifie l'alignement des lignes pour voir si le joueur va gagné
        boolean alignementLignes = true;
        for(int j = 0; j < n; ++j){
            if(grille[li][j] != joueur){
                alignementLignes = false;
                break;
            }
        }
        if(alignementLignes) gagne = true;

        //verifie l'alignement des colonnes pour voir si le joueur va gagné
        boolean alignementColonnes = true;
        for(int i = 0; i < n; ++i){
            if(grille[i][col] != joueur){
                alignementColonnes = false;
                break;
            }
        }
        if(alignementColonnes) gagne = true;

        //verifie l'alignement de la diagonale principale pour voir si le joueur va gagné
        if(!gagne && li == col){
            boolean alignementDiagonalePrincipal = true;
            for(int i = 0; i < n; ++i){
                if(grille[i][i] != joueur){
                    alignementDiagonalePrincipal = false;
                    break;
                }
            }
            if(alignementDiagonalePrincipal) gagne = true;
        }

        //verifie l'alignement de la diagonale secondaire pour voir si le joueur va gagné
        if(!gagne && li + col == n - 1){
            boolean alignementDiagonaleSecondaire = true;
            for(int i = 0; i < n; ++i){
                if(grille[i][n - i - 1] != joueur){
                    alignementDiagonaleSecondaire = false;
                    break;
                }
            }
            if(alignementDiagonaleSecondaire) gagne = true;
        }

        //restaure la grille à son état initial avant de jouer le coup
        grille[li][col] = 0;

        return gagne; //retourne true si jouer ce coup permet de gagner la partie, sinon retourne false
    }


    //================== Le MCTS =========================== //
    //methode qui selectionne un noeud à développer en utilisant la formule UCB1
    private static NoeudMCTS selectionner(NoeudMCTS noeud){
        while(!estTerminal(noeud.grille) && noeud.estPleinementDeveloppee()){
            noeud = meilleurNoeudUCB1(noeud);
        }
        if(!estTerminal(noeud.grille)){
            noeud = etendre(noeud);
        }
        return noeud;
    }

    //methode qui etend un noeud en ajoutant un enfant pour un coup non encore exploré
    private static NoeudMCTS etendre(NoeudMCTS noeud){
        List<int[]> nonExplores = coupsNonExplores(noeud);
        if(nonExplores.isEmpty()) 
            return noeud; //si tous les coups ont été explorés, retourne le noeud lui même
       
        int[] coup = nonExplores.get(0);
        int[][] nouvelleGrille = copierGrille(noeud.grille);
        nouvelleGrille[coup[0]][coup[1]] = noeud.joueurCourant; //joue le coup pour créer la nouvelle grille de l'enfant
        int joueurSuivant = (noeud.joueurCourant == 1) ? 2 : 1; //le joueur suivant est l'adversaire du joueur courant

        NoeudMCTS enfant = new NoeudMCTS(nouvelleGrille, joueurSuivant, coup[0], coup[1], noeud);
        noeud.ajouterEnfant(enfant); //ajoute l'enfant au noeud
        
        return enfant; //retourne le nouvel enfant créé
    }

    //methode qui simule une partie aléatoire à partir d'un noeud donné et retourne le résultat de la simulation (1 si victoire de l'IA, 0 pour match nul, -1 pour victoire de l'adversaire)
    private static double simuler(NoeudMCTS noeud){
        int[][] grilleSimulee = copierGrille(noeud.grille);
        int joueurSimule = noeud.joueurCourant;

        while(true){
            List<int[]> libres = casesLibres(grilleSimulee);
            if(libres.isEmpty()) return 0.0; //match nul si il n'y a

            int[] coup = libres.get((int) (Math.random() * libres.size())); //choisit un coup aléatoire parmi les cases libres
            grilleSimulee[coup[0]][coup[1]] = joueurSimule; //joue le coup sur la grille simulée

            if(aGagnee(grilleSimulee, joueurSimule)){
                return (joueurSimule == 2) ? 1.0 : -1.0; //retourne 1 si l'IA gagne, -1 si l'adversaire gagne
            }

            joueurSimule = (joueurSimule == 1) ? 2 : 1; //change de joueur pour la simulation
        }
    }

    //methode qui retropropage le résultat d'une simulation en mettant à jour les statistiques des noeuds sur le chemin du noeud simulé jusq'a la racine
    private static void retropropager(NoeudMCTS noeud, double resultat){
        NoeudMCTS courant = noeud;
        while(courant != null){
            courant.visites++; //incrémente le nombre de visites du noeud
            courant.score += resultat; //ajoute le résultat de la simulation au score du noeud
            courant = courant.parent; //remonte vers le parent du noeud
        }
    }

    //=================== Méthodes utilitaires du MCTS =========================== //

    //methide qui caclule le meilleur enfant d'un noeud en utilisant la formule UCB1
    private static NoeudMCTS meilleurNoeudUCB1(NoeudMCTS noeud){
        NoeudMCTS meilleur = null;
        double meilleurValeur = Double.NEGATIVE_INFINITY;

        for(NoeudMCTS enfant : noeud.enfants){
            double val = (enfant.score / enfant.visites)
                + C * Math.sqrt(Math.log(noeud.visites) / enfant.visites); //formule UCB1
            
                if(val > meilleurValeur){
                    meilleurValeur = val;
                    meilleur = enfant;
                }
        }
        return meilleur;
    }

    //methode qui retourne la liste des coups non encore explorés pour un noeud donné
    private static List<int[]> coupsNonExplores(NoeudMCTS noeud){
        List<int[]> libres = casesLibres(noeud.grille);
        List<int[]> nonExplores = new ArrayList<>();

        for(int[] c : libres){
            boolean dejaExplore = false; 

            for(NoeudMCTS enfant : noeud.enfants){
                if(enfant.ligne == c[0] && enfant.colonne == c[1]){
                    dejaExplore = true; //ce coup a déjà été exploré
                    break;
                }
            }
            if(!dejaExplore){
                nonExplores.add(c); //ajoute le coup à la liste des coups non explorés
            }
        }
        return nonExplores; //retourne la liste des coups non encore explorés
    }

    //============ Utilitaires pour manipuler la grille du jeu =============== //

    //methode qui retourne une copie de la grille donnée en parametre
    private static int[][] copierGrille(int[][] grille){
        int n = grille.length;
        int[][] copie = new int[n][n];

        for(int i = 0; i < n; ++i){
            copie[i] = grille[i].clone(); //copie chaque ligne de la grille
        }

        return copie;
    }

    //methode qui retourne la premiere case libre de la grille (utilisée si le MCTS ne trouve aucun coup)
    private static int[] premiereCaseLibre(int[][] grille){
        for(int i = 0; i < grille.length; ++i){
            for(int j = 0; j < grille.length; ++j){
                if(grille[i][j] == 0){
                    return new int[]{i, j}; //retourne les coordonnées de la première case libre trouvée
                }
            }
        }
        return null; //retourne null si aucune case n'est libre
    }

    //methode qui retourne la liste des cases libres dans la grille donnée
    private static List<int[]> casesLibres(int[][] grille){
        List<int[]> libres = new ArrayList<>();
        for(int i = 0; i < grille.length; ++i){
            for(int j = 0; j < grille.length; ++j){
                if(grille[i][j] == 0){
                    libres.add(new int[]{i, j}); //ajoute les coordonnées de la case libre à la liste
                }
            }
        }
        return libres; //retourne la liste des cases libres
    }

    //methode qui verifie si un joueur donné a gagné la partie avec la grille donnée
    private static boolean aGagnee(int[][] grille, int joueur){
        int n = grille.length;

        //on verifie s'il a gagné avec les lignes et colonnes 
        for(int i = 0; i < n; ++i){
            boolean agagnee = true;
            for(int j = 0; j < n; ++j){
                if(grille[i][j] != joueur){
                    agagnee = false;
                    break;
                }
            }
            if(agagnee) return true; //le joueur a gagné en alignant une ligne

            agagnee = true;
            for(int j = 0; j < n; ++j){
                if(grille[j][i] != joueur){
                    agagnee = false;
                    break;
                }
            }
            if(agagnee) return true; //le joueur a gagné en alignant une colonne

        }
        //on veriie s'il a gagné avec les diagonales
        boolean agagnee = true;
        for(int i = 0; i < n; ++i){
            if(grille[i][i] != joueur){
                agagnee = false;
                break;
            }
        }
        if(agagnee) return true; //le joueur a gagné en alignant la diagonale principale

        agagnee = true;
        for(int i = 0; i < n; ++i){
            if(grille[i][n - i - 1] != joueur){
                agagnee = false;
                break;
            }
        }
        if(agagnee) return true; //le joueur a gagné en alignant la diagonale secondaire

        return false; //le joueur n'a pas gagné
    }

    //methode qui verifie si la grille donnée correspond à un état terminal (victoire de l'un des joueurs ou match nul)
    private static boolean estTerminal(int[][] grille){
        return aGagnee(grille, 1) || aGagnee(grille, 2) || casesLibres(grille).isEmpty(); //retourne true si l'un des joueurs a gagné ou s'il n'y a plus de cases libres (match nul),
    }

    //methode qui fait la retrocompatilité avec PlateauMorpion en verifiant si le coup est un coup gagnant pour le joueur IA 
    public static boolean coupGagnantIA(Game game, int x, int y, int indicateur){
        int[][] grille = game.getPlateau();
        int original = grille[x][y];
        int ancienIndicateur = game.getIndicateur(); 

        grille[x][y] = indicateur; //joue le coup sur la grille du jeu pour vérifier si c'est gagnant
        game.setIndicateur(indicateur); //met à jour l'indicateur du jeu pour que les vérifications de victoire soient correctes
        boolean gagnant = game.alignementLignes(x) || game.alignementColonnes(y) || 
                            game.alignementDiagonalePrincipal() || game.alignementDiagonaleSecondaire(); //verifie si ce coup est gagnant pour le joueur IA
       
        grille[x][y] = original; //restaure la grille à son état initial
        game.setIndicateur(ancienIndicateur); //restaure l'indicate

        return gagnant; //retourne true si ce coup est gagnant pour le joueur IA, sinon retourne false
    }
    

    //==================== Classe interne pour représenter un noeud du MCTS ===================== //
    private static class NoeudMCTS {
        int[][] grille; //état de la grille à ce noeud
        int joueurCourant; //le joueur qui doit jouer à ce noeud
        int ligne, colonne; //le coup joué pour arriver à ce noeud (ligne et colonne)
        NoeudMCTS parent; //le noeud parent dans l'arbre du MCTS
        List<NoeudMCTS> enfants; //la liste des enfants de ce noeud
        int visites; //le nombre de fois que ce noeud a été visité pendant les simulations
        double score ; //le score cumulé des simulations passées par ce noeud (utilisé pour le calcul de l'UCB1)

        public NoeudMCTS(int[][] grille, int joueurCourant, int ligne, int colonne, NoeudMCTS parent){
            this.grille = grille;
            this.joueurCourant = joueurCourant;
            this.ligne = ligne;
            this.colonne = colonne;
            this.parent = parent;
            this.enfants = new ArrayList<>();
            this.visites = 0;
            this.score = 0.0;
        }

        public List<NoeudMCTS> getEnfants(){
            return this.enfants; //retourne la liste des enfants de ce noeud
        }

        public void ajouterEnfant(NoeudMCTS enfant){
            this.enfants.add(enfant); //ajoute un enfant à la liste des enfants de ce noeud
        }

        public boolean estPleinementDeveloppee(){
            if(estTerminal(this.grille)){
                return true;
            }
            int libres = 0;
            for(int[] lignes : this.grille){
                for(int c : lignes){
                    if(c == 0) libres++; //compte le nombre de cases libres dans la grille
                }
            }
            return this.enfants.size() == libres; //retourne true si tous les coups possibles ont été explorés (nombre d'enfants égal au nombre de cases libres), sinon retourne false
        }

        private boolean estTerminal(int [][] grille){
            return aGagne(grille, 1) || aGagne(grille, 2) || casesLibresVide(grille) == false; //retourne true si l'un des joueurs a gagné ou s'il n'y a plus de cases libres (match nul),
        }

        private boolean aGagne(int [][] grille, int joueur){
            int n = grille.length;

            //on verifie s'il a gagné avec les lignes et colonnes 
            for(int i = 0; i < n; ++i){
                boolean agagnee = true;
                for(int j = 0; j < n; ++j){
                    if(grille[i][j] != joueur){
                        agagnee = false;
                        break;
                    }
                }
                if(agagnee) return true; //le joueur a gagné en alignant une ligne

                agagnee = true;
                for(int j = 0; j < n; ++j){
                    if(grille[j][i] != joueur){
                        agagnee = false;
                        break;
                    }
                }
                if(agagnee) return true; //le joueur a gagné en alignant une colonne

            }
            //on veriie s'il a gagné avec les diagonales
            boolean agagnee = true;
            for(int i = 0; i < n; ++i){
                if(grille[i][i] != joueur){
                    agagnee = false;
                    break;
                }
            }
            if(agagnee) return true; //le joueur a gagné en alignant la diagonale principale

            agagnee = true;
            for(int i = 0; i < n; ++i){
                if(grille[i][n - i - 1] != joueur){
                    agagnee = false;
                    break;
                }
            }
            if(agagnee) return true; //le joueur a gagné en alignant la diagonale secondaire

            return false; //le joueur n'a pas gagné
        }

        private boolean casesLibresVide(int[][] grille){
            for(int i = 0; i < grille.length; ++i){
                for(int j = 0; j < grille.length; ++j){
                    if(grille[i][j] == 0){
                        return true; //il y a au moins une case libre dans la grille
                    }
                }
            }
            return false; //il n'y a plus de cases libres dans la grille
        }
    }
}



