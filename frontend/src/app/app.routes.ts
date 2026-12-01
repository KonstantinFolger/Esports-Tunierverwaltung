import { Routes } from '@angular/router';
import { TournamentListPage } from './pages/tournament-list/tournament-list';
import { TournamentDetailPage } from './pages/tournament-detail/tournament-detail';
import { RegisterTeamPage } from './pages/register-team/register-team';
import { TeamDetailPage } from './pages/team-detail/team-detail';

export const routes: Routes = [
  { path: '', component: TournamentListPage, title: 'Turniere' },
  { path: 'tournaments/:id', component: TournamentDetailPage, title: 'Turnier' },
  { path: 'tournaments/:id/register', component: RegisterTeamPage, title: 'Team anmelden' },
  { path: 'teams/:id', component: TeamDetailPage, title: 'Team' },
  { path: '**', redirectTo: '' }
];
