# Baccarat Table

A browser-only baccarat simulator built with Angular 22 and Bootstrap 5. The app loads saved amount mappings from browser local storage first. When there are no saved mappings, it loads `src/assets/data/bet-mapping.json`. Mapping amounts in the JSON file are in cents.

## Run locally

Use a Node.js version supported by Angular 22, such as Node.js 24.15+ from the 24.x release line.

```sh
npm ci
npm start
```

Open [http://localhost:4200](http://localhost:4200). Run `npm run build` to create the production files in `dist/baccarat-standalone/browser`.

## Table behavior

- **Deal Card** replaces the current table with the selected number of independently shuffled eight-deck shoes. Hand numbering starts at 1 for each shoe.
- **Card table** lists all dealt hands on one page.
- **Show Cards** toggles the Player Hand, Banker Hand, and Winner columns while keeping the Amount column available.
- **Player Results** and **Banker Results** stack consecutive outcomes in columns of wins (`1`) or losses (`0`) and start a new row after 30 columns. Ties are skipped, and a dash indicates a hand without a selected amount.
- Select an amount on a hand to include it in the net result. Player wins pay 100%, Banker wins pay 95% rounded to the nearest cent, ties pay zero, and losses subtract the full wager. Changing the selected side recalculates existing wagers.
- Switching or editing a mapping keeps existing wagers. You can change or clear a wager on its row.
- **Reset** returns to one shoe, the Player side, and the Standard mapping. It clears the deal and wagers and keeps saved mappings.
