# Guide de Test - Projet Carte de Bourse Étudiante

Ce projet contient deux parties : l'applet Java Card et l'application hôte. Voici comment les tester.

## 1. Test Rapide (Mode Simulation Intégrée)
Pour voir l'interface graphique et la logique métier immédiatement sans configurer de simulateur externe :

1.  **Compiler l'application hôte** :
    ```bash
    javac host/ScholarshipHostUI.java
    ```
2.  **Lancer l'application** :
    ```bash
    java host.ScholarshipHostUI
    ```
    *Note : Par défaut, le code contient une classe interne `MockAPDUCommunicator` qui simule la carte. Le PIN par défaut est `1234`.*

---

## 2. Test avec un Simulateur Java Card (Réel)
Pour un test complet avec l'applet chargée dans un simulateur :

### Étape A : Compiler l'Applet
Vous aurez besoin du Java Card SDK (ex: 2.2.2 ou 3.0.x).
1.  Compilez `StudentScholarshipApplet.java` en utilisant les bibliothèques du SDK (`api.jar`).
2.  Convertissez-le en fichier `.cap`.

### Étape B : Lancer le Simulateur
1.  Lancez votre simulateur (ex: `cref` ou `jcwde` du SDK Oracle, ou **JCardSim**).
2.  Chargez le fichier `.cap` et installez l'applet avec l'AID : `010203040500`.

### Étape C : Connecter l'Hôte
1.  Dans `ScholarshipHostUI.java`, remplacez l'instanciation du `MockAPDUCommunicator` par une instance de `APDUCommunicator` (fournie dans le projet).
2.  Recompilez et lancez l'application. Elle cherchera un lecteur de carte (ou le port du simulateur) pour envoyer les APDU réels.

---

## Scénarios de Test à Vérifier
1.  **Connexion** :
    - Saisissez un nom d'utilisateur (ex: "Étudiant").
    - Entrez le PIN `1234` -> Accès au tableau de bord.
    - Entrez le PIN `9999` -> Message d'erreur.
2.  **Tableau de Bord** : Cliquez sur "Actualiser" pour voir l'ID et le solde.
3.  **Débiter** :
    - Saisissez `500` -> Le solde diminue.
    - Saisissez `1500` -> Message "Plafond atteint".
4.  **Sécurité** : Tentez de débiter un montant supérieur au solde actuel.
