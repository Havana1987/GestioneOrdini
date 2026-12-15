# GESTIONE ORDINI - progetto di esercitazione del percorso "Java e Spring Boot"

**GestioneOrdini** è un'applicazione che consente di gestire gli ordini effettuati dai clienti
relativamente ad alcuni prodotti disponibili per l'acquisto.

Il flusso degli eventi prevede la creazione di un utente, il settaggio del suo profilo ad "ADMIN"
così da far avere a quell'utente i privilegi da amministratore, quindi la creazione da parte
dello stesso utente di alcuni prodotti disponibili o meno per la vendita e la registrazione
dei clienti.
Per ultima avverrà la richiesta degli ordini da parte dei clienti e la contestuale tracciatura degli
stessi in un apposito database per lo storico.

## Istruzioni per creazione database e avvio progetto:
```bash
1) creare il database lanciando il comando seguente:
    docker exec -it spring-course-faviana-db-1 psql -U admin -d local_db -c "CREATE DATABASE local_db_ordini_flyway;"
2) eseguire la configurazione "DEV" disponibile nel progetto
3) con l'applicazione in running, all'indirizzo "http://localhost:8080/swagger-ui/index.html" è possibile consultare
    la documentazione relativa alle api implementate, trovando per ciascuna di esse:
    - l'endpoint
    - la descrizione di ciò che fa la singola api
    - un esempio di request
    - un esempio di response con esito positivo
    - gli esempi di errori nei quali si può incorrere eseguendo delle chiamate alle api implementate
4) aprire un programma per la consultazione del database (per esempio dbeaver) e
   configurare una nuova connessione al database con i parametri che seguono:
    - Connetti tramite i seguenti parametri:
    - URL: jdbc:postgresql://localhost:5433/local_db_ordini_flyway
    - Nome Utente: admin
    - Password: admin
5) verificare che le migrazioni FlyWay abbiano funzionato creando le nuove tabelle con la seguente alberatura:
	
    Database
    |__ local_db_ordini
        |__ Schemi
            |__ public
                |__ Tabelle
		    |--> app_users
		    |--> clienti
		    |--> flyway_schema_history
		    |--> ordini
		    |--> prodotti
		    |--> righe_ordine
```

## Sequenza delle api da eseguire per verificare il funzionamento

passo preliminare una volta aperto Bruno: creazione di un ambiente con le variabili
contenenti la username e la password dei tre utenti che andrò a creare tra poco:

| Name | Value | Description |
|---|---|---|
| `usernameUser1` | `stefano.rossi@abc.com` | username del cliente profilato come user 1 |
| `passwordUser1` | `password456` | pw del cliente profilato come user 1 |
| `usernameAdmin` | `stefano.bianchi@abc.com` | username del cliente profilato come admin |
| `passwordAdmin` | `password123` | pw del cliente profilato come admin |
| `usernameUser2` | `stefano.verdi@abc.com` | username del cliente profilato come user 2 |
| `passwordUser2` | `password789` | pw del cliente profilato come user 2 |


```bash
1) importare la collection presente nel progetto sotto .bruno/gestione_ordini_es_2   
2) eseguire come prima api della collection "Aggiungi utente 1", disponibile sotto il path "REGISTER"
3) modificare i privilegi di utente "stefano.bianchi@abc.com" da USER a ADMIN con la seguente query a db:
   update app_users set "role" = 'ADMIN' where username = 'stefano.bianchi@abc.com'
4) eseguire anche le api "Aggiungi utente 2" e "Aggiungi utente 3"
5) registrazione dei prodotti; sotto la cartella "PRODOTTI", eseguire le api "Crea prodotto 1", "Crea prodotto 2"
   e "Crea prodotto 3"
6) registrazione dei clienti - operazioni preliminari
   sotto il path "MOCKSERVER_EXPECTATIONS" sono presenti quattro api di tipo PUT che creano le expectations per il
   servizio HTTP esterno di verifica del CAP cliente: eseguirle tutte e quattro e testare il loro funzionamento
   con le rispettive quattro api GET presenti nello stesso percorso.
7) registrazione effettiva dei clienti; sotto il path "CLIENTI" eseguire le api "Crea cliente 1", "Crea cliente 2"
   e "Crea cliente 3"
8) creazione degli ordini; sotto il path "ORDINI", eseguire "Crea ordine 1", "Crea ordine 2" e "Crea ordine 3";
   se si desidera, si può anche eseguire "Aggiorna Stato Ordine", che modificherà lo stato dell'ordine 1 da
   RICEVUTO ad ANNULLATO.
```

## Verifica della creazione dello storico ordini
```bash
Lo storico ordini viene archiviato in un database non relazionale MongoDB, la cui connessione è la seguente:
mongodb://root:root@localhost:27017/spring_course_faviana_ordini?authSource=admin
Per consultare lo storico: 
1) aprire un programma per la consultazione del database MongoDB (es. MongoDB Compass)
2) creare una nuova connessione impostando quella indicata poco sopra e aprire la connessione, quindi aprire
   il database "spring_course_faviana_ordini"; lì sarà disponibile la tabella ordine_history con al suo interno
   i "Documents" relativi allo storico di ogni ordine (ogni Document è collegato al relativo ordine con il dato
   "ordineId".
Si può consultare lo storico degli ordini anche tramite api, disponibili nella collection sotto il path "STORICO"
```