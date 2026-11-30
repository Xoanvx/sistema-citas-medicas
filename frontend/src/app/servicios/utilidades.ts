export function fechaISO(fecha: Date): string {
  const anio = fecha.getFullYear();
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${anio}-${mes}-${dia}`;
}

export function hoyISO(): string {
  return fechaISO(new Date());
}

export function finMesISO(): string {
  const ahora = new Date();
  return fechaISO(new Date(ahora.getFullYear(), ahora.getMonth() + 1, 0));
}

export function formatearHora(hora: string): string {
  const partes = hora.split(':');
  const horas = Number(partes[0]);
  const minutos = partes[1] ?? '00';
  const sufijo = horas >= 12 ? 'pm' : 'am';
  const hora12 = horas % 12 === 0 ? 12 : horas % 12;
  return `${hora12}:${minutos} ${sufijo}`;
}

export function etiquetaEstado(estado: string): string {
  return estado === 'NO_ASISTIO' ? 'No asistió' : estado.charAt(0) + estado.slice(1).toLowerCase();
}

export function claseEstado(estado: string): string {
  if (estado === 'ATENDIDA') return 'bg-success';
  if (estado === 'CANCELADA') return 'bg-secondary';
  if (estado === 'NO_ASISTIO') return 'bg-danger';
  return 'bg-primary';
}

export function mensajeError(error: unknown, porDefecto: string): string {
  const posible = error as { error?: { mensaje?: string } };
  return posible?.error?.mensaje ?? porDefecto;
}
