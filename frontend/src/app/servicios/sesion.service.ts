import { Injectable, signal } from '@angular/core';
import { Rol } from './modelos';

@Injectable({ providedIn: 'root' })
export class SesionService {
  private readonly token = signal(sessionStorage.getItem('token') ?? '');
  private readonly nombre = signal(sessionStorage.getItem('nombre') ?? '');
  private readonly rol = signal<Rol | ''>((sessionStorage.getItem('rol') as Rol) ?? '');

  readonly tokenSenal = this.token.asReadonly();
  readonly nombreSenal = this.nombre.asReadonly();
  readonly rolSenal = this.rol.asReadonly();

  iniciar(token: string, nombre: string, rol: Rol): void {
    sessionStorage.setItem('token', token);
    sessionStorage.setItem('nombre', nombre);
    sessionStorage.setItem('rol', rol);
    this.token.set(token);
    this.nombre.set(nombre);
    this.rol.set(rol);
  }

  salir(): void {
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('nombre');
    sessionStorage.removeItem('rol');
    this.token.set('');
    this.nombre.set('');
    this.rol.set('');
  }

  autenticado(): boolean {
    return this.token().length > 0;
  }

  tieneRol(rol: Rol): boolean {
    return this.token().length > 0 && this.rol() === rol;
  }
}
