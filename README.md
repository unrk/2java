# iStore - Système de Gestion d'Inventaire

**Projet Java 2ème année - SUPINFO Paris**

---

## C'est quoi ce projet ?

Salut ! Alors voilà, c'est notre projet de Java pour le cours de 2ème année. On a bossé à deux dessus et l'idée c'était de créer une appli de gestion d'inventaire pour une chaîne de magasins fictive appelée "iStore ltd".

En gros, ça permet de :
- Gérer plusieurs magasins avec leur stock
- Avoir des comptes utilisateurs (admins et employés)
- Suivre les entrées/sorties de produits
- Tout ça avec une interface graphique en Swing (oui je sais, c'est pas le plus moderne mais c'est ce qu'on a appris en cours)

---

## Comment ça marche ?

### Ce qu'il te faut
- Java JDK 17 minimum
- Le driver SQLite (déjà inclus dans le dossier `lib/`)

### Structure du projet
```
2java/
├── src/                          # Le code source
│   └── com/istore/
│       ├── App.java             # Point d'entrée
│       ├── model/               # Les classes métier
│       ├── dao/                 # Accès base de données
│       ├── service/             # Logique métier
│       ├── gui/                 # L'interface graphique
│       ├── util/                # Utilitaires (hash, validation...)
│       └── database/            # Gestion SQLite
├── lib/                          # Les librairies externes
│   └── sqlite-jdbc-3.42.0.0.jar
├── bin/                          # Les .class compilés
└── README.md                     # Ce fichier !
```

---

## Lancer l'application

### En ligne de commande

**Compiler :**
```bash
# Sur Windows
javac -d bin -cp "lib/*" src/com/istore/model/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/util/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/database/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/dao/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/service/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/gui/*.java
javac -d bin -cp "lib/*;bin" src/com/istore/App.java
```

**Lancer :**
```bash
# Windows
java -cp "bin;lib/*" com.istore.App

# Mac/Linux
java -cp "bin:lib/*" com.istore.App
```

### Avec un IDE
Ouvre le projet dans VS Code, IntelliJ ou Eclipse, ajoute le JAR SQLite au classpath et lance `com.istore.App`.

---

## Premier lancement

Au premier démarrage, l'appli crée automatiquement un compte admin :
- **Email :** admin@istore.com
- **Mot de passe :** admin123

⚠️ Pense à changer ce mot de passe direct après !

---

## Les fonctionnalités

### Authentification
- Connexion par email/mot de passe
- Inscription (mais faut que ton email soit dans la whitelist d'abord)
- Mots de passe hashés en SHA-256 avec un sel aléatoire (on fait pas n'importe quoi niveau sécu)

### Gestion des utilisateurs
- Voir la liste des utilisateurs
- Modifier son profil (email, pseudo)
- Changer son mot de passe
- Supprimer son compte
- Les admins peuvent tout faire sur tout le monde

### Gestion des magasins
- Créer/supprimer des magasins (admin only)
- Assigner des employés aux magasins
- Un employé ne voit que les magasins où il est assigné

### Gestion de l'inventaire
- Parcourir les articles par magasin
- Rechercher des articles
- Ajouter/modifier/supprimer des articles (admin only)
- Entrée de stock (réception marchandise) - tout le monde peut
- Sortie de stock (vente) - tout le monde peut

### Whitelist
Les admins gèrent une liste d'emails autorisés à s'inscrire. Si ton email n'est pas dedans, tu peux pas créer de compte. C'est une mesure de sécurité pour contrôler qui accède à l'appli.

---

## Qui peut faire quoi ?

| Fonctionnalité | Employé | Admin |
|----------------|---------|-------|
| Voir les utilisateurs | ✓ | ✓ |
| Modifier son profil | ✓ | ✓ |
| Modifier les autres | ✗ | ✓ |
| Créer/supprimer magasins | ✗ | ✓ |
| Gérer les employés d'un magasin | ✗ | ✓ |
| Voir l'inventaire | ✓ (ses magasins) | ✓ (tous) |
| Ajouter/modifier/supprimer articles | ✗ | ✓ |
| Entrée/sortie de stock | ✓ | ✓ |
| Gérer la whitelist | ✗ | ✓ |

---

## Architecture technique

On a essayé de faire un truc propre avec une séparation en couches :

1. **Model** - Les classes de données (User, Store, Item, etc.)
2. **DAO** - L'accès à la base de données (les requêtes SQL)
3. **Service** - La logique métier et les vérifications
4. **GUI** - L'interface Swing
5. **Util** - Les utilitaires (hash de mot de passe, validation...)

### Base de données

SQLite avec 5 tables :
- `users` - Les utilisateurs
- `whitelist` - Les emails autorisés
- `stores` - Les magasins
- `items` - Les articles (inventaire)
- `store_employees` - Relation magasin/employé

---

## Sécurité

On a fait gaffe à quelques trucs niveau sécu :
- Les mots de passe sont hashés (SHA-256) avec un sel unique par utilisateur
- On stocke jamais le mot de passe en clair
- Système de whitelist pour contrôler les inscriptions
- Vérification des droits avant chaque action
- Validation des entrées utilisateur

---

## En cas de problème

**L'appli démarre pas ?**
- Vérifie que le JAR SQLite est bien dans `lib/`
- Vérifie que t'as Java 17+

**Tu peux plus te connecter ?**
- Supprime le fichier `istore.db` et relance l'appli, ça recrée tout avec l'admin par défaut

**Bug bizarre ?**
- Regarde la console, les erreurs sont affichées là

---

## Auteurs

Projet réalisé en binôme dans le cadre du cours de Java 2ème année à **SUPINFO Paris**.

---

*Janvier 2026*
