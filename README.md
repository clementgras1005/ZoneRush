# ZoneRush

Mini-jeu Bukkit 1.6.4 : les joueurs minent dans des zones délimitées par un admin, marquent des points, et s'affrontent sur des manches chronométrées avec récompense au gagnant.

## Commandes

- `/zone create <nom> [rayon]` — crée une zone (op uniquement)
- `/zone remove <nom>` — supprime une zone (op uniquement)
- `/zone list` — liste les zones
- `/zone where` — dans quelle zone je suis
- `/zone score` — mon score
- `/zone top` — top 5 des scores

## Fonctionnalités

- Création, suppression et persistance des zones (survit à un redémarrage du serveur).
- Points de minage selon le type de bloc cassé, configurables.
- Messages de gain de points groupés pour ne pas spammer le chat.
- Manches chronométrées qui s'enchaînent automatiquement, avec points de présence pour les joueurs dans une zone.
- Fin de manche : annonce du podium, récompense au gagnant, reset des scores, nouvelle manche.
- **Bonus** : récompenses tirées au sort avec un système de poids (un Nether Star très rare est possible).

## Config

Les réglages (rayon par défaut, points par bloc, durée de manche, récompenses) sont dans `config.yml`, pas codés en dur.

## Testé

Testé en solo en local sur un serveur Bukkit 1.6.4 : création de zones, minage, score, manches, récompenses pondérées. Pas de test multi-joueurs réel, pas de tests automatisés.

## Compatibilité

Compilé avec un JDK 8, écrit en Java 7 (pas de lambdas ni de streams) pour rester compatible Bukkit 1.6.4.
