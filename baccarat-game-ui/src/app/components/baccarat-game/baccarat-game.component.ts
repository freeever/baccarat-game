import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { BaccaratService } from '../../services/baccarat.service';
import { tap } from 'rxjs';
import { FormControl, FormGroup, UntypedFormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-baccarat-game',
  templateUrl: './baccarat-game.component.html',
  styleUrls: ['./baccarat-game.component.css']
})
export class BaccaratGameComponent implements OnInit {

  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  baccaratForm!: FormGroup;
  results: any[] = [];

  constructor(private baccaratService: BaccaratService) { }

  ngOnInit() {
    this.baccaratForm = new FormGroup({
      betType: new FormControl('BANKER_WIN', Validators.required)
    });

    this.play();
  }

  betTypeFn(event: any) {
    this.results = [];
  }

  play(): void {
    this.baccaratService.play(this.betType).pipe(
      takeUntilDestroyed(this.destroyRef),
      tap(data => {
        this.results = data;
      })
    )
    .subscribe();
  }

  get f(): UntypedFormGroup {
    return this.baccaratForm as UntypedFormGroup;
  }

  get betType(): string {
    return this.f?.get('betType')?.value;
  }
}
