import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../service/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  console.log('=== authGuard ===');
  console.log('Token:', localStorage.getItem('jwt'));
  console.log('isLoggedIn:', authService.isLoggedIn());

  if (authService. isLoggedIn()) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};