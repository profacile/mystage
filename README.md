# StageFacile

StageFacile est une application de mise en relation entre entreprises et etudiants en recherche de stage academique.

## Demarrage local

Depuis la racine du monorepo:

```powershell
cd C:\Users\SHH8701\opt\personnal\PROFACILE_SRL\projets\stagefacile
```

Creer un fichier `.env` depuis `.env.example`, puis renseigner les valeurs locales.
Le fichier peut etre place a la racine du monorepo. Les scripts acceptent aussi `mystage-backend\.env` pour garder la compatibilite avec l'ancien lancement separe.

### 1. Demarrer PostgreSQL

```powershell
.\scripts\start-db.ps1
```

La base locale est exposee sur:

```text
localhost:5433
database: mystage
username: mystage
password: mystage
```

### 2. Demarrer le backend

Dans un deuxieme terminal:

```powershell
.\scripts\start-backend.ps1
```

Backend:

```text
http://localhost:8080
http://localhost:8080/swagger-ui.html
```

### 3. Demarrer le frontend

Dans un troisieme terminal:

```powershell
.\scripts\start-frontend.ps1
```

Frontend:

```text
http://localhost:4200
```

## Commandes utiles

Backend:

```powershell
cd mystage-backend
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package
```

Frontend:

```powershell
cd mystage-frontend
npm test -- --watch=false
npm run build
```

## Identité du produit

MyStage devient StageFacile. Le dossier racine est désormais projets/stagefacile. Les noms techniques mystage-backend, mystage-frontend, les bases, les API, les liens et les adresses électroniques existants sont conservés. Aucun nouveau domaine ni adresse électronique ne sont supposés disponibles. Le projet Compose reste nommé mystage pour conserver ses volumes.
