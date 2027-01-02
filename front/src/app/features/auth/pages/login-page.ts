import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth.service';
import { Credentials, LoginForm } from '../components/login-form';

@Component({
  imports: [LoginForm],
  selector: 'app-login-page',
  template: `
    <h1 class="mb-4 text-2xl font-bold">Connexion</h1>
    <app-login-form [error]="error()" (submitted)="login($event)" />
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly error = signal('');

  protected login({ email, password }: Credentials) {
    this.error.set('');
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigateByUrl(this.auth.homeUrl()),
      error: (err: HttpErrorResponse) =>
        this.error.set(
          err.status === 401
            ? 'E-mail ou mot de passe incorrect.'
            : 'Le serveur ne répond pas. Réessayez.',
        ),
    });
  }
}
