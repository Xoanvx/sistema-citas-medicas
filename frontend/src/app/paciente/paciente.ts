import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../servicios/api.service';
import { Cita, Medico } from '../servicios/modelos';
import {
  claseEstado,
  etiquetaEstado,
  finMesISO,
  formatearHora,
  hoyISO,
  mensajeError,
} from '../servicios/utilidades';

@Component({
  selector: 'app-paciente',
  imports: [ReactiveFormsModule],
  templateUrl: './paciente.html',
})
export class Paciente {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);

  readonly hoy = hoyISO();
  readonly finMes = finMesISO();
  readonly medicos = signal<Medico[]>([]);
  readonly horarios = signal<string[]>([]);
  readonly fecha = signal(this.hoy);
  readonly medicoId = signal<number | null>(null);
  readonly horaSeleccionada = signal<string | null>(null);
  readonly mensaje = signal('');
  readonly error = signal('');
  readonly historial = signal<Cita[]>([]);
  readonly citaReprogramar = signal<number | null>(null);
  readonly detalleAbierto = signal<number | null>(null);
  readonly esDomingo = computed(() => new Date(`${this.fecha()}T12:00:00`).getDay() === 0);

  readonly formulario = this.fb.group({
    medicoId: ['', Validators.required],
    fecha: [this.hoy, Validators.required],
  });

  constructor() {
    this.formulario.controls.medicoId.valueChanges.subscribe((valor) => {
      this.medicoId.set(Number(valor) || null);
      this.cargarHorarios();
    });
    this.formulario.controls.fecha.valueChanges.subscribe((valor) => {
      this.fecha.set(String(valor));
      this.cargarHorarios();
    });
    this.cargarMedicos();
    this.cargarHistorial();
  }

  cargarMedicos(): void {
    this.api.listarMedicos().subscribe({
      next: (medicos) => {
        this.medicos.set(medicos);
        if (medicos.length > 0 && !this.medicoId()) {
          this.formulario.patchValue({ medicoId: String(medicos[0].id) });
        }
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo cargar los médicos')),
    });
  }

  cargarHorarios(): void {
    this.horarios.set([]);
    this.horaSeleccionada.set(null);
    this.mensaje.set('');
    this.error.set('');
    const medicoId = this.medicoId();
    const fecha = this.fecha();
    if (!medicoId || !fecha) return;
    if (this.esDomingo()) {
      this.error.set('No se atiende los domingos. Elija otro día.');
      return;
    }
    this.api.disponibilidad(medicoId, fecha).subscribe({
      next: (respuesta) => this.horarios.set(respuesta.horarios),
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo cargar la disponibilidad')),
    });
  }

  seleccionar(hora: string): void {
    this.horaSeleccionada.set(hora);
    this.error.set('');
  }

  confirmar(): void {
    const hora = this.horaSeleccionada();
    const medicoId = this.medicoId();
    if (!hora || !medicoId) {
      this.error.set('Seleccione un horario disponible.');
      return;
    }
    this.mensaje.set('');
    this.error.set('');
    const idReprogramar = this.citaReprogramar();
    const peticion = idReprogramar
      ? this.api.reprogramar(idReprogramar, this.fecha(), hora)
      : this.api.agendar(medicoId, this.fecha(), hora);

    peticion.subscribe({
      next: () => {
        this.mensaje.set(idReprogramar ? 'Cita reprogramada correctamente.' : 'Cita agendada correctamente.');
        this.citaReprogramar.set(null);
        this.horaSeleccionada.set(null);
        this.cargarHorarios();
        this.cargarHistorial();
      },
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo agendar la cita')),
    });
  }

  cargarHistorial(): void {
    this.api.historial().subscribe({
      next: (citas) => this.historial.set(citas),
      error: (fallo: unknown) => this.error.set(mensajeError(fallo, 'No se pudo cargar el historial')),
    });
  }

  reprogramar(cita: Cita): void {
    this.citaReprogramar.set(cita.id);
    this.detalleAbierto.set(null);
    this.mensaje.set('');
    this.formulario.patchValue({ medicoId: String(cita.medicoId), fecha: cita.fecha });
  }

  alternarDetalle(id: number): void {
    this.detalleAbierto.set(this.detalleAbierto() === id ? null : id);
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
