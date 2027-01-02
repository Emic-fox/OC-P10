import { Component, input } from '@angular/core';

/** Toujours présent dans la page, même vide : le lecteur d'écran annonce ainsi le texte dès qu'il change. */
@Component({
  selector: 'app-error-message',
  host: { class: 'block' },
  template: `<p class="text-red-700" role="alert">{{ message() }}</p>`,
})
export class ErrorMessage {
  readonly message = input('');
}
