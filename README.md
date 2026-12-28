# VMproject

Projet Java (Maven) : créer **notre propre langage assembleur** et **notre propre machine virtuelle**, avec une **interface graphique** (JavaFX).

## Le principe

1. L'**assembleur** lit un fichier texte (`.asm`) et le traduit en nombres.
2. La **machine virtuelle (VM)** lit ces nombres et les exécute.

```
programme.asm  -->  [Assembleur]  -->  nombres  -->  [VM]  -->  résultat
```

La VM fonctionne avec une **pile** (comme une pile d'assiettes) : `PUSH 5`, `PUSH 7`, `ADD` donne 12.

## Lancer le projet

**Avec l'interface** (zone de code, boutons Run / Step / Reset, affichage de la pile et de la mémoire) :
```
mvn javafx:run
```

**En ligne de commande :**
```
mvn compile
java -cp target/classes VMproject.Main programs/countdown.asm
```

Pour voir la pile à chaque instruction, ajouter `--debug` :
```
java -cp target/classes VMproject.Main --debug programs/countdown.asm
```

**Lancer les tests :**
```
mvn test
```

## Exemple de programme

```
    PUSH 3
    STORE 0        ; mémoire[0] = 3
loop:
    LOAD 0
    PRINT          ; affiche 3, 2, 1
    LOAD 0
    PUSH 1
    SUB
    DUP
    STORE 0
    JNZ loop       ; recommence tant que ce n'est pas 0
    HALT
```

Les instructions, les règles du langage et les erreurs sont décrites dans `SPEC.md`.

## Les fichiers

| Fichier | Rôle |
|---|---|
| `Opcode.java` | La liste des instructions et leurs numéros. |
| `Stack.java` | La pile (`push`, `pop`, `peek`) avec les erreurs si elle est pleine ou vide. |
| `VM.java` | La machine virtuelle : exécute le programme (`run()`) ou une instruction à la fois (`step()`). |
| `LabelScanner.java` | Assembleur, partie 1 : enlève les commentaires et les lignes vides, trouve la position de chaque label. |
| `Assembler.java` | Assembleur, partie 2 : transforme chaque ligne en nombres, avec des messages d'erreur clairs. |
| `Main.java` | Lit un fichier `.asm`, l'assemble et lance la VM (option `--debug`). |
| `Debugger.java` | Mode débogage : affiche la pile à chaque étape. |
| `BinaryFile.java` | Sauvegarde et chargement du bytecode dans un fichier. |
| `ui/App.java` | L'interface graphique JavaFX. |
| `programs/` | Programmes d'exemple (`.asm`) et leur résultat attendu (`.expected`). |
| `src/test/` | Les tests automatiques. |

## Installer le projet sur son PC

1. Installer **JDK 17 ou plus**, **Maven** et **Git**.
2. Ouvrir un terminal et taper :
   ```
   git clone https://github.com/imranebiar-jpg/VMproject.git
   cd VMproject
   mvn test
   ```
3. Si **BUILD SUCCESS** s'affiche, c'est bon. Ouvrir le dossier `VMproject` dans VS Code.

JavaFX n'est pas à installer : Maven le télécharge tout seul la première fois.

## Travailler en équipe

Personne ne travaille directement sur `main`. On utilise **une branche** par tâche.

1. Se mettre à jour et créer sa branche :
   ```
   git checkout main
   git pull
   git checkout -b nom-de-ma-branche
   ```
2. Travailler, puis vérifier : `mvn test`.
3. Enregistrer et envoyer :
   ```
   git add .
   git commit -m "ce que j'ai fait"
   git push -u origin nom-de-ma-branche
   ```
4. Sur GitHub, ouvrir une **pull request**.
5. Un autre membre de l'équipe (pas l'auteur du code) vérifie, puis fait le **merge**.

## Règles de l'équipe

1. `git pull` sur `main` avant de créer sa branche.
2. Modifier **uniquement ses propres fichiers**. Les changements dans `VM.java` et `Main.java` sont relus par leurs responsables.
3. `mvn test` doit réussir avant de pousser.
4. Une pull request doit être relue par quelqu'un d'autre avant le merge.
5. Ne jamais changer un numéro d'instruction ou une signature sans prévenir toute l'équipe : on modifie d'abord `SPEC.md`.
6. Bloqué depuis plus de 30 minutes ? Demander de l'aide.