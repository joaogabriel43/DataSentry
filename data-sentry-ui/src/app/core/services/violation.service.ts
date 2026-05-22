import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, tap, throwError } from 'rxjs';
import { Page } from '../models/page.model';
import { ValidationViolation } from '../models/validation-violation.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ViolationService {
  private violationsSubject = new BehaviorSubject<Page<ValidationViolation> | null>(null);
  public violations$ = this.violationsSubject.asObservable();
  
  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  private errorSubject = new BehaviorSubject<string | null>(null);
  public error$ = this.errorSubject.asObservable();

  constructor(private http: HttpClient) {}

  fetchViolations(runId: number, page: number = 0, size: number = 20): void {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());

    this.http.get<Page<ValidationViolation>>(`${environment.apiUrl}/runs/${runId}/violations`, { params }).pipe(
      tap(pageData => this.violationsSubject.next(pageData)),
      catchError(err => {
        this.errorSubject.next('Failed to load violations.');
        return throwError(() => err);
      })
    ).subscribe({
      complete: () => this.loadingSubject.next(false),
      error: () => this.loadingSubject.next(false)
    });
  }
}
