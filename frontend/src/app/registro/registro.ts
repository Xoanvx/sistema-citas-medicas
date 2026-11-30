import { Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService, DatosRegistro } from '../servicios/api.service';
import { mensajeError } from '../servicios/utilidades';

function validarRegistro(control: AbstractControl): ValidationErrors | null {
  const formulario = control as FormGroup;
  const correo = String(formulario.get('correo')?.value ?? '').trim().toLowerCase();
  const esMedico = correo.endsWith('@medico.com');
  const errores: ValidationErrors = {};

  if (esMedico) {
    if (!String(formulario.get('especialidad')?.value ?? '').trim()) errores['faltaEspecialidad'] = true;
    if (!String(formulario.get('colegiatura')?.value ?? '').trim()) errores['faltaColegiatura'] = true;
  } else {
    if (!String(formulario.get('apellidos')?.value ?? '').trim()) errores['faltaApellidos'] = true;
    if (!/^\d{8}$/.test(String(formulario.get('dni')?.value ?? ''))) errores['dniInvalido'] = true;
  }
  if (formulario.get('contrasena')?.value !== formulario.get('confirmacion')?.value) {
    errores['noCoinciden'] = true;
  }
  return Object.keys(errores).length > 0 ? errores : null;
}

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registro.html',
})
export class Registro {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  readonly correo = signal('');
  readonly esMedico = computed(() => this.correo().trim().toLowerCase().endsWith('@medico.com'));
  readonly error = signal('');

  readonly formulario = this.fb.group({
    nombre: ['', [Validators.required, Validators.minLength(2)]],
    apellidos: [''],
    dni: [''],
    especialidad: [''],
    colegiatura: [''],
    correo: ['', [Validators.required, Validators.email]],
    contrasena: ['', [Validators.required, Validators.minLength(8), Validators.pattern(/^(?=.*[A-Za-z])(?=.*[0-9]).{8,}$/)]],
    confirmacion: ['', Validators.required],
  }, { validators: validarRegistro });

  constructor() {
    this.formulario.controls.correo.valueChanges.subscribe((valor) => {
      this.correo.set(valor ?? '');
      this.formulario.updateValueAndValidity({ emitEvent: false });
    });
  }

  enviar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.error.set('');
    const datos = this.formulario.getRawValue();
    const registro: DatosRegistro = this.esMedico()
      ? {
          nombre: datos.nombre ?? '',
          especialidad: datos.especialidad ?? '',
          colegiatura: datos.colegiatura ?? '',
          correo: datos.correo ?? '',
          contrasena: datos.contrasena ?? '',
        }
      : {
          nombre: datos.nombre ?? '',
          apellidos: datos.apellidos ?? '',
          dni: datos.dni ?? '',
          correo: datos.correo ?? '',
          contrasena: datos.contrasena ?? '',
        };

    this.api.registrar(registro).subscribe({
      next: () => void this.router.navigate(['/acceso'], { queryParams: { mensaje: 'Registro exitoso. Inicie sesión.' } }),
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo registrar')),
    });
  }
}
