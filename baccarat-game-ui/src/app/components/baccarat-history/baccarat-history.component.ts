import { ChangeDetectorRef, Component, DestroyRef, ElementRef, EventEmitter, inject, OnInit, Output } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';
import { BaccaratQueryForm } from 'src/app/model/baccarat-query-form.model';
import { BaccaratService } from 'src/app/services/baccarat.service';
import { FormService } from 'src/app/services/form.service';
import { ALGORITHMS } from 'src/app/shared/constants';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { tap } from 'rxjs';

@Component({
  selector: 'app-baccarat-history',
  templateUrl: './baccarat-history.component.html',
  styleUrls: ['./baccarat-history.component.css']
})
export class BaccaratHistoryComponent implements OnInit {

  private readonly destroyRef: DestroyRef = inject(DestroyRef);

  @Output() dataEmitter: EventEmitter<any> = new EventEmitter();

  baccaratQueryForm?: FormGroup;

  gameResult: any;

  constructor(
    private el: ElementRef,
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog,
    private baccaratService: BaccaratService,
    private formService: FormService) {
  }

  ngOnInit(): void {
    this.bindForm();
  }

  bindForm(): void {
    this.baccaratQueryForm = new BaccaratQueryForm().toForm();
  }

  search() {

  }

  findMaxLost() {
    this.f.markAllAsTouched();
    if (this.f.valid) {
      const data = new BaccaratQueryForm().toModel(this.f);
      this.baccaratService.findMaxPlayerLost(this.algorithm?.value).pipe(
        takeUntilDestroyed(this.destroyRef),
        tap(data => {
          this.gameResult = data[0];
          this.cdr.markForCheck();
        })
      )
      .subscribe();
    } else {
      this.formService.putFocusOnFirstInvalidField(this.el);
    }
  }

  clearHistory(): void {
    const dialogRef = this.dialog.open(ConfirmDialogComponent);

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.confirmClear();
      }
    });
  }

  confirmClear(): void {
  }

  get f(): FormGroup {
    return this.baccaratQueryForm as FormGroup;
  }

  get algorithm() {
    return this.f?.get('algorithm');
  }

  get algorithms() {
    return ALGORITHMS;
  }

  get results() {
    return this.gameResult ? this.gameResult.betResults : [];
  }
}
