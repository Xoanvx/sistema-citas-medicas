import { ChangeDetectorRef, Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-cita-agendar',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './cita-agendar.html',
  styleUrl: './cita-agendar.css',
})
export class CitaAgendar {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  private cdr = inject(ChangeDetectorRef);
  private apiUrl = 'http://localhost:8080/api/citas';

  mensaje = signal('');
  error = signal('');

  citaForm: FormGroup = this.fb.group({
    fecha: ['', [Validators.required]],
    hora: ['', [Validators.required]],
    medicoId: ['', [Validators.required]],
    pacienteId: [null, [Validators.required, Validators.min(1)]],
  });

  onSubmit(): void {
    if (this.citaForm.invalid) {
      this.citaForm.markAllAsTouched();
      return;
    }

    this.mensaje.set('');
    this.error.set('');

    const { fecha, hora, medicoId, pacienteId } = this.citaForm.value;
    const payload = {
      fecha,
      hora,
      medicoId: Number(medicoId),
      pacienteId: Number(pacienteId),
    };

    this.http.post(this.apiUrl, payload).subscribe({
      next: () => {
        this.mensaje.set('Cita médica agendada correctamente.');
        this.citaForm.reset({
          fecha: '',
          hora: '',
          medicoId: '',
          pacienteId: null,
        });
        this.cdr.markForCheck();
      },
      error: () => {
        this.error.set('No se pudo agendar la cita médica.');
        this.cdr.markForCheck();
      },
    });
  }
}
