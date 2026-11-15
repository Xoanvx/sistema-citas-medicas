import { ChangeDetectorRef, Component, Input, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

export interface Paciente {
  id: number;
  nombre: string;
  apellidos?: string | null;
  dni: string;
  correo: string;
}

@Component({
  selector: 'app-paciente-editar',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './paciente-editar.html',
  styleUrl: './paciente-editar.css',
})
export class PacienteEditar implements OnInit {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  private cdr = inject(ChangeDetectorRef);
  private apiUrl = 'http://localhost:8080/api/pacientes';

  @Input() pacienteId?: number;
  mensaje = signal('');
  error = signal('');
  cargando = signal(false);

  editarForm: FormGroup = this.fb.group({
    id: [null, [Validators.required, Validators.min(1)]],
    nombre: ['', [Validators.required, Validators.minLength(2)]],
    apellidos: [''],
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    correo: ['', [Validators.required, Validators.email]],
  });

  ngOnInit(): void {
    if (this.pacienteId) {
      this.editarForm.patchValue({ id: this.pacienteId });
      this.cargarPaciente(this.pacienteId);
    }
  }

  cargarPaciente(idParam?: number): void {
    const rawId = idParam ?? this.editarForm.get('id')?.value;
    const id = Number(rawId);

    this.mensaje.set('');
    this.error.set('');

    if (!rawId || Number.isNaN(id) || id < 1) {
      this.editarForm.get('id')?.markAsTouched();
      this.error.set('Ingrese un ID de paciente válido.');
      return;
    }

    this.cargando.set(true);

    this.http.get<Paciente>(`${this.apiUrl}/${id}`).subscribe({
      next: (paciente) => {
        this.cargando.set(false);
        this.editarForm.patchValue({
          id: paciente.id,
          nombre: paciente.nombre ?? '',
          apellidos: paciente.apellidos ?? '',
          dni: paciente.dni ?? '',
          correo: paciente.correo ?? '',
        });
        this.editarForm.updateValueAndValidity();
        this.cdr.markForCheck();
      },
      error: (err: HttpErrorResponse) => {
        this.cargando.set(false);
        if (err.status === 404) {
          this.error.set(`No se encontró un paciente con el ID ${id}.`);
        } else if (err.status === 0) {
          this.error.set('No se pudo conectar con el servidor backend (http://localhost:8080).');
        } else {
          this.error.set(`Error al cargar el paciente (HTTP ${err.status}).`);
        }
        this.cdr.markForCheck();
      },
    });
  }

  onSubmit(): void {
    if (this.editarForm.invalid) {
      this.editarForm.markAllAsTouched();
      return;
    }

    const { id, nombre, apellidos, dni, correo } = this.editarForm.getRawValue();
    const pacienteId = Number(id);
    const payload = {
      nombre: String(nombre ?? '').trim(),
      apellidos: String(apellidos ?? '').trim(),
      dni: String(dni ?? '').trim(),
      correo: String(correo ?? '').trim(),
    };

    this.mensaje.set('');
    this.error.set('');

    this.http.put<Paciente>(`${this.apiUrl}/${pacienteId}`, payload).subscribe({
      next: (actualizado) => {
        this.editarForm.patchValue({
          id: actualizado.id ?? pacienteId,
          nombre: actualizado.nombre,
          apellidos: actualizado.apellidos ?? '',
          dni: actualizado.dni,
          correo: actualizado.correo,
        });
        this.mensaje.set('Datos del paciente actualizados correctamente.');
        this.cdr.markForCheck();
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 404) {
          this.error.set(`No existe un paciente con el ID ${pacienteId}.`);
        } else if (err.status === 400) {
          this.error.set('Datos inválidos. Verifica nombre y DNI.');
        } else {
          this.error.set('Error al actualizar los datos del paciente.');
        }
        this.cdr.markForCheck();
      },
    });
  }
}
