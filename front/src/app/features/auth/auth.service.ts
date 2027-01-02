import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Service, signal } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap } from 'rxjs';
import { User } from './user.interface';

@Service()
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly currentUser = signal<User | null>(null);

  /** Utilisateur connecté, ou null. */
  readonly user = this.currentUser.asReadonly();

  /** Demande au serveur qui est connecté : le cookie de session est illisible en JavaScript. */
  loadUser(): Observable<User | null> {
    return this.http.get<User>('/api/auth/me').pipe(
      catchError(() => of(null)),
      tap((user) => this.currentUser.set(user)),
    );
  }

  login(email: string, password: string): Observable<User | null> {
    // HttpParams envoie un formulaire classique, le format attendu par Spring Security
    const body = new HttpParams({ fromObject: { email, password } });
    return this.http.post('/api/auth/login', body).pipe(switchMap(() => this.loadUser()));
  }

  logout(): Observable<void> {
    return this.http.post('/api/auth/logout', null).pipe(
      // La déconnexion efface le jeton CSRF : cet appel en récupère un nouveau pour la prochaine connexion.
      // Il vide aussi l'utilisateur, car le serveur répond 401.
      switchMap(() => this.loadUser()),
      map(() => undefined),
    );
  }

  /** Page d'accueil selon le rôle. */
  homeUrl(): string {
    switch (this.user()?.role) {
      case 'CUSTOMER':
        return '/chat';
      case 'ADVISOR':
        return '/advisor';
      default:
        return '/login';
    }
  }
}
