import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { SesionService } from '../servicios/sesion.service';

export const autenticacionInterceptor: HttpInterceptorFn = (solicitud, siguiente) => {
  const sesion = inject(SesionService);
  const router = inject(Router);
  const token = sesion.tokenSenal();
  const peticion = token
    ? solicitud.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : solicitud;

  return siguiente(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !solicitud.url.includes('/api/auth/')) {
        sesion.salir();
        void router.navigate(['/acceso']);
      }
      return throwError(() => error);
    }),
  );
};
