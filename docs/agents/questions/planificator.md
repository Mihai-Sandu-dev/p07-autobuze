# Open questions — criterii și transfer

## Q-005 · După ce criterii alege planificatorul și cum definim un transfer?
- **Status:** answered 2026-11-19
- **Blocks:** planificatorul: criteriul (sosire cea mai devreme? cel mai puțin mers pe jos?), timpul minim de transfer, transfer doar în aceeași stație sau și între stații apropiate (la ce distanță)
- **Who answers:** utilizatorul, la interviu și la /plan
- **Answer:** Transfer la maxim 150 m în linie dreaptă; timp minim 2 min + mersul pe jos la 1,2 m/s. Planificatorul arată primele 3 itinerarii, după sosire.
- **Recorded as:** D-012, D-013

## Q-026 · Două stații cu același nume (la peste 150 m): cum le alege planificatorul după nume?
- **Status:** open
- **Blocks:** doar câmpurile cu nume de pe `/planificator` (D-065). D-031 permite două stații cu același nume la peste 150 m; câmpurile text nu le pot deosebi. Acum `StationDirectory.byName` ia prima, după `stop_id`. Pe feed-ul real nu se întâmplă: cele 512 rânduri din `stops.txt` au nume diferite (DATA.md). JSON-ul (C-004) nu e atins: lucrează cu `stop_id`.
- **Who answers:** autorul
- **Evidence:** build-ul punctului 12, 2026-11-29 (`StationDirectoryIT` are un al doilea „Turnișor” la ~2 km, inserat de test)
