import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BaccaratFormComponent } from './baccarat-form.component';

describe('BaccaratFormComponent', () => {
  let component: BaccaratFormComponent;
  let fixture: ComponentFixture<BaccaratFormComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [BaccaratFormComponent]
    });
    fixture = TestBed.createComponent(BaccaratFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
