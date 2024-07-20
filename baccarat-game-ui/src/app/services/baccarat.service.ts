import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BACCARAT_URL_MAPPING, BACCARAT_URL_MAX_PLAYER_LOST } from '../shared/urls';

@Injectable({
  providedIn: 'root'
})
export class BaccaratService {

  constructor(private http: HttpClient) { }

  play(data: any): Observable<any> {
    const url = `${BACCARAT_URL_MAPPING[data.algorithm]}`;
    return this.http.post(url, data);
  }

  findMaxPlayerLost(algorithm: string): Observable<any> {
    const url = `${BACCARAT_URL_MAX_PLAYER_LOST}/${algorithm}`;
    return this.http.get(url);
  }
}
