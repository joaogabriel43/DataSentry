import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ValidationRunService } from '../../core/services/validation-run.service';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { SeverityBadgeComponent } from '../../shared/components/severity-badge/severity-badge.component';

@Component({
  selector: 'app-runs',
  standalone: true,
  imports: [CommonModule, LoadingSpinnerComponent, EmptyStateComponent, SeverityBadgeComponent],
  templateUrl: './runs.component.html'
})
export class RunsComponent implements OnInit {
  constructor(public runService: ValidationRunService, private router: Router) {}

  ngOnInit(): void {
    this.runService.fetchRecentRuns();
  }

  viewViolations(runId: number): void {
    this.router.navigate(['/runs', runId, 'violations']);
  }
}
