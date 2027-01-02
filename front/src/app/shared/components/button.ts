import { Component, input } from '@angular/core';

@Component({
  selector: 'app-button',
  host: { class: 'inline-block' },
  template: `
    <button
      [type]="type()"
      [disabled]="disabled()"
      class="w-full rounded bg-primary px-4 py-2 text-white disabled:opacity-60 cursor-pointer"
    >
      <ng-content />
    </button>
  `,
})
export class Button {
  readonly type = input<'button' | 'submit'>('button');
  readonly disabled = input(false);
}
