import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PacienteRegistro } from './paciente-registro/paciente-registro';
import { PacienteEditar } from './paciente-editar/paciente-editar';
import { PacienteBuscar } from './paciente-buscar/paciente-buscar';
import { CitaAgendar } from './cita-agendar/cita-agendar';
import { CitaReprogramar } from './cita-reprogramar/cita-reprogramar';
import { CitaFiltro } from './cita-filtro/cita-filtro';

@Component({
  selector: 'app-root',
  imports: [
    RouterOutlet,
    PacienteRegistro,
    PacienteEditar,
    PacienteBuscar,
    CitaAgendar,
    CitaReprogramar,
    CitaFiltro,
  ],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('Sistema de Citas Médicas');
}
