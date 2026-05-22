import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, tap, throwError } from 'rxjs';
import { ValidationRun } from '../models/validation-run.model';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ValidationRunService {
  private runsSubject = new BehaviorSubject<ValidationRun[]>([]);
  public runs$ = this.runsSubject.asObservable();
  
  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  private errorSubject = new BehaviorSubject<string | null>(null);
  public error$ = this.errorSubject.asObservable();

  constructor(private http: HttpClient) {}

  fetchRecentRuns(): void {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);
    this.http.get<ValidationRun[]>(`${environment.apiUrl}/runs`).pipe(
      tap(runs => this.runsSubject.next(runs)),
      catchError(err => {
        this.errorSubject.next('Failed to load validation runs.');
        return throwError(() => err);
      })
    ).subscribe({
      complete: () => this.loadingSubject.next(false),
      error: () => this.loadingSubject.next(false)
    });
  }
}
