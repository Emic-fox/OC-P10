import { Component, output } from '@angular/core';
import { Button } from '../../../shared/components/button';

/** Réponse du client à la proposition de terminer. */
@Component({
  imports: [Button],
  selector: 'app-closure-prompt',
  template: `
    <div class="flex flex-wrap gap-2" role="group" aria-label="Terminer la conversation ?">
      <app-button (click)="confirmed.emit()">Oui, terminer</app-button>
      <app-button (click)="declined.emit()">Non, j'ai encore besoin d'aide</app-button>
    </div>
  `,
})
export class ClosurePrompt {
  readonly confirmed = output<void>();
  readonly declined = output<void>();
}
