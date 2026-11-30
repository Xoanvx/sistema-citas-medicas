import { Routes } from '@angular/router';
import { guardRol } from './guards/rol.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'acceso' },
  {
    path: 'acceso',
    loadComponent: () => import('./acceso/acceso').then((modulo) => modulo.Acceso),
  },
  {
    path: 'registro',
    loadComponent: () => import('./registro/registro').then((modulo) => modulo.Registro),
  },
  {
    path: 'paciente',
    canActivate: [guardRol('PACIENTE')],
    loadComponent: () => import('./paciente/paciente').then((modulo) => modulo.Paciente),
  },
  {
    path: 'medico',
    canActivate: [guardRol('MEDICO')],
    loadComponent: () => import('./medico/medico').then((modulo) => modulo.Medico),
  },
  { path: '**', redirectTo: 'acceso' },
];
