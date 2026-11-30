import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { SesionService } from './servicios/sesion.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
})
export class App {
  readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  salir(): void {
    this.sesion.salir();
    void this.router.navigate(['/acceso']);
  }
}
