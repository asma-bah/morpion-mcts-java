
import java.awt.*;
import javax.swing.*;


/**
 * PlateauMorpion gere l'affichage du plateau de morpion et les interactions avec les joueurs.
 * Elle peut être utilisée pour les deux modes de jeu : Joueur vs Joueur et Joueur vs IA.
 * En fonction du mode de jeu choisi, elle peut initialiser un plateau de morpion et gérer les tours de jeu,
 *  les vérifications de victoire, et les mises à jour de l'affichage du plateau.
 * Mode 1 : Joueur vs Joueur
 * Mode 2 : Joueur vs IA
 */
public class PlateauMorpion {
    
    private JFrame frame;
    private JButton[][] boutons = new JButton[3][3];
    private Game game;
    private boolean modeIA; //true pour Joueur vs IA, false pour Joueur vs Joueur
    private boolean  tourJoueur = true; //utilisé uniquement en mode IA

    public PlateauMorpion(boolean modeIA) {
        this.modeIA = modeIA;
        this.game = new Game(3);
        construireUI();
    }

    private void construireUI() {
        String titre = modeIA ? "Morpion - Joueur vs IA" : "Morpion - Joueur vs Joueur";
        frame = new JFrame(titre);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 500);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new GridLayout(3,3));


        for(int i = 0; i < 3; ++i){
            for(int j = 0; j < 3; ++j){
                JButton b = new JButton();
                b.setFont(new Font("Serif", Font.BOLD, 60));

                final int li = i, col = j;
                b.addActionListener(e->cliquerCase(li,col));
                boutons[i][j] = b;
                frame.add(b);
                           
            }
        }
        frame.setVisible(true); //rend visible la fenetre
        
    }

    //methode qui permet de cliquer sur une case de la grille et de jouer un tour de jeu
    private void cliquerCase(int x, int y) {
        //en mode IA, bloquer si c'est le tour de l'IA pour eviter que le joueur puisse cliquer pendant le tour de l'IA
        if (modeIA && !tourJoueur) return;

        int joueur = game.getIndicateur(); //recupere le numero du joueur courant (1 ou 2)
        boutons[x][y].setText(joueur == 1 ? "X" : "O"); //affiche X pour le joueur 1 et O pour le joueur 2
        EtatJeu etat = game.jouer(x, y); //joue le tour et recupere l'etat du jeu apres le tour

        boutons[x][y].setEnabled(false); //desactive le bouton pour eviter de cliquer dessus a nouveau

        if(etat == EtatJeu.VICTOIRE){
            afficherFinPartie("Bravo ! Le joueur " + joueur + " a gagné !", "Victoire");
            return;
        }
        if(etat == EtatJeu.MATCH_NUL){
            afficherFinPartie("Match nul ! Personne n'a gagné !", "Fin de la partie");
            return;
        }

        //si mode IA, déclencher le coup automatique de l'IA 
        if(modeIA){
            tourJoueur = false;
            Timer timer = new Timer(300, e->jouerIA());
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void afficherFinPartie(String message, String titre) {
        JOptionPane.showMessageDialog(frame, message, titre, JOptionPane.INFORMATION_MESSAGE);
        int choix = JOptionPane.showConfirmDialog(frame, "Voulez-vous rejouer ? ", "Fin de la partie", JOptionPane.YES_NO_OPTION);
       
        if (choix == JOptionPane.YES_OPTION) {
            frame.dispose(); //ferme la fenetre actuelle
            new PlateauMorpion(modeIA);
        }
        else {
            frame.dispose(); //ferme la fenetre pour quitter le jeu
        }
    }

    private void jouerIA() {
       int[] coup = StrategieIA.coupIA(game); //recupere le coup choisi par l'IA
       if(coup == null) return; //si coup est null, cela signifie que la partie est terminée (match nul ou victoire de l'IA
       
       boutons[coup[0]][coup[1]].setText("O"); //affiche O pour le coup de l'IA
       EtatJeu etat = game.jouer(coup[0], coup[1]);
       boutons[coup[0]][coup[1]].setEnabled(false); //desactive le bouton pour eviter de cliquer dessus a nouveau

       if(etat == EtatJeu.VICTOIRE){
            afficherFinPartie("L'IA a gagné ! Mieux vaut s'entrainer pour la battre la prochaine fois !", "Victoire de l'IA");
            return;
        }
        if(etat == EtatJeu.MATCH_NUL){
            afficherFinPartie("Match nul ! Personne n'a gagné !", "Fin de la partie");
            return;
        }


       tourJoueur = true; //apres le tour de l'IA, c'est au tour du joueur
    }
}
