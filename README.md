# Morpion MCTS Java

Jeu de Morpion (Tic-Tac-Toe) en Java avec une IA basée sur l'algorithme **Monte Carlo Tree Search (MCTS)**.

## Modes de jeu

- **Joueur vs Joueur** — deux joueurs humains sur le même ordinateur
- **Joueur vs IA** — affrontez une IA qui ne perd jamais

## Fichiers

| Fichier | Rôle |
|---|---|
| `Morpion.java` | Point d'entrée, choix du mode de jeu |
| `PlateauMorpion.java` | Interface graphique du plateau |
| `Game.java` | Logique du jeu (plateau, victoire, match nul) |
| `StrategieIA.java` | IA basée sur MCTS |
| `EtatJeu.java` | États possibles du jeu |

## Compilation et exécution

Prérequis : **Java 8 ou supérieur**

```bash
# Cloner le repo
git clone https://github.com/<votre-pseudo>/morpion-mcts-java.git
cd morpion-mcts-java

# Compiler
javac *.java

# Lancer
java Morpion
```

## Comment jouer

1. Une fenêtre s'ouvre et vous demande de choisir le mode de jeu.
2. Le **Joueur 1** joue avec les **X**, le **Joueur 2** (ou l'IA) avec les **O**.
3. Cliquez sur une case pour jouer votre coup.
4. À la fin de la partie, vous pouvez rejouer ou quitter.

## L'algorithme MCTS

L'IA utilise le **Monte Carlo Tree Search** en 4 étapes :
1. **Sélection** — choisit le nœud le plus prometteur via la formule UCB1
2. **Expansion** — explore un nouveau coup possible
3. **Simulation** — joue aléatoirement jusqu'à la fin de la partie
4. **Rétropropagation** — met à jour les scores dans l'arbre

Une heuristique de sécurité s'applique avant le MCTS : l'IA gagne immédiatement si elle le peut, et bloque le joueur s'il est sur le point de gagner.