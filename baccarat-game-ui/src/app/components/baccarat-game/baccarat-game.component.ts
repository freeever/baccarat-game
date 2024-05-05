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
    // this.play();
  }

  handleGameResult(result: any) {
    this.gameResult = result;
  }

  get results() {
    return this.gameResult ? this.gameResult.betResults : [];
  }
}
