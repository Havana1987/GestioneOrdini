Istruzioni per creazione database e avvio progetto:

1) creare il database lanciando il comando seguente:
    docker exec -it spring-course-faviana-db-1 psql -U admin -d local_db -c "CREATE DATABASE local_db_ordini;"

2) eseguire il RUN disponibile nel progetto
3) aprire Bruno
4) importare la collection "gestione_ordini.zip" disponibile sotto la cartella principale del progetto
5) eseguire le api contenute nella collection