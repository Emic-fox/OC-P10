import { Component, input, output, signal } from '@angular/core';
import { form, FormField, required } from '@angular/forms/signals';
import { Button } from '../../../shared/components/button';
import { ErrorMessage } from '../../../shared/components/error-message';
import { InputText } from '../../../shared/components/input-text';

export interface Credentials {
  email: string;
  password: string;
}

/** Saisie seulement : la page décide quoi faire des identifiants. */
@Component({
  imports: [Button, ErrorMessage, FormField, InputText],
  selector: 'app-login-form',
  template: `
    <form class="grid max-w-sm gap-4" (submit)="onSubmit($event)">
      <app-input-text
        label="E-mail"
        type="email"
        autocomplete="username"
        [formField]="loginForm.email"
      />
      <app-input-text
        label="Mot de passe"
        type="password"
        autocomplete="current-password"
        [formField]="loginForm.password"
      />
      <app-button type="submit">Se connecter</app-button>
      <app-error-message [message]="error()" />
    </form>
  `,
})
export class LoginForm {
  readonly error = input('');
  readonly submitted = output<Credentials>();

  private readonly credentials = signal<Credentials>({ email: '', password: '' });
  protected readonly loginForm = form(this.credentials, (path) => {
    required(path.email);
    required(path.password);
  });

  protected onSubmit(event: Event) {
    event.preventDefault();
    if (this.loginForm().valid()) this.submitted.emit(this.credentials());
  }
}
