import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BaccaratService {
  private apiUrl = 'http://localhost:8080/api/v1/baccarat/play';

  constructor(private http: HttpClient) { }

  play(data: any): Observable<any> {
    return this.http.post(this.apiUrl, data);
  }
}
