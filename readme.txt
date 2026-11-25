Istruzioni per creazione database e avvio progetto:

1) creare il database lanciando il comando seguente:
    docker exec -it spring-course-faviana-db-1 psql -U admin -d local_db -c "CREATE DATABASE local_db_ordini;"

2) eseguire il RUN disponibile nel progetto

3) con l'applicazione in running, all'indirizzo "http://localhost:8080/swagger-ui/index.html" è possibile consultare
    la documentazione relativa alle api implementate, trovando per ciascuna di esse:
    - l'endpoint
    - la descrizione di ciò che fa la singola api
    - un esempio di request
    - un esempio di response con esito positivo
    - gli esempi di errori nei quali si può incorrere eseguendo delle chiamate alle api implementate

4) aprire un programma per la consultazione del database (per esempio dbeaver)

5) configurare una nuova connessione al database con i parametri che seguono:
    - Connetti tramite: URL
    - URL: jdbc:postgresql://localhost:5433/local_db_ordini
    - Nome Utente: admin
    - Password: admin

6) una volta stabilita la connessione al database, sotto il path:
    Database
    |__ local_db_ordini
        |__ Schemi
            |__ public
                |__ Tabelle
    dovrebbe essere visibile la tabella "ordini"

7) aprire Bruno e importare la collection "gestione_ordini.zip" disponibile sotto la cartella principale del progetto

8) eseguire le api contenute nella collection