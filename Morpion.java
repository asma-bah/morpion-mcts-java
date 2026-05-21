
import javax.swing.JOptionPane;

/**
 * Cette classe gere la mise en place du jeu de morpion et le choix du mode de jeu (Joueur vs Joueur ou Joueur vs IA).
 * Elle affiche une boite de dialogue pour permettre à l'utilisateur de choisir son adversaire.
 * En fonction du choix de l'utilisateur, elle peut initialiser un plateau de morpion
 * 
 */
public class Morpion {

    public static void main(String [] args){
        String [] options = {"Joueur vs Joueur", "Joueur vs IA"};
        int choix = JOptionPane.showOptionDialog(
            null, 
            "Choisissez votre adversaire :",
            "Morpion", 
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            options, 
            options[0]
        );

       new PlateauMorpion(choix == 1);
    }
}