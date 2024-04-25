import { TestBed } from '@angular/core/testing';

import { BaccaratService } from './baccarat.service';

describe('BaccaratService', () => {
  let service: BaccaratService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(BaccaratService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
