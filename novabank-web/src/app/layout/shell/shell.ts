import { BreakpointObserver } from '@angular/cdk/layout';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatMenuModule } from '@angular/material/menu';
import { MatSidenavModule } from '@angular/material/sidenav';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { ROLE_LABEL } from '../../shared/models/labels';
import { RoleName } from '../../shared/models/api.models';
import { NAV_ITEMS } from '../nav';

@Component({
  selector: 'nb-shell',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
  ],
  templateUrl: './shell.html',
})
export class Shell {
  private readonly breakpoints = inject(BreakpointObserver);
  protected readonly auth = inject(AuthService);
  protected readonly opened = signal(true);
  private lastCompact = false;

  protected readonly compact = toSignal(
    this.breakpoints.observe('(max-width: 900px)').pipe(map((result) => result.matches)),
    { initialValue: false },
  );

  protected readonly items = computed(() => {
    const roles = this.auth.session()?.roles ?? [];
    return NAV_ITEMS.filter((item) => item.roles.some((role) => roles.includes(role)));
  });

  protected readonly roleLine = computed(() => {
    const roles = this.auth.session()?.roles ?? [];
    return roles.map((role) => ROLE_LABEL[role as RoleName] ?? role).join(' · ');
  });

  constructor() {
    effect(() => {
      const compact = this.compact();
      if (compact !== this.lastCompact) {
        this.lastCompact = compact;
        this.opened.set(!compact);
      }
    });
  }

  protected toggle(): void {
    this.opened.set(!this.opened());
  }

  protected navigate(): void {
    if (this.compact()) this.opened.set(false);
  }

  protected logout(): void {
    this.auth.logout();
  }

  protected logoutAll(): void {
    this.auth.logoutAll();
  }
}
