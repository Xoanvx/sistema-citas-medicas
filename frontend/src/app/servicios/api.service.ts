import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Cita, Disponibilidad, Medico, RespuestaAuth, RespuestaRegistro, Rol } from './modelos';

export interface DatosRegistro {
  nombre: string;
  apellidos?: string;
  dni?: string;
  especialidad?: string;
  colegiatura?: string;
  correo: string;
  contrasena: string;
}

export interface DatosLogin {
  correo: string;
  contrasena: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  registrar(datos: DatosRegistro): Observable<RespuestaRegistro> {
    return this.http.post<RespuestaRegistro>('/api/auth/registro', datos);
  }

  login(datos: DatosLogin): Observable<RespuestaAuth> {
    return this.http.post<RespuestaAuth>('/api/auth/login', datos);
  }

  listarMedicos(): Observable<Medico[]> {
    return this.http.get<Medico[]>('/api/medicos');
  }

  disponibilidad(medicoId: number, fecha: string): Observable<Disponibilidad> {
    return this.http.get<Disponibilidad>('/api/citas/disponibilidad', {
      params: { medicoId: String(medicoId), fecha },
    });
  }

  agendar(medicoId: number, fecha: string, hora: string): Observable<Cita> {
    return this.http.post<Cita>('/api/citas', { medicoId, fecha, hora });
  }

  reprogramar(citaId: number, fecha: string, hora: string): Observable<Cita> {
    return this.http.put<Cita>(`/api/citas/${citaId}/reprogramar`, { fecha, hora });
  }

  citasDelMedico(fecha: string, estado?: string): Observable<Cita[]> {
    const params: Record<string, string> = { fecha };
    if (estado) {
      params['estado'] = estado;
    }
    return this.http.get<Cita[]>('/api/citas/mias', { params });
  }

  historial(): Observable<Cita[]> {
    return this.http.get<Cita[]>('/api/citas/historial');
  }

  cancelar(citaId: number, motivo: string): Observable<void> {
    return this.http.post<void>(`/api/citas/${citaId}/cancelar`, { motivo });
  }

  marcarNoAsistio(citaId: number): Observable<void> {
    return this.http.post<void>(`/api/citas/${citaId}/no-asistio`, {});
  }

  atender(citaId: number, diagnostico: string, tratamiento: string): Observable<Cita> {
    return this.http.post<Cita>(`/api/citas/${citaId}/atender`, { diagnostico, tratamiento });
  }
}
