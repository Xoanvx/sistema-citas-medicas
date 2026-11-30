import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../servicios/api.service';
import { Cita } from '../servicios/modelos';
import { claseEstado, etiquetaEstado, formatearHora, hoyISO, mensajeError } from '../servicios/utilidades';

@Component({
  selector: 'app-medico',
  imports: [ReactiveFormsModule],
  templateUrl: './medico.html',
})
export class Medico {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);

  readonly hoy = hoyISO();
  readonly citas = signal<Cita[]>([]);
  readonly mensaje = signal('');
  readonly error = signal('');
  readonly citaAtendiendo = signal<number | null>(null);
  readonly citaCancelando = signal<number | null>(null);

  readonly filtro = this.fb.group({
    fecha: [this.hoy, Validators.required],
    estado: [''],
  });

  readonly atenderForm = this.fb.group({
    diagnostico: ['', Validators.required],
    tratamiento: [''],
  });

  readonly cancelarForm = this.fb.group({
    motivo: ['', Validators.required],
  });

  constructor() {
    this.filtro.valueChanges.subscribe(() => this.cargarCitas());
    this.cargarCitas();
  }

  cargarCitas(): void {
    const { fecha, estado } = this.filtro.getRawValue();
    this.api.citasDelMedico(fecha ?? this.hoy, estado || undefined).subscribe({
      next: (citas) => this.citas.set(citas),
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo cargar las citas')),
    });
  }

  abrirAtencion(citaId: number): void {
    this.citaAtendiendo.set(citaId);
    this.citaCancelando.set(null);
    this.atenderForm.reset({ diagnostico: '', tratamiento: '' });
    this.error.set('');
  }

  abrirCancelacion(citaId: number): void {
    this.citaCancelando.set(citaId);
    this.citaAtendiendo.set(null);
    this.cancelarForm.reset({ motivo: '' });
    this.error.set('');
  }

  atender(): void {
    const citaId = this.citaAtendiendo();
    if (!citaId || this.atenderForm.invalid) {
      this.atenderForm.markAllAsTouched();
      return;
    }
    const { diagnostico, tratamiento } = this.atenderForm.getRawValue();
    this.api.atender(citaId, diagnostico ?? '', tratamiento ?? '').subscribe({
      next: () => {
        this.citaAtendiendo.set(null);
        this.mensaje.set('Consulta registrada y cita atendida.');
        this.error.set('');
        this.cargarCitas();
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo registrar la consulta')),
    });
  }

  noAsistio(citaId: number): void {
    this.api.marcarNoAsistio(citaId).subscribe({
      next: () => {
        this.mensaje.set('Cita marcada como No asistió.');
        this.error.set('');
        this.cargarCitas();
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo actualizar la cita')),
    });
  }

  cancelar(): void {
    const citaId = this.citaCancelando();
    if (!citaId || this.cancelarForm.invalid) {
      this.cancelarForm.markAllAsTouched();
      return;
    }
    const motivo = this.cancelarForm.getRawValue().motivo ?? '';
    this.api.cancelar(citaId, motivo).subscribe({
      next: () => {
        this.citaCancelando.set(null);
        this.mensaje.set('Cita cancelada.');
        this.error.set('');
        this.cargarCitas();
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo cancelar la cita')),
    });
  }

  formatearHora(hora: string): string {
    return formatearHora(hora);
  }

  etiquetaEstado(estado: string): string {
    return etiquetaEstado(estado);
  }

  claseEstado(estado: string): string {
    return claseEstado(estado);
  }
}
