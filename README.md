# Étude de cas : Performance des API hôtel

Une même application expose les réservations en REST, SOAP, GraphQL et gRPC sur une base H2 partagée. Le script mesure les opérations CRUD pour plusieurs tailles de données et produit un CSV.

## Exécution

```powershell
mvn -B test
mvn spring-boot:run
```

REST et GraphQL sont disponibles sur le port 8090, SOAP sur `/ws` et gRPC sur 9090. Le WSDL est disponible sur `/ws/hotel.wsdl`.

Dans un second terminal

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe benchmark.py --iterations 3 --workers 1
```

Les tailles par défaut sont 1, 10 et 100 Kio. Les moyennes et percentiles sont écrits dans `benchmark-results.csv`. Augmenter progressivement `--workers` pour étudier la concurrence. Le débit affiché inclut les quatre opérations et les temps de transport. Les mesures dépendent de la machine et de l’échauffement de la JVM.

## Captures des commandes

### 01 maven tests

![Sortie de commande locale](screenshots/01-maven-tests.png)

### 02 health

![Sortie de commande locale](screenshots/02-health.png)

### 03 graphql reservations

![Sortie de commande locale](screenshots/03-graphql-reservations.png)

Les images sont des rendus de sorties de commandes exécutées sur cette machine. Les commandes Docker et Kubernetes nécessitent leurs moteurs respectifs.

### Mesure des quatre protocoles

![Résultat du benchmark local](screenshots/04-benchmark.png)

Les mesures obtenues sont dans `mesures-locales.csv`. La session locale utilise trois répétitions par taille et un seul worker.

Les captures des API utilisent des ports locaux alternatifs pour éviter les collisions avec les services déjà lancés. Les commandes de démarrage ci-dessus utilisent les ports par défaut.
