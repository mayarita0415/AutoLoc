# AutoLoc — Validation des TP

## 1. Ouvrir et démarrer le projet (Windows)

1. Décompresser le ZIP. Ouvrir le dossier **AutoLoc/autoloc-api** dans IntelliJ IDEA (ou son fichier pom.xml comme projet Maven).
2. Sélectionner un JDK 17 ou supérieur (File > Project Structure > Project SDK).
3. Recharger Maven (onglet Maven > Reload All Maven Projects).
4. Pour la validation, démarrer **le profil demo**, qui utilise H2 en mémoire et ne touche pas à MySQL.

Dans le terminal PowerShell d'IntelliJ, dans autoloc-api :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Ou Run > Edit Configurations > Active profiles : `demo` > lancer AutolocApiApplication.

Attendre dans la console : `Started AutolocApiApplication`.

- Swagger : http://localhost:8081/api/swagger-ui/index.html
- API : http://localhost:8081/api
- Le profil demo efface ses données quand le serveur s'arrête : **redémarrer avant de rejouer la collection complète**.
- Si le port 8081 est déjà utilisé, arrêter l'autre programme ou changer le port ET la variable baseUrl dans Postman.

### Mode MySQL d'origine (sans demo)

Démarrer MySQL/XAMPP sur 3306. Par défaut la base autoloc_db est créée si elle n'existe pas. Le compte root et le port restent ceux du projet initial. Si nécessaire, définir le mot de passe dans le terminal :

```powershell
$env:DB_PASSWORD="ton_mot_de_passe"
.\mvnw.cmd spring-boot:run
```

Ne pas écraser la base existante. Le mode normal a `ddl-auto=update` et les heures cron réelles. Les routes /demo/schedulers ne sont pas exposées en mode normal.

## 2. Postman (pas besoin de saisir les IDs)

1. Ouvrir Postman > **Import** > sélectionner AutoLoc-TP.postman_collection.json à la racine du projet.
2. Dans Collections, ouvrir **AutoLoc - Validation TP complete**.
3. Vérifier dans Variables : `baseUrl = http://localhost:8081/api`.
4. Ne pas modifier les autres variables, elles sont alimentées par les scripts de test.
5. Exécuter les requêtes dans l'ordre. Pour une validation rapide, cliquer sur les trois points de la collection > Run collection > Run AutoLoc. Le dossier 01 crée le jeu de données, puis les autres dossiers testent les services. On peut aussi envoyer chaque requête avec Send pour les captures.
6. Après un run complet, redémarrer le serveur demo si tu veux rejouer à partir de zéro. Ne pas exécuter deux fois les POST de préparation sur la même base.

Les dates sont calculées automatiquement à partir du jour du test (heure de Tunis) et les identifiants sont stockés à partir des réponses. Les ID affichés ici sont des variables Postman, pas des valeurs à recopier manuellement.

## 3. Les cinq affectations (dossier 02)

| Test | Méthode et route (préfixe /api) | Résultat attendu |
|---|---|---|
| A1 | PATCH /reservations/{{reservationId}}/affecter-client?nom={{nom}}&prenom=Mayar | 200, clientId renseigné |
| A2 | PATCH /vehicules/{{vehiculeId}}/equipements/{{equipementId}} | 200, equipementIds contient l'ID |
| A3 | PATCH /vehicules/affecter-maintenance?description=Revision-{{runId}}&immatriculation={{immatriculationLibre}} | 200, maintenanceIds contient l'ID |
| A4 | PATCH /contrats/affecter-reservation?dateSignature={{signature}}&dateDebut={{futureStart}}&dateFin={{futureEnd}} | 200, reservationId renseigné |
| A5 | POST /reservations/avec-contrat | 201, contratId renseigné |
| Vérifications | GET /maintenances/{{maintenanceId}}, GET /contrats/{{procheContratId}}, GET /reservations/{{reservationId}} | Relations effectivement persistées, paiement associé |

