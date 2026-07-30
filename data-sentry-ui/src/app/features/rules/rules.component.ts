import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RuleService } from '../../core/services/rule.service';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { SeverityBadgeComponent } from '../../shared/components/severity-badge/severity-badge.component';

@Component({
  selector: 'app-rules',
  standalone: true,
  imports: [CommonModule, LoadingSpinnerComponent, EmptyStateComponent, SeverityBadgeComponent],
  templateUrl: './rules.component.html'
})
export class RulesComponent implements OnInit {
  constructor(public ruleService: RuleService) {}

  ngOnInit(): void {
    this.ruleService.fetchRules();
  }
}
