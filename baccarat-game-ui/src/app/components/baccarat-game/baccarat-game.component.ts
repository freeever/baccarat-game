import { Component } from '@angular/core';
import { BaccaratService } from '../../services/baccarat.service';

@Component({
  selector: 'app-baccarat-game',
  templateUrl: './baccarat-game.component.html',
  styleUrls: ['./baccarat-game.component.css']
})
export class BaccaratGameComponent {
  results: any[] = [];

  constructor(private baccaratService: BaccaratService) { }

  play(): void {
    this.baccaratService.play().subscribe(data => {
      this.results = data;
    });
  }
}
