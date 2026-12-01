import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { CurrencyPipe, DatePipe, NgTemplateOutlet } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../../core/api.service';
import { GroupStanding, Match, MatchType, STATUS_LABEL, Team, Tournament } from '../../core/models';

@Component({
  selector: 'app-tournament-detail',
  imports: [RouterLink, DatePipe, CurrencyPipe, ReactiveFormsModule, NgTemplateOutlet],
  templateUrl: './tournament-detail.html',
  styleUrl: './tournament-detail.css'
})
export class TournamentDetailPage {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);

  /** Route parameter :id (component input binding). */
  readonly id = input.required<string>();

  protected readonly tournament = signal<Tournament | null>(null);
  protected readonly teams = signal<Team[]>([]);
  protected readonly matches = signal<Match[]>([]);
  protected readonly standings = signal<GroupStanding[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly success = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly statusLabel = STATUS_LABEL;

  protected readonly groupMatches = computed(() => this.matches().filter(m => m.type === 'GROUP'));
  protected readonly playoffMatches = computed(() => this.matches().filter(m => m.type === 'PLAYOFF'));
  protected readonly canRegister = computed(() => this.tournament()?.status === 'PLANNED');
  protected readonly canEdit = computed(() => {
    const status = this.tournament()?.status;
    return status === 'PLANNED' || status === 'RUNNING';
  });

  /** Score inputs for scheduled matches, keyed by match id. */
  protected readonly scores = new Map<number, { home: number | null; away: number | null }>();

  protected readonly scheduleForm = this.fb.group({
    homeTeamId: [null as number | null, Validators.required],
    awayTeamId: [null as number | null, Validators.required],
    scheduledAt: ['', Validators.required],
    type: ['GROUP' as MatchType, Validators.required],
    groupName: ['A'],
    playoffRound: [1],
    bestOf: [3]
  });

  constructor() {
    effect(() => this.load(Number(this.id())));
  }

  protected load(id: number): void {
    forkJoin({
      tournament: this.api.tournament(id),
      teams: this.api.tournamentTeams(id),
      matches: this.api.tournamentMatches(id),
      standings: this.api.standings(id)
    }).subscribe({
      next: data => {
        this.tournament.set(data.tournament);
        this.teams.set(data.teams);
        this.matches.set(data.matches);
        this.standings.set(data.standings);
        this.scores.clear();
        for (const m of data.matches) {
          this.scores.set(m.id, { home: null, away: null });
        }
        if (!this.scheduleForm.value.scheduledAt) {
          this.scheduleForm.patchValue({ scheduledAt: `${data.tournament.startDate}T18:00` });
        }
      },
      error: err => this.error.set(errorMessage(err))
    });
  }

  protected scoreFor(matchId: number) {
    return this.scores.get(matchId)!;
  }

  protected setScore(matchId: number, side: 'home' | 'away', value: string): void {
    const entry = this.scoreFor(matchId);
    entry[side] = value === '' ? null : Number(value);
  }

  protected saveResult(match: Match): void {
    const entry = this.scoreFor(match.id);
    if (entry.home === null || entry.away === null) {
      this.error.set('Bitte beide Ergebnisse eintragen.');
      return;
    }
    this.run(this.api.recordResult(match.id, entry.home, entry.away),
      `Ergebnis ${match.homeTeam.tag} ${entry.home}:${entry.away} ${match.awayTeam.tag} gespeichert.`);
  }

  protected schedule(): void {
    if (this.scheduleForm.invalid) {
      this.scheduleForm.markAllAsTouched();
      return;
    }
    const value = this.scheduleForm.getRawValue();
    const isGroup = value.type === 'GROUP';
    this.run(this.api.scheduleMatch({
      tournamentId: Number(this.id()),
      homeTeamId: Number(value.homeTeamId),
      awayTeamId: Number(value.awayTeamId),
      scheduledAt: value.scheduledAt!.length === 16 ? `${value.scheduledAt}:00` : value.scheduledAt!,
      type: value.type!,
      groupName: isGroup ? value.groupName : null,
      playoffRound: isGroup ? null : Number(value.playoffRound),
      bestOf: isGroup ? null : Number(value.bestOf)
    }), 'Match angesetzt.');
  }

  private run(request: ReturnType<ApiService['recordResult']>, message: string): void {
    this.busy.set(true);
    this.error.set(null);
    this.success.set(null);
    request.subscribe({
      next: () => {
        this.busy.set(false);
        this.success.set(message);
        this.load(Number(this.id()));
      },
      error: err => {
        this.busy.set(false);
        this.error.set(errorMessage(err));
      }
    });
  }
}
