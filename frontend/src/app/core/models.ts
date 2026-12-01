export type TournamentStatus = 'PLANNED' | 'RUNNING' | 'FINISHED';
export type MembershipRole = 'CAPTAIN' | 'PLAYER' | 'SUBSTITUTE';
export type MatchType = 'GROUP' | 'PLAYOFF';
export type MatchStatus = 'SCHEDULED' | 'FINISHED';

export interface Venue {
  id: number;
  name: string;
  city: string;
  capacity: number;
}

export interface Tournament {
  id: number;
  name: string;
  startDate: string;
  endDate: string;
  prizePool: number;
  status: TournamentStatus;
  venue: Venue | null;
  registeredTeams: number;
}

export interface Team {
  id: number;
  name: string;
  tag: string;
}

export interface TeamMember {
  playerId: number;
  firstName: string;
  lastName: string;
  nickname: string;
  country: string;
  role: MembershipRole;
  joinedAt: string;
}

export interface TeamDetail extends Team {
  foundedAt: string;
  members: TeamMember[];
}

export interface Match {
  id: number;
  tournamentId: number;
  type: MatchType;
  homeTeam: Team;
  awayTeam: Team;
  scheduledAt: string;
  status: MatchStatus;
  homeScore: number | null;
  awayScore: number | null;
  groupName: string | null;
  playoffRound: number | null;
  bestOf: number | null;
}

export interface StandingRow {
  teamId: number;
  teamName: string;
  tag: string;
  played: number;
  wins: number;
  draws: number;
  losses: number;
  scoreFor: number;
  scoreAgainst: number;
  points: number;
}

export interface GroupStanding {
  groupName: string;
  rows: StandingRow[];
}

export interface RegisterTeamRequest {
  name: string;
  tag: string;
  tournamentId: number;
  foundedAt: string;
  players: {
    firstName: string;
    lastName: string;
    email: string;
    nickname: string;
    country: string;
    birthDate: string;
    role: MembershipRole;
  }[];
}

export interface ScheduleMatchRequest {
  tournamentId: number;
  homeTeamId: number;
  awayTeamId: number;
  scheduledAt: string;
  type: MatchType;
  groupName?: string | null;
  playoffRound?: number | null;
  bestOf?: number | null;
}

export interface ErrorResponse {
  field: string;
  message: string;
}

export const STATUS_LABEL: Record<TournamentStatus | MatchStatus, string> = {
  PLANNED: 'Geplant',
  RUNNING: 'Läuft',
  FINISHED: 'Beendet',
  SCHEDULED: 'Angesetzt'
};

export const ROLE_LABEL: Record<MembershipRole, string> = {
  CAPTAIN: 'Captain',
  PLAYER: 'Spieler',
  SUBSTITUTE: 'Ersatz'
};
