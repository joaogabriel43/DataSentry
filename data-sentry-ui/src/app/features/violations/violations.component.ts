import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';
import { ViolationService } from '../../core/services/violation.service';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { Page } from '../../core/models/page.model';
import { ValidationViolation } from '../../core/models/validation-violation.model';

@Component({
  selector: 'app-violations',
  standalone: true,
  imports: [CommonModule, RouterLink, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './violations.component.html'
})
export class ViolationsComponent implements OnInit, OnDestroy {
  runId!: number;
  currentPage = 0;
  pageSize = 20;
  pageData: Page<ValidationViolation> | null = null;
  private sub!: Subscription;

  constructor(
    private route: ActivatedRoute,
    public violationService: ViolationService
  ) {}

  ngOnInit(): void {
    this.sub = this.violationService.violations$.subscribe(data => this.pageData = data);
    
    this.route.paramMap.subscribe(params => {
      const idStr = params.get('id');
      if (idStr) {
        this.runId = +idStr;
        this.loadViolations();
      }
    });
  }

  ngOnDestroy(): void {
    if (this.sub) this.sub.unsubscribe();
  }

  loadViolations(): void {
    this.violationService.fetchViolations(this.runId, this.currentPage, this.pageSize);
  }

  nextPage(): void {
    if (this.pageData && !this.pageData.last) {
      this.currentPage++;
      this.loadViolations();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadViolations();
    }
  }
}
