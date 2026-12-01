import { Component, effect, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, errorMessage } from '../../core/api.service';
import { ROLE_LABEL, TeamDetail } from '../../core/models';

@Component({
  selector: 'app-team-detail',
  imports: [RouterLink, DatePipe],
  templateUrl: './team-detail.html'
})
export class TeamDetailPage {
  private readonly api = inject(ApiService);

  readonly id = input.required<string>();
  /** Set after a successful registration (query parameter). */
  readonly registered = input<string>();

  protected readonly team = signal<TeamDetail | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly roleLabel = ROLE_LABEL;

  constructor() {
    effect(() => {
      this.api.team(Number(this.id())).subscribe({
        next: t => this.team.set(t),
        error: err => this.error.set(errorMessage(err))
      });
    });
  }
}
