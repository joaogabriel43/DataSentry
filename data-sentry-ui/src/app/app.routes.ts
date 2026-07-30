import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'runs', loadComponent: () => import('./features/runs/runs.component').then(m => m.RunsComponent) },
  { path: 'runs/:id/violations', loadComponent: () => import('./features/violations/violations.component').then(m => m.ViolationsComponent) },
  { path: 'rules', loadComponent: () => import('./features/rules/rules.component').then(m => m.RulesComponent) }
];
