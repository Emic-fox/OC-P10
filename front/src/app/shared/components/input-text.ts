import { Component, input, model } from '@angular/core';
import { FormValueControl } from '@angular/forms/signals';

/** Un champ et son libellé, à relier à un formulaire avec [formField]. */
@Component({
  selector: 'app-input-text',
  template: `
    <label class="grid gap-1">
      {{ label() }}
      <input
        class="rounded border border-gray-500 p-2"
        [type]="type()"
        [autocomplete]="autocomplete()"
        [required]="required()"
        [value]="value()"
        (input)="value.set($event.target.value)"
      />
    </label>
  `,
})
export class InputText implements FormValueControl<string> {
  readonly label = input.required<string>();
  readonly type = input<'text' | 'email' | 'password'>('text');
  readonly autocomplete = input<'off' | 'username' | 'current-password'>('off');

  /** Renseignés par [formField]. */
  readonly value = model('');
  readonly required = input(false);
}
