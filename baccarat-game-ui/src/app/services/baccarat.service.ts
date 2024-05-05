import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { BACCARAT_URL_MAPPING } from '../shared/urls';

@Injectable({
  providedIn: 'root'
})
export class BaccaratService {

  constructor(private http: HttpClient) { }

  play(data: any): Observable<any> {
    const url = BACCARAT_URL_MAPPING[data.algorithm];
    return this.http.post(url, data);
  }
}
