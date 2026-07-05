MangaSearch — Backend

Backend REST API per la ricerca e scoperta di manga completati 
con traduzione inglese disponibile, sviluppato come progetto portfolio.

Tecnologie utilizzate 
 Java 21 + Spring Boot 3.5 : Framework backend 
 Spring Data JPA + Hibernate : Persistenza dati 
 QueryDSL : Ricerche avanzate con filtri dinamici 
 MapStruct : Mapping DTO/Entity 
 MySQL (Aiven Cloud) : Database in cloud 
 Spring Security : Autenticazione HTTP Basic 
 SLF4J + Logback : Logging con profili dev/prod 

Funzionalità principali

- Sync automatico da MangaDex Public API — importazione e aggiornamento 
  di 40.000+ manga con sync incrementale giornaliero
- Ricerca avanzata con filtri combinabili: generi inclusi/esclusi, 
  rating bayesiano, anno di pubblicazione, lingua originale
- Paginazione e ordinamento dinamico (anno, rating, follower, 
  data ultimo capitolo)
- Gestione cover e statistiche tramite endpoint dedicati MangaDex
- Scheduled sync giornaliero tramite cron-job esterno
- Batch import ottimizzato con flush/clear Hibernate ogni 100 record
  per gestione efficiente della memoria su import massivi

Architettura
 MangaDex API → Sync Service → MySQL (Aiven)
 Angular Frontend ← REST API ← Spring Boot

Endpoint principali

 GET  /mangasearch/manga/latest : Ultimi manga aggiornati 
 POST /mangasearch/search : Ricerca avanzata con filtri 
 POST /mangasearch/sync : Trigger sync manuale (autenticato) 
 GET  /mangasearch/generi : Lista generi per frontend
 
Deployment

 Backend: Google Cloud Run (serverless, free tier)
 Database: Aiven MySQL (free tier)

 Cold start: essendo deployato su Cloud Run free tier con 
 `min-instances=0`, la prima richiesta dopo un periodo di inattività 
 può richiedere 10-20 secondi.

Struttura del progetto

src/main/java/mangadex/
├── controller/      REST Controllers
├── service/         Business logic + sync MangaDex
├── entity/          JPA Entities (Manga, Genere, SyncStatus)
├── repository/      Spring Data JPA + QueryDSL
├── mapper/          MapStruct mappers
├── DTO/
│   ├── request/     DTO in ingresso (ReportRequest, ecc.)
│   ├── response/    DTO in uscita (MangadexDTO, ecc.)
│   └── mangadex/    DTO per MangaDex API
└── config/          Security, CORS, QueryDSL config
