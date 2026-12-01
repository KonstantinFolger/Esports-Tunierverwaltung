import { Component, effect, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService, errorMessage } from '../../core/api.service';
import { MembershipRole, ROLE_LABEL, Tournament } from '../../core/models';

@Component({
  selector: 'app-register-team',
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './register-team.html',
  styleUrl: './register-team.css'
})
export class RegisterTeamPage {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly tournament = signal<Tournament | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly roles: MembershipRole[] = ['CAPTAIN', 'PLAYER', 'SUBSTITUTE'];
  protected readonly roleLabel = ROLE_LABEL;
  protected readonly today = new Date().toISOString().slice(0, 10);

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    tag: ['', [Validators.required, Validators.maxLength(8)]],
    foundedAt: ['', Validators.required],
    players: this.fb.array([this.playerGroup('CAPTAIN'), this.playerGroup('PLAYER')])
  });

  constructor() {
    effect(() => {
      this.api.tournament(Number(this.id())).subscribe({
        next: t => this.tournament.set(t),
        error: err => this.error.set(errorMessage(err))
      });
    });
  }

  protected get players(): FormArray {
    return this.form.controls.players;
  }

  protected addPlayer(): void {
    this.players.push(this.playerGroup('PLAYER'));
  }

  protected removePlayer(index: number): void {
    this.players.removeAt(index);
  }

  protected captainCount(): number {
    return this.players.controls.filter(c => c.value.role === 'CAPTAIN').length;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Bitte alle Pflichtfelder korrekt ausfüllen.');
      return;
    }
    if (this.captainCount() > 1) {
      this.error.set('Ein Team darf höchstens einen Captain haben.');
      return;
    }
    const value = this.form.getRawValue();
    this.busy.set(true);
    this.error.set(null);
    this.api.registerTeam({
      name: value.name!.trim(),
      tag: value.tag!.trim().toUpperCase(),
      foundedAt: value.foundedAt!,
      tournamentId: Number(this.id()),
      players: value.players.map(p => ({ ...p, country: String(p.country).toUpperCase() }))
    }).subscribe({
      next: team => this.router.navigate(['/teams', team.id], { queryParams: { registered: this.id() } }),
      error: err => {
        this.busy.set(false);
        this.error.set(errorMessage(err));
      }
    });
  }

  private playerGroup(role: MembershipRole) {
    return this.fb.nonNullable.group({
      firstName: ['', [Validators.required, Validators.maxLength(80)]],
      lastName: ['', [Validators.required, Validators.maxLength(80)]],
      nickname: ['', [Validators.required, Validators.maxLength(40)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
      country: ['AT', [Validators.required, Validators.minLength(2), Validators.maxLength(2)]],
      birthDate: ['', Validators.required],
      role: [role as MembershipRole, Validators.required]
    });
  }
}
