import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { tap } from 'rxjs';
import { BaccaratService } from '../../services/baccarat.service';

@Component({
  selector: 'app-baccarat-game',
  templateUrl: './baccarat-game.component.html',
  styleUrls: ['./baccarat-game.component.css']
})
export class BaccaratGameComponent {

  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  gameResult: any;

  constructor(private baccaratService: BaccaratService) { }

  ngOnInit() {
    this.play();
  }

  play(): void {
    const data = {
      numberOfShoes: 10,
      winsToIncrease: 1,
      lostsToStopIncrease: 1,
      winLostPairsTOBreak: 15,
      winBalanceToBreak: 5000000000,
      looseBalanceToBreak: -10000000000
    };

    this.baccaratService.play(data).pipe(
      takeUntilDestroyed(this.destroyRef),
      tap(data => {
        this.gameResult = data;
      })
    )
    .subscribe();
  }

  get playerBalance() {
    return this.results?.reduce((amt: number, result: any) => result.betOnPlayer.betWon ?
      amt + result.betOnPlayer.amount : amt - result.betOnPlayer.amount, 0);
  }

  get bankerBalance() {
    return this.results?.reduce((amt: number, result: any) => result.betOnBanker.betWon ?
      amt + Math.round(result.betOnBanker.amount * 0.95) : amt - result.betOnBanker.amount, 0);
  }

  get results() {
    return this.gameResult ? this.gameResult.betResults : [];
  }
}
