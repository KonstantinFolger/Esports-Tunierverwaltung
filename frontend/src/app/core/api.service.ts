import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ErrorResponse,
  GroupStanding,
  Match,
  RegisterTeamRequest,
  ScheduleMatchRequest,
  Team,
  TeamDetail,
  Tournament
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  tournaments(): Observable<Tournament[]> {
    return this.http.get<Tournament[]>('/api/tournaments');
  }

  tournament(id: number): Observable<Tournament> {
    return this.http.get<Tournament>(`/api/tournaments/${id}`);
  }

  tournamentTeams(id: number): Observable<Team[]> {
    return this.http.get<Team[]>(`/api/tournaments/${id}/teams`);
  }

  tournamentMatches(id: number): Observable<Match[]> {
    return this.http.get<Match[]>(`/api/tournaments/${id}/matches`);
  }

  standings(id: number): Observable<GroupStanding[]> {
    return this.http.get<GroupStanding[]>(`/api/tournaments/${id}/standings`);
  }

  team(id: number): Observable<TeamDetail> {
    return this.http.get<TeamDetail>(`/api/teams/${id}`);
  }

  registerTeam(request: RegisterTeamRequest): Observable<Team> {
    return this.http.post<Team>('/api/use-cases/register-team', request);
  }

  scheduleMatch(request: ScheduleMatchRequest): Observable<Match> {
    return this.http.post<Match>('/api/use-cases/schedule-match', request);
  }

  recordResult(matchId: number, team1Score: number, team2Score: number): Observable<Match> {
    return this.http.post<Match>('/api/use-cases/record-result', { matchId, team1Score, team2Score });
  }
}

/** Turns an HTTP error into a readable message, using the backend's ErrorResponse when present. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ErrorResponse> | null;
    if (body?.message) {
      return body.field ? `${body.message} (${body.field})` : body.message;
    }
    if (error.status === 0) {
      return 'Backend nicht erreichbar. Läuft ./mvnw quarkus:dev?';
    }
    return `Fehler ${error.status}: ${error.statusText}`;
  }
  return 'Unbekannter Fehler';
}
