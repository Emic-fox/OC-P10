import { Component, input, output, signal } from '@angular/core';
import { form, FormField, maxLength, required } from '@angular/forms/signals';
import { Button } from '../../../shared/components/button';

@Component({
  imports: [Button, FormField],
  selector: 'app-message-form',
  template: `
    <form class="grid gap-2" (submit)="onSubmit($event)">
      <label class="grid gap-1">
        Votre message
        <textarea
          rows="3"
          class="rounded border border-gray-500 p-2"
          [formField]="messageForm.content"
        ></textarea>
      </label>
      <app-button type="submit" [disabled]="disabled()">Envoyer</app-button>
    </form>
  `,
})
export class MessageForm {
  readonly disabled = input(false);

  readonly submitted = output<string>();

  private readonly message = signal({ content: '' });
  protected readonly messageForm = form(this.message, (path) => {
    required(path.content);
    maxLength(path.content, 2000);
  });

  protected onSubmit(event: Event) {
    event.preventDefault();
    const content = this.message().content.trim();
    if (!content || this.disabled()) return;
    
    this.submitted.emit(content);
    this.message.set({ content: '' });
  }
}