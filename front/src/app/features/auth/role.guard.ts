import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './user.interface';

/** Réserve une page à un rôle. Simple confort de navigation : la vraie protection est côté serveur. */
export function roleGuard(role: Role): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    return auth.user()?.role === role || inject(Router).parseUrl(auth.homeUrl());
  };
}
