import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadComponent: () => import('./pages/dashboard/dashboard').then(m => m.Dashboard)
  },
  {
    path: 'submit',
    loadComponent: () => import('./pages/submit/submit').then(m => m.Submit)
  },
  {
    path: 'history',
    loadComponent: () => import('./pages/history/history').then(m => m.History)
  },
  {
    path: 'submissions/:id',
    loadComponent: () =>
      import('./pages/submission-detail/submission-detail').then(m => m.SubmissionDetail)
  },
  { path: '**', redirectTo: 'dashboard' }
];