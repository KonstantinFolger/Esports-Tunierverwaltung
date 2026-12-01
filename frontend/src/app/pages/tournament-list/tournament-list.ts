import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, errorMessage } from '../../core/api.service';
import { STATUS_LABEL, Tournament } from '../../core/models';

@Component({
  selector: 'app-tournament-list',
  imports: [RouterLink, DatePipe, CurrencyPipe],
  templateUrl: './tournament-list.html',
  styleUrl: './tournament-list.css'
})
export class TournamentListPage {
  private readonly api = inject(ApiService);

  protected readonly tournaments = signal<Tournament[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly statusLabel = STATUS_LABEL;

  constructor() {
    this.api.tournaments().subscribe({
      next: list => {
        this.tournaments.set(list);
        this.loading.set(false);
      },
      error: err => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      }
    });
  }
}
