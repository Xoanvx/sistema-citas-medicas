import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService } from '../servicios/api.service';
import { SesionService } from '../servicios/sesion.service';
import { mensajeError } from '../servicios/utilidades';

@Component({
  selector: 'app-acceso',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './acceso.html',
})
export class Acceso {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);
  private readonly ruta = inject(ActivatedRoute);

  readonly error = signal('');
  readonly aviso = signal(this.ruta.snapshot.queryParamMap.get('mensaje') ?? '');

  readonly formulario = this.fb.group({
    correo: ['', [Validators.required, Validators.email]],
    contrasena: ['', Validators.required],
  });

  enviar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.error.set('');
    const { correo, contrasena } = this.formulario.getRawValue();
    this.api.login({ correo: correo ?? '', contrasena: contrasena ?? '' }).subscribe({
      next: (respuesta) => {
        this.sesion.iniciar(respuesta.token, respuesta.nombre, respuesta.rol);
        void this.router.navigate([respuesta.rol === 'MEDICO' ? '/medico' : '/paciente']);
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo iniciar sesión')),
    });
  }
}
