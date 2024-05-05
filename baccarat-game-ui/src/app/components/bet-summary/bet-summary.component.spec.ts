import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BetSummaryComponent } from './bet-summary.component';

describe('BetSummaryComponent', () => {
  let component: BetSummaryComponent;
  let fixture: ComponentFixture<BetSummaryComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [BetSummaryComponent]
    });
    fixture = TestBed.createComponent(BetSummaryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
