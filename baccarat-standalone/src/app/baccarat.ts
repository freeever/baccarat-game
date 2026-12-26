export const SHOE_COUNTS = [1, 2, 3, 4, 5, 10, 15, 20, 25, 30, 35, 40, 50, 60, 70, 80, 90, 100];
export const DEFAULT_SHOE_COUNT = 1;

const SUITS = ['♥', '♦', '♣', '♠'] as const;
const RANKS = ['A', '2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K'] as const;
const DECKS_PER_SHOE = 8;
const CUT_THRESHOLD = 12;

export type Side = 'Player' | 'Banker';
export type Winner = Side | 'Tie';
export type Card = {
  rank: (typeof RANKS)[number];
  suit: (typeof SUITS)[number];
  value: number;
};

export type Round = {
  id: number;
  shoe: number;
  index: number;
  player: Card[];
  banker: Card[];
  playerScore: number;
  bankerScore: number;
  winner: Winner;
};

type ResultColumn = { winner: Side; roundIds: number[] };

export const RESULT_COLUMNS_PER_ROW = 30;

export function groupResultRows(rounds: readonly Round[]): ResultColumn[][] {
  const rows: ResultColumn[][] = [];
  let row: ResultColumn[] = [];
  let column: ResultColumn | undefined;

  for (const round of rounds) {
    if (round.winner === 'Tie') continue;

    if (column?.winner !== round.winner) {
      if (row.length === RESULT_COLUMNS_PER_ROW) {
        rows.push(row);
        row = [];
      }
      column = { winner: round.winner, roundIds: [] };
      row.push(column);
    }
    column.roundIds.push(round.id);
  }

  if (row.length) rows.push(row);
  return rows;
}

const DECK = SUITS.flatMap(suit =>
  RANKS.map((rank, index): Card => ({ rank, suit, value: index < 9 ? index + 1 : 0 })),
);

function shuffledShoe(random: () => number): Card[] {
  const cards = Array.from({ length: DECKS_PER_SHOE }, () => DECK).flat();
  for (let index = cards.length - 1; index > 0; index--) {
    const swap = Math.floor(random() * (index + 1));
    [cards[index], cards[swap]] = [cards[swap], cards[index]];
  }
  return cards;
}

function score(hand: Card[]): number {
  return hand.reduce((total, card) => total + card.value, 0) % 10;
}

export function bankerDraws(bankerScore: number, thirdCard?: Card): boolean {
  if (!thirdCard) return bankerScore <= 5;
  const value = thirdCard.value;
  return bankerScore <= 2
    || (bankerScore === 3 && value !== 8)
    || (bankerScore === 4 && value >= 2 && value <= 7)
    || (bankerScore === 5 && value >= 4 && value <= 7)
    || (bankerScore === 6 && (value === 6 || value === 7));
}

export function settle(winner: Winner, side: Side, cents: number): number {
  if (winner === 'Tie') return 0;
  if (winner !== side) return -cents;
  // Round the 95% payout to the nearest cent, rounding half cents up.
  return side === 'Banker' ? cents - Math.floor((cents + 9) / 20) : cents;
}

export function dealShoes(count: number, random = Math.random): Round[] {
  const rounds: Round[] = [];

  for (let shoe = 1; shoe <= count; shoe++) {
    const cards = shuffledShoe(random);
    let next = cards[0].value || 10;
    let index = 0;

    while (cards.length - next >= CUT_THRESHOLD) {
      const player = [cards[next], cards[next + 2]];
      const banker = [cards[next + 1], cards[next + 3]];
      next += 4;

      let playerScore = score(player);
      let bankerScore = score(banker);
      if (playerScore < 8 && bankerScore < 8) {
        const thirdCard = playerScore <= 5 ? cards[next++] : undefined;
        if (thirdCard) {
          player.push(thirdCard);
          playerScore = score(player);
        }
        if (bankerDraws(bankerScore, thirdCard)) {
          banker.push(cards[next++]);
          bankerScore = score(banker);
        }
      }

      rounds.push({
        id: rounds.length + 1,
        shoe,
        index: ++index,
        player,
        banker,
        playerScore,
        bankerScore,
        winner: playerScore === bankerScore ? 'Tie' : playerScore > bankerScore ? 'Player' : 'Banker',
      });
    }
  }

  return rounds;
}
