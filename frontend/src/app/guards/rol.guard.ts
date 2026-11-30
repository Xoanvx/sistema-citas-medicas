import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Rol } from '../servicios/modelos';
import { SesionService } from '../servicios/sesion.service';

export const guardRol = (rol: Rol): CanActivateFn => () => {
  const sesion = inject(SesionService);
  const router = inject(Router);
  if (sesion.tieneRol(rol)) {
    return true;
  }
  void router.navigate(['/acceso']);
  return false;
};
