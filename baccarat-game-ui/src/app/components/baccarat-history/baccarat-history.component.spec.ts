import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BaccaratHistoryComponent } from './baccarat-history.component';

describe('BaccaratHistoryComponent', () => {
  let component: BaccaratHistoryComponent;
  let fixture: ComponentFixture<BaccaratHistoryComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [BaccaratHistoryComponent]
    });
    fixture = TestBed.createComponent(BaccaratHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
