# BiblioJDBCL3

Application console Java (JDBC pur) de gestion des livres et des emprunts.

## Prérequis
Java 17+, Maven (ou IntelliJ), PostgreSQL 15+

## Création de la base
```sql
CREATE USER biblio WITH PASSWORD 'votre_mot_de_passe';
CREATE DATABASE biblio_l3 OWNER biblio;
```
Puis, connecté avec l'utilisateur `biblio`, exécuter `sql/schema-postgres.sql` puis `sql/data.sql`.

## Configuration
Copier `src/main/resources/db.properties.example` en `db.properties`
et renseigner le port et le mot de passe.

## Lancement
```
mvn clean package
mvn compile exec:java -Dexec.mainClass=sn.isi.biblio.Main
```
Dans IntelliJ : exécuter `sn.isi.biblio.Main`.

Les tests (`mvn test`) nécessitent la base démarrée.

## Architecture
ui → service → dao → base de données
