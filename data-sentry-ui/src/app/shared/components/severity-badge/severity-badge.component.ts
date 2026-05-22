import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-severity-badge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span [ngClass]="badgeClass" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border">
      {{ severity }}
    </span>
  `
})
export class SeverityBadgeComponent {
  @Input() severity!: string;

  get badgeClass(): string {
    switch (this.severity?.toUpperCase()) {
      case 'HIGH':
      case 'ERROR':
        return 'bg-red-50 text-red-700 border-red-200';
      case 'MEDIUM':
      case 'WARNING':
        return 'bg-yellow-50 text-yellow-800 border-yellow-200';
      case 'LOW':
      case 'INFO':
        return 'bg-gray-50 text-gray-700 border-gray-200';
      default:
        return 'bg-blue-50 text-blue-700 border-blue-200';
    }
  }
}
