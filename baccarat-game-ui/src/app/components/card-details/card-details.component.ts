import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-card-details',
  templateUrl: './card-details.component.html',
  styleUrls: ['./card-details.component.css']
})
export class CardDetailsComponent implements OnInit {

  @Input() results: any[] = [];
  @Input() gameResult: any;

  ngOnInit(): void {
    // console.log(this.results.length);
  }

  getBankerStyle(result: any) {
    if (result.betOnBanker.breakPoint === true) {
      return 'broke-point';
    }

    return result.betOnBanker.betWon ? 'win' : 'loose';
  }

  getPlayerStyle(result: any) {
    if (result.betOnPlayer.breakPoint === true) {
      return 'broke-point';
    }

    return result.betOnPlayer.betWon ? 'win' : 'loose';
  }

  roundUp(value: number) {
    return Math.round(value);
  }

}
