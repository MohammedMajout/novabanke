import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { EmptyState } from '../../../shared/ui/empty-state';

@Component({
  selector: 'nb-forbidden',
  imports: [EmptyState, RouterLink, MatButtonModule],
  template: `
    <nb-empty-state icon="lock" title="Accès refusé" message="Votre rôle ne permet pas d’ouvrir cette page.">
      <a mat-stroked-button routerLink="/">Retour à l’accueil</a>
    </nb-empty-state>
  `,
})
export class ForbiddenPage {}
