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

  results: any[] = [];

  constructor(private baccaratService: BaccaratService) { }

  ngOnInit() {
    this.play();
  }

  play(): void {
    this.baccaratService.play().pipe(
      takeUntilDestroyed(this.destroyRef),
      tap(data => {
      this.results = data;
      })
    )
    .subscribe();
  }

  getBankerStyle(result: string) {
    switch(result) {
      case 'BANKER_WIN':
        return 'win';
      case 'PLAYER_WIN':
        return 'loose';
      case 'TIE':
        return 'tie';
      default:
        return '';
    }
  }

  getPlayerStyle(result: string) {
    switch(result) {
      case 'PLAYER_WIN':
        return 'win';
      case 'BANKER_WIN':
        return 'loose';
      case 'TIE':
        return 'tie';
      default:
        return '';
    }
  }
}
