# Manual (scripted) test cases

Start with no `users.json` (delete the data folder, see README) unless a step says otherwise.
"Expected" is what you should see.

| # | Steps | Expected |
|---|---|---|
| M1 | Start the app. | The login screen opens. There is no default account. |
| M2 | Sign Up with an empty field. | Red message "Please fill in all fields." |
| M3 | Sign Up with two different passwords. | "Passwords do not match." |
| M4 | Sign Up as `ab` (too short), then as `a b c`, then password `abc`. | Each is refused with a clear message. |
| M5 | Sign Up as `Alice` / `secret`. Then Sign Up as `alice` again. | First: "Account created!". Second: "Username already exists." |
| M6 | Log In as `alice` with a wrong password, then as `nobody`. | Both show "Invalid username or password." (same text). |
| M7 | Log In as `ALICE` / `secret`. | The deck list opens; the title shows `alice`. |
| M8 | Create deck: leave the name empty, press Create. | Red message "Please enter a deck name." Window stays open. |
| M9 | Create deck `Java` with a description. Create `Java` again. | First works. Second: "A deck with this name already exists." |
| M10 | Type 101 characters in the description. | Typing stops at 100 characters. |
| M11 | Press the pencil on `Java`, change name and description, Save. | The row shows the new text and keeps its place and colour. |
| M12 | Rename a deck to the name of another deck. | "A deck with this name already exists."; nothing changes. |
| M13 | Press **Add** on a deck. Leave the answer empty and press Add. | Red message "The answer cannot be empty." |
| M14 | Add three cards (A, B, C). | Green "Card added" note each time; the fields clear; the deck row says "3 cards". |
| M15 | Open the deck (click "3 cards"). Select a question. | Its answer shows on the right. Double-click a question: Edit dialog opens. |
| M16 | Edit a card, clear the question, Save. | "The question cannot be empty."; the card is unchanged. |
| M17 | Edit a card and Save. | The list shows the new text. |
| M18 | Delete a card (Edit dialog, Delete card, OK). | After the confirmation the card is gone; Cancel keeps it. |
| M19 | Study a deck: Show Answer, rate **Easy** on every card. | Progress goes "1 of 3", "2 of 3", "3 of 3", then "Deck finished! You studied 3 cards." |
| M20 | Study: rate the first card **Medium**. | It comes back after all the other cards. |
| M21 | Study with 4 cards: rate the first **Hard**. | It comes back after one other card. |
| M22 | Study with 2 cards: rate the first **Hard**. | The other card comes next (never the same card twice in a row). |
| M23 | During study, Edit the current card and Delete it. | The next card shows; it never appears again; the counter has no impossible value. |
| M24 | Delete the last card during study, press **Study again**. | No crash; it says "You studied 0 cards." |
| M25 | Type part of a deck name in the search box. | Only matching decks are listed; clearing the box shows all. |
| M26 | Delete a deck (X, OK). | The deck disappears. Cancel keeps it. |
| M27 | Press **Log out**, then log in as a second user `bob`. | Bob sees no decks. Alice's decks are not shown. |
| M28 | Close the app and start it again. Log in as `alice`. | Alice's decks and cards are all still there. |
| M29 | Close the app. Open `users.json` and damage it (delete the first `{`). Start the app. | An error names the file and says nothing was changed. The app does not start. The file is not overwritten. Fix the file and everything works again. |
| M30 | Open `users.json`. | Passwords are not visible, only `passwordHash` values. |
