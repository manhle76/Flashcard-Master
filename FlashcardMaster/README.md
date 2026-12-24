# Flashcard App

A JavaFX flashcard program. Sign up and log in, then create decks, add/edit/delete
cards, and study a deck with Easy / Medium / Hard ratings. Every user makes their own
decks/cards.

## Requirements

**JDK 17 or newer** and Maven. (JavaFX 21 does not run on older Java.)

## Build, run, test

Open a terminal in the folder that contains `pom.xml`:

```
mvn clean javafx:run     # start the app
mvn test                 # run the automated tests
```

You can also run `flashcard.App` from an IDE.

## First start

There is no default account. Click **Sign Up**, create an account (username 3-20
characters, password at least 4 characters), then log in.

## Where is my data saved?

The app uses the first place that works:

1. a folder that already contains a `users.json` (so your data is never "lost");
2. otherwise `.flashcard-app` in your home folder (for example `C:\Users\you\.flashcard-app`);
3. otherwise a `data` folder in the folder where the program was started.

Inside that folder:

* `users.json` - the accounts (only a salted password hash is saved, never the password);
* `decks/user-<name>.json` - the decks of each user.

If one of these files is damaged, the app shows the file name and does **not** overwrite it.

## Folders

```
flashcard/src/main/java/flashcard/model        domain classes and rules (no JavaFX)
flashcard/src/main/java/flashcard/persistence  saving and loading (JSON files)
flashcard/src/main/java/flashcard/controller   one controller per screen
flashcard/src/main/java/flashcard/view         reusable JavaFX pieces
flashcard/src/main/java/flashcard              App (wiring) and FxNavigator (opens windows)
flashcard/src/main/resources/view              FXML screens
flashcard/src/main/resources/css/style.css     the one stylesheet
flashcard/tests/MANUAL_TESTS.md                scripted manual tests
flashcard/tests/AUTOMATED_TESTS.txt            automated tests (JUnit 5)
```

## Credits

Started as a CS 151 team project at San José State University by Van Le, Tony Ho
and HaiLong Nguyen. This repository is where development continues.
