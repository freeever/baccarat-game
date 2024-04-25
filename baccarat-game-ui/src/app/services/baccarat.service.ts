import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BaccaratService {

  private numberOfDecks: number = 8;
  private apiUrl = 'http://localhost:8080/api/deal/';

  constructor(private http: HttpClient) { }

  play(betType: string): Observable<any> {
    return this.http.get(this.apiUrl + betType + '/' + this.numberOfDecks);
  }
}
