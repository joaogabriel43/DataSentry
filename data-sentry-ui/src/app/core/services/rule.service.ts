import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap, finalize } from 'rxjs/operators';
import { ValidationRule } from '../models/validation-rule.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class RuleService {
  private apiUrl = environment.apiUrl + '/admin/validations/rules';
  
  private rulesSubject = new BehaviorSubject<ValidationRule[]>([]);
  public rules$ = this.rulesSubject.asObservable();
  
  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  constructor(private http: HttpClient) {}

  fetchRules(): void {
    this.loadingSubject.next(true);
    this.http.get<ValidationRule[]>(this.apiUrl)
      .pipe(
        tap(data => this.rulesSubject.next(data)),
        finalize(() => this.loadingSubject.next(false))
      )
      .subscribe();
  }
}
