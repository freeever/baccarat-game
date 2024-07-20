import { Component, DestroyRef, ElementRef, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormGroup } from '@angular/forms';
import { tap } from 'rxjs';
import { BaccaratForm } from 'src/app/model/baccarat-form.model';
import { BaccaratService } from 'src/app/services/baccarat.service';
import { FormService } from 'src/app/services/form.service';
import { ALGORITHMS } from 'src/app/shared/constants';

@Component({
  selector: 'app-baccarat-form',
  templateUrl: './baccarat-form.component.html',
  styleUrls: ['./baccarat-form.component.css']
})
export class BaccaratFormComponent implements OnInit {

  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  @Output() dataEmitter: EventEmitter<any> = new EventEmitter();

  numberOfShoes?: number[]

  baccaratForm?: FormGroup;

  constructor(
    private el: ElementRef,
    private baccaratService: BaccaratService,
    private formService: FormService) {
  }

  ngOnInit(): void {
    this.initNumberOfShoes();
    this.bindForm();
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
          this.dataEmitter.emit(data[0]);
        })
      )
      .subscribe();
    } else {
      this.formService.putFocusOnFirstInvalidField(this.el);
    }
  }

  get f(): FormGroup {
    return this.baccaratForm as FormGroup;
  }

  get algorithm() {
    return this.f?.get('algorithm');
  }

  get algorithms() {
    return ALGORITHMS;
  }
}
