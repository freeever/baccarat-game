import { Component, DestroyRef, ElementRef, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormGroup } from '@angular/forms';
import { tap } from 'rxjs';
import { BaccaratForm } from 'src/app/model/baccarat-form.model';
import { BaccaratService } from 'src/app/services/baccarat.service';
import { FormService } from 'src/app/services/form.service';

@Component({
  selector: 'app-baccarat-form',
  templateUrl: './baccarat-form.component.html',
  styleUrls: ['./baccarat-form.component.css']
})
export class BaccaratFormComponent implements OnInit {

  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  @Output() dataEmitter: EventEmitter<any> = new EventEmitter();

  algorithms?: any[];
  numberOfShoes?: number[]

  baccaratForm?: FormGroup;

  constructor(
    private el: ElementRef,
    private baccaratService: BaccaratService,
    private formService: FormService) {
  }

  ngOnInit(): void {
    this.initAlgorithms();
    this.initNumberOfShoes();
    this.bindForm();
  }

  initAlgorithms(): void {
    this.algorithms = [
      { viewValue: 'Algorithm 1', value:'algorithm1'},
      { viewValue: 'Algorithm 2', value:'algorithm2'},
      { viewValue: 'Algorithm 3', value:'algorithm3'},
      { viewValue: 'Algorithm 4', value:'algorithm4'}
    ];
  }

  initNumberOfShoes(): void {
    this.numberOfShoes = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20];
  }

  bindForm(): void {
    this.baccaratForm = new BaccaratForm().toForm();
    console.log(this.baccaratForm);

  }

  play(): void {
    this.f.markAllAsTouched();
    if (this.f.valid) {
      const data = new BaccaratForm().toModel(this.f);
      this.baccaratService.play(data).pipe(
        takeUntilDestroyed(this.destroyRef),
        tap(data => {
          this.dataEmitter.emit(data);
        })
      )
      .subscribe();
    } else {
      this.formService.putFocusOnFirstInvalidField(this.el);
    }
    // const data = {
    //   numberOfShoes: 10,
    //   winsToIncrease: 2,
    //   lostsToStopIncrease: 2,
    //   winLostPairsTOBreak: 10,
    //   winBalanceToBreak: 5000000000,
    //   looseBalanceToBreak: -10000000000
    // };

  }

  get f(): FormGroup {
    return this.baccaratForm as FormGroup;
  }

  get algorithm() {
    return this.f?.get('algorithm');
  }

}
