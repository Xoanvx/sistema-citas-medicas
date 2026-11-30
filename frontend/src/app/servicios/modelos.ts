export type Rol = 'MEDICO' | 'PACIENTE';

export interface Medico {
  id: number;
  nombre: string;
  especialidad: string;
}

export interface Consulta {
  id: number;
  diagnostico: string;
  tratamiento: string | null;
}

export interface Cita {
  id: number;
  fecha: string;
  hora: string;
  estado: 'PROGRAMADA' | 'ATENDIDA' | 'CANCELADA' | 'NO_ASISTIO';
  medicoId: number;
  nombreMedico: string;
  especialidad: string;
  nombrePaciente: string;
  motivoCancelacion: string | null;
  consulta: Consulta | null;
}

export interface Disponibilidad {
  fecha: string;
  horarios: string[];
}

export interface RespuestaAuth {
  token: string;
  nombre: string;
  rol: Rol;
}

export interface RespuestaRegistro {
  id: number;
  nombre: string;
  correo: string;
  rol: Rol;
}
