insert into esports.venue (name, city, capacity) values ('Design Center Linz', 'Linz', 2500);
insert into esports.venue (name, city, capacity) values ('Wiener Stadthalle', 'Wien', 16000);
insert into esports.venue (name, city, capacity) values ('Messe Graz', 'Graz', 4000);

insert into esports.tournament (name, start_date, end_date, prize_pool, status, venue_id)
values ('Austrian Winter Cup 2026', '2026-12-12', '2026-12-14', 15000.00, 'PLANNED',
        (select id from esports.venue where name = 'Design Center Linz'));
insert into esports.tournament (name, start_date, end_date, prize_pool, status, venue_id)
values ('Vienna Masters 2026', '2026-11-28', '2026-12-06', 50000.00, 'RUNNING',
        (select id from esports.venue where name = 'Wiener Stadthalle'));
insert into esports.tournament (name, start_date, end_date, prize_pool, status, venue_id)
values ('Styrian Open 2026', '2026-09-05', '2026-09-07', 8000.00, 'FINISHED',
        (select id from esports.venue where name = 'Messe Graz'));
insert into esports.tournament (name, start_date, end_date, prize_pool, status, venue_id)
values ('Online Spring Series 2027', '2027-03-01', '2027-03-21', 3000.00, 'PLANNED', null);

insert into esports.team (name, tag, founded_at) values ('Linz Lynx', 'LNX', '2019-04-01');
insert into esports.team (name, tag, founded_at) values ('Danube Dragons', 'DDR', '2020-09-15');
insert into esports.team (name, tag, founded_at) values ('Alpine Wolves', 'ALW', '2018-01-20');
insert into esports.team (name, tag, founded_at) values ('Graz Gladiators', 'GRZ', '2021-06-10');

insert into esports.tournament_registration (tournament_id, team_id, registered_at, seed)
select t.id, tm.id, '2026-11-01 10:00:00', null
from esports.tournament t, esports.team tm
where t.name = 'Vienna Masters 2026';
insert into esports.tournament_registration (tournament_id, team_id, registered_at, seed)
select t.id, tm.id, '2026-11-20 12:00:00', null
from esports.tournament t, esports.team tm
where t.name = 'Austrian Winter Cup 2026' and tm.tag in ('LNX', 'ALW');
insert into esports.tournament_registration (tournament_id, team_id, registered_at, seed)
select t.id, tm.id, '2026-08-01 09:00:00', null
from esports.tournament t, esports.team tm
where t.name = 'Styrian Open 2026' and tm.tag in ('GRZ', 'DDR', 'ALW');

insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-11-28 14:00:00', 'FINISHED', 2, 1, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Vienna Masters 2026' and h.tag = 'LNX' and a.tag = 'DDR';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-11-28 17:00:00', 'FINISHED', 1, 1, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Vienna Masters 2026' and h.tag = 'ALW' and a.tag = 'GRZ';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-11-29 14:00:00', 'FINISHED', 0, 2, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Vienna Masters 2026' and h.tag = 'LNX' and a.tag = 'ALW';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-12-03 17:00:00', 'SCHEDULED', null, null, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Vienna Masters 2026' and h.tag = 'DDR' and a.tag = 'GRZ';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'PLAYOFF', t.id, h.id, a.id, '2026-12-05 19:00:00', 'SCHEDULED', null, null, null, 1, 3
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Vienna Masters 2026' and h.tag = 'ALW' and a.tag = 'LNX';

insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-09-05 14:00:00', 'FINISHED', 2, 0, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Styrian Open 2026' and h.tag = 'GRZ' and a.tag = 'DDR';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-09-05 17:00:00', 'FINISHED', 1, 1, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Styrian Open 2026' and h.tag = 'DDR' and a.tag = 'ALW';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'GROUP', t.id, h.id, a.id, '2026-09-06 14:00:00', 'FINISHED', 0, 1, 'A', null, null
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Styrian Open 2026' and h.tag = 'ALW' and a.tag = 'GRZ';
insert into esports.tournament_match (match_type, tournament_id, team1_id, team2_id, scheduled_at, status, team1_score, team2_score, group_name, playoff_round, best_of)
select 'PLAYOFF', t.id, h.id, a.id, '2026-09-07 18:00:00', 'FINISHED', 2, 1, null, 1, 3
from esports.tournament t, esports.team h, esports.team a
where t.name = 'Styrian Open 2026' and h.tag = 'GRZ' and a.tag = 'ALW';
