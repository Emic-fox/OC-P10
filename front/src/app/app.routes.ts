import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { AuthService } from './features/auth/auth.service';
import { roleGuard } from './features/auth/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Connexion - Your Car Your Way',
    loadComponent: () => import('./features/auth/pages/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'chat',
    title: 'Service client - Your Car Your Way',
    canActivate: [roleGuard('CUSTOMER')],
    loadComponent: () =>
      import('./features/chat/pages/customer-chat-page').then((m) => m.CustomerChatPage),
  },
  {
    path: 'advisor',
    title: 'Espace conseiller - Your Car Your Way',
    canActivate: [roleGuard('ADVISOR')],
    loadComponent: () =>
      import('./features/chat/pages/advisor-chat-page').then((m) => m.AdvisorChatPage),
  },
  { path: '**', redirectTo: () => inject(AuthService).homeUrl() },
];