Le corps JSON de A5 est déjà préparé dans la collection. Les cinq méthodes respectent exactement les signatures de l'énoncé, y compris la casse de ReservationResponseDTO. Les services renvoient uniquement des DTO et les controllers appellent les services.

**À expliquer au prof :** l'association est écrite du côté propriétaire JPA (Reservation.client, Vehicule.equipements, Maintenance.vehicule, Contrat.reservation). La cinquième méthode est transactionnelle : la réservation, le contrat et le paiement sont créés ensemble ; une erreur entraîne un rollback. Lorsque la recherche par nom/dates/description est ambiguë, le service retourne 400 plutôt que d'affecter un élément arbitraire.

## 4. Requêtes Keyword (dossier 03)

| Test | GET (préfixe /api) | Résultat attendu |
|---|---|---|
| K1 | /contrats/par-client?nom={{nom}}&prenom=Mayar | 2 contrats |
| K2 | /reservations/par-client-vehicule?idClient={{clientId}}&idVehicule={{vehiculeId}}&debut={{today}}&fin={{rangeEnd}} | 2 réservations, dateFin décroissante |
| K3 | /agences/contrats-superieurs?montant=600 | Agence Tunis seulement |

Méthodes Spring Data JPA dans IContratRepository, IReservationRepository, IAgenceRepository :

- findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase
- findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc
- findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan

Spring Data génère la requête à partir du nom de la méthode, sans @Query. Les underscores délimitent les chemins d'associations. GreaterThan est strictement supérieur ; Between est inclusif.

## 5. Requêtes JPQL (dossier 04)

| Test | GET (préfixe /api) | Résultat attendu |
|---|---|---|
| J1 | /vehicules/disponibles?ville=Tunis&categorie=CITADINE&debut={{futureStart}}&fin={{searchEnd}} | Le véhicule LIB seulement |
| J2 | /agences/chiffre-affaires | CA agence Tunis = 1300 ; Sousse = 0 |
| J3 | /contrats/echeances?heures=48 | Contrat proche (montant 800) |
| J4 | /clients/top5 | Client principal : 2 réservations ; deuxième : 1 |

**J1 :** NOT EXISTS élimine les réservations qui se chevauchent. Une réservation EN_ATTENTE ou CONFIRMEE bloque ; ANNULEE et TERMINEE ne bloquent pas.
**J2 :** SUM + GROUP BY ; LEFT JOIN et COALESCE pour afficher aussi une agence sans contrat.
**J3 :** filtrage selon la dateFin de la réservation du contrat valide, sur la fenêtre temporelle demandée. Les locations annulées ou terminées ne sont pas des échéances à traiter.
**J4 :** COUNT + GROUP BY + ORDER BY décroissant ; PageRequest.of(0,5) limite les résultats à cinq. Seuls les clients ayant des réservations figurent au classement.

