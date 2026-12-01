# Rejected — p07-autobuze

<!-- graffino-agentic:begin v1 -->
> Proposals and backfill findings the user rejected, with the reason. **Do not
> re-propose an item from this list** unless there is new evidence; then say what
> changed. Newest first.
<!-- graffino-agentic:end -->


## 2026-12-01 · QW14 din UX-REVIEW.md: rândurile din „Trebuiau să treacă” la `--text-sm` (amendarea D-073)
- **Proposed:** în D-073, rândurile zonei „Trebuiau să treacă” la `--text-sm` în loc de `--text-md`.
- **Rejected by:** autor, 2026-12-01
- **Reason:** câștigul măsurat e de 16 px la 360 × 780, iar prima plecare rămâne oricum sub primul ecran; nu merită
  amendarea D-073 azi. Soluția reală e reorganizarea primului ecran din stație (UX-REVIEW.md, P1), după susținere.

## 2026-12-01 · Dedublarea curselor identice la import (alternativa la D-079)
- **Proposed:** la import, o cursă identică cu alta (aceeași rută, serviciu, sens, capăt, formă și aceleași
  stop_times) nu se mai importă; rămâne trip_id-ul mai mic.
- **Rejected by:** autor, 2026-12-01
- **Reason:** cere re-import pe live în ziua predării și schimbă cifrele din DATA.md. S-a ales dedublarea la afișare (D-079).
