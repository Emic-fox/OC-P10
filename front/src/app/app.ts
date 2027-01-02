import { Component, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from './features/auth/auth.service';
import { Button } from './shared/components/button';

@Component({
  imports: [Button, RouterOutlet],
  selector: 'app-root',
  template: `
    <header class="flex items-center gap-4 border-b-4 border-primary px-4 py-3">
      <strong class="mr-auto">Your Car Your Way</strong>
      @if (auth.user(); as user) {
        <span>{{ user.firstName }} {{ user.lastName }}</span>
        <app-button (click)="logout()"> Se déconnecter </app-button>
      }
    </header>
    <main class="mx-auto max-w-4xl p-4">
      <router-outlet />
    </main>
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected logout() {
    this.auth.logout().subscribe(() => this.router.navigateByUrl('/login'));
  }
}
