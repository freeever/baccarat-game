import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-bet-summary',
  templateUrl: './bet-summary.component.html',
  styleUrls: ['./bet-summary.component.css']
})
export class BetSummaryComponent {

  @Input() results: any[] = [];
  @Input() gameResult: any;

  get playerBalance() {
    return this.results?.reduce((amt: number, result: any) => result.betOnPlayer.isWon ?
      amt + result.betOnPlayer.amount : amt - result.betOnPlayer.amount, 0);
  }

  get bankerBalance() {
    return this.results?.reduce((amt: number, result: any) => result.betOnBanker.isWon ?
      amt + Math.round((result.betOnBanker.amount * 95) / 100) : amt - result.betOnBanker.amount, 0);
  }


}