Convention utilisée : dates de location [dateDebut, dateFin[. Le jour dateFin représente le jour du retour à 00h00 (LocalDate, pas d'heure enregistrée dans l'entité). Une location d'un jour a donc une date de fin le lendemain. Deux périodes qui se touchent ne se chevauchent pas. Le service vérifie les dates et convertit les N heures en bornes LocalDate selon cette convention. Les véhicules de statut DISPONIBLE sont recherchés ; les véhicules LOUE et MAINTENANCE sont exclus.

Le calcul du chiffre d'affaires suit exactement l'énoncé : somme des montants de contrats par agence du véhicule, et non somme des paiements, sans filtrer sur la validité.

## 6. Schedulers (dossier 05)

Le projet contient @EnableScheduling dans AutolocApiApplication.

| Service | Cron réel | Rôle |
|---|---|---|
| ContratSchedulerService | 0 0 7 * * * | Tous les jours à 07h00 : recherche des contrats à échéance sous 48 h |
| VehiculeSchedulerService | 0 0 1 * * * | Tous les jours à 01h00 : clôture et libération |

Fuseau horaire Africa/Tunis. La clôture laisse les véhicules en maintenance ou qui ont une autre location confirmée en cours inchangés. Une seconde exécution ne clôture pas une réservation déjà terminée.

### Démonstration immédiate (sans attendre 01h ou 07h)

En profil demo, déclenchement manuel uniquement par défaut, afin de garantir une démonstration reproductible :

1. POST /api/demo/schedulers/contrats : un contrat proche, et le log [Scheduler-Contrat].
2. GET véhicule et réservation avant clôture : LOUE et CONFIRMEE.
3. POST /api/demo/schedulers/vehicules : reservationsCloturees=1, vehiculesLiberes=1.
4. GET réservation après : TERMINEE ; GET véhicule après : DISPONIBLE.
5. Relancer le POST de clôture : les deux compteurs valent 0.

Ces endpoints sont des déclencheurs de démonstration ; ils délèguent aux vraies méthodes @Scheduled. Pour prouver un déclenchement automatique, arrêter le serveur puis compiler et démarrer le JAR avec les arguments de programme ci-dessous (cron accélérés TEMPORAIRES). Dans PowerShell :

```powershell
.\mvnw.cmd clean package
java -jar target/autoloc-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo "--scheduler.contrat.expiration.cron=0/15 * * * * *" "--scheduler.vehicule.cloture.cron=0/15 * * * * *"
```

Alternative IntelliJ : paramètres de programme individuels, entourer la valeur cron de guillemets :
```
--spring.profiles.active=demo --scheduler.contrat.expiration.cron="0/15 * * * * *" --scheduler.vehicule.cloture.cron="0/15 * * * * *"
```
Attendre 15 secondes et vérifier le thread scheduling-1 dans la console. Arrêter ensuite et revenir au démarrage demo normal (les données sont réinitialisées). Ces surcharges temporaires ne modifient pas les cron réels dans application.properties.

## 7. AOP (logs à présenter)

- pom.xml : spring-boot-starter-aop
- config/AopConfig.java : @Configuration et @EnableAspectJAutoProxy
- aspect/ServiceLoggingAspect.java : @Aspect, @Component, @Pointcut sur les méthodes publiques de service.

| Advice | Rôle |
|---|---|
| @Before | Avant l'appel |
| @Around | Appelle proceed() exactement une fois et mesure la durée |
| @AfterReturning | Après retour sans exception |
| @AfterThrowing | En cas d'exception |
| @After | À la sortie, succès ou exception |

Les dernières requêtes du dossier 05 déclenchent 404 et 400 volontairement. Montrer AOP @AfterThrowing ainsi que @Before, @Around, @After et @AfterReturning dans la console IntelliJ. Les logs sont également écrits dans autoloc-api/logs/autoloc.log.

## 8. Captures pour la validation

Dans Postman : ouvrir une requête, cliquer Send, afficher Body > Pretty et le statut HTTP. Capturer avec Win + Shift + S. Garder l'URL, la méthode, le statut et le JSON dans la capture.

- 5 captures A1-A5
- 3 captures Keyword K1-K3
- 4 captures JPQL J1-J4
- Schedulers : avant/après, les deux POST et la console qui montre leurs logs.
- AOP : une capture succès et une capture de l'erreur 404 avec @AfterThrowing.

Le dossier preuves contient les véritables sorties du test Newman (moteur de collection Postman), les logs serveur, neuf captures de véritables réponses Swagger (K1–K3, J1–J4, S1–S2), et deux captures d'extraits du journal. Les captures Swagger ont été prises sur une seconde base demo isolée ; les noms de test générés peuvent donc différer des résultats Newman. Les tests ont été effectués avec H2 en profil demo ; la base MySQL personnelle n'a pas été utilisée.

## 9. Compilation / tests

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

Le test SpringBootTest utilise H2 et vérifie aussi le proxy AOP. Le projet est compilé pour Java 17.

