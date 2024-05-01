import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-bet-result',
  templateUrl: './bet-result.component.html',
  styleUrls: ['./bet-result.component.css']
})
export class BetResultComponent implements OnChanges {

  @Input() betOn!: string;
  @Input() results: any[] = [];

  public rows: any[][] = [];

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['results'] && changes['results'].currentValue) {
      this.processData();
    }
  }

  processData(): void {

    let currentResult = '';
    let currentColumn: any = null;
    let currentRow: any[] = [];
    this.rows = []; // Reset rows for new data

    for (const bet of this.results) {

      if (bet.result === 'TIE') {
        continue;
      }

      let amount = this.betOn == 'PLAYER' ? [bet.betOnPlayer.amount] : [bet.betOnBanker.amount];
      let isWon = this.betOn == 'PLAYER' ? [bet.betOnPlayer.betWon] : [bet.betOnBanker.betWon];
      if (bet.result !== currentResult) {

        if (currentRow.length >= 30) {
          this.rows.push(currentRow);
          currentRow = [];
        }

        currentResult = bet.result;
        currentColumn = {
          isWon: isWon,
          amounts: amount
        };
        currentRow.push(currentColumn);
      } else {
        currentColumn.amounts.push(amount);
      }

    }

    if (currentRow.length > 0) {
      this.rows.push(currentRow);
    }
  }
}
