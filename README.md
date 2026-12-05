# Khadamat Admin (application de bureau)

Partie administration du projet KHADAMAT (Java 17, Swing, Maven, JDBC MySQL).

## Demarrage
1. MySQL demarre, schema `khadamat` present (cree par le backend Spring Boot).
2. Copier `db.properties.example` en `db.properties` et mettre le mot de passe MySQL.
3. IntelliJ : ouvrir ce dossier (pom.xml) > attendre l'import Maven > executer `com.khadamat.admin.Main`.
4. Connexion : un compte de role ADMIN de la table `users`.

## Fonctionnalites
- Tableau de bord (indicateurs, graphiques, top professionnels, rafraichissement automatique toutes les 15 s).
- Professionnels : score de risque sur 100 (annulations, note faible, signalements non clos, echecs de connexion).
- Moderation : verifications d'identite (CIN dechiffre si `security.cin-key` est renseignee) et signalements.
- Gestion : utilisateurs (suspension, reactivation, deverrouillage), reservations, categories.
- Journal d'audit : toutes les actions de l'administrateur (table `admin_audit_log`, seule table ajoutee).
- Export CSV (separateur `;`, UTF-8, s'ouvre dans Excel) depuis les ecrans Utilisateurs, Reservations,
  Professionnels et Journal d'audit.

## Tests
`mvn test` (ou clic droit sur `src/test/java` > Run All Tests dans IntelliJ).

## Livrer un jar executable
```
mvn package
java -jar target/khadamat-admin.jar
```
Lancer la commande depuis le dossier qui contient `db.properties` (ou ajouter `-Dkhadamat.config=chemin\db.properties`).
