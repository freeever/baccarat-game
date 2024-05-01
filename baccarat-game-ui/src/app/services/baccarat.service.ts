import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BaccaratService {
  private apiUrl = 'http://localhost:8080/api/deal/10';

  constructor(private http: HttpClient) { }

  play(): Observable<any> {
    return this.http.get(this.apiUrl);
  }
}
