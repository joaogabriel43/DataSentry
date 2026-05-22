import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ChartConfiguration } from 'chart.js';
import { NgChartsModule } from 'ng2-charts';
import { ValidationRunService } from '../../core/services/validation-run.service';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ValidationRun } from '../../core/models/validation-run.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, NgChartsModule, LoadingSpinnerComponent, EmptyStateComponent],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  runs: ValidationRun[] = [];
  todayRuns: number = 0;
  todayViolations: number = 0;
  topTables: { name: string, violations: number }[] = [];
  
  lineChartData: ChartConfiguration<'line'>['data'] = {
    labels: [],
    datasets: [
      {
        data: [],
        label: 'Violations',
        fill: true,
        tension: 0.4,
        borderColor: '#3b82f6',
        backgroundColor: 'rgba(59, 130, 246, 0.2)'
      }
    ]
  };
  lineChartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    }
  };

  constructor(public runService: ValidationRunService) {}

  ngOnInit(): void {
    this.runService.fetchRecentRuns();
    this.runService.runs$.subscribe(data => {
      this.runs = data;
      this.calculateMetrics();
      this.prepareChartData();
    });
  }

  calculateMetrics() {
    if (!this.runs.length) return;
    
    const today = new Date().toISOString().split('T')[0];
    this.todayRuns = this.runs.filter(r => r.startedAt.startsWith(today)).length;
    this.todayViolations = this.runs
      .filter(r => r.startedAt.startsWith(today))
      .reduce((sum, r) => sum + (r.totalViolations || 0), 0);
      
    const tableMap = new Map<string, number>();
    this.runs.forEach(r => {
      tableMap.set(r.tableName, (tableMap.get(r.tableName) || 0) + (r.totalViolations || 0));
    });
    this.topTables = Array.from(tableMap.entries())
      .map(([name, violations]) => ({ name, violations }))
      .sort((a, b) => b.violations - a.violations)
      .slice(0, 5);
  }

  prepareChartData() {
    if (!this.runs.length) {
      this.lineChartData = { labels: [], datasets: [{ data: [] }] };
      return;
    }

    const last7Days = Array.from({length: 7}, (_, i) => {
      const d = new Date();
      d.setDate(d.getDate() - i);
      return d.toISOString().split('T')[0];
    }).reverse();

    const violationsPerDay = new Map<string, number>();
    last7Days.forEach(day => violationsPerDay.set(day, 0));

    this.runs.forEach(run => {
      const runDay = run.startedAt.split('T')[0];
      if (violationsPerDay.has(runDay)) {
        violationsPerDay.set(runDay, violationsPerDay.get(runDay)! + (run.totalViolations || 0));
      }
    });

    this.lineChartData = {
      labels: last7Days.map(d => {
        const parts = d.split('-');
        return `${parts[1]}/${parts[2]}`;
      }),
      datasets: [{
        ...this.lineChartData.datasets[0],
        data: last7Days.map(d => violationsPerDay.get(d)!)
      }]
    };
  }
}
