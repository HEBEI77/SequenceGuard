# SequenceGuard

A Paper plugin that stops RNG prediction attacks on loot and
enchanting. It reseeds the server's random state from `SecureRandom`, i.e.
OS entropy the client cannot observe, so knowing the world seed or
observing past rolls stops predicting future ones.

Targets Paper 26.x (also 1.21.11). Latest and previous major only.

## Why

Minecraft's loot tables use per-table Xoroshiro128++ sequences
(`RandomSequences`) seeded from the world seed, and enchanting offers
come from a per-player 32-bit seed whose hints the client partially
sees. Both are crackable: tools recover the sequence state from
observed drops or brute-force the enchant seed, then predict every
future roll. Known public tools do this: SeedMapper (vault loot
prediction), clientcommands / Earthcomputer's EnchantmentCracker
(enchant seed cracking), SeedCrackerX (world seed).

## What it does

**Enchanting.** On every offer preparation (item or lapis placed,
bookshelves changed) the open view's seed is replaced with a fresh
`SecureRandom` value via Paper's `EnchantmentView#setEnchantmentSeed`.
On menu close the player-level seed is re-randomized too. A cracked
seed predicts nothing after that.

**Loot.** Three layers, because vanilla loot is entirely named
sequences (all 1,447 tables in 26.3 declare `random_sequence`:
fishing, piglin bartering, mob drops, generated chests, vaults):

- Before a block dispenses loot (vaults, trial spawners) the table's
  sequence is reset with a random salt (`/random reset <table> <salt>
  false true`), removing the world seed from its derivation. Zero
  prediction window per dispense.
- Generated chest loot (bastions, end cities, dungeons) is re-rolled
  through a private SecureRandom-seeded source when generated, so a
  cracked world seed cannot predict chest contents even within the
  reseed interval.
- Every sequence in the world is reset on a timer (default 60s):
  one `random reset * <salt> false true` bounds how long any state
  recovered from fishing/bartering/mob-drop observations stays
  valid, since those have no pre-roll event to hook.

All features can be disabled in `config.yml`.

## Notes

- The reseed happens before the loot is generated, so what the server
  shows and what it dispenses are the same. Nothing visible changes
  for a normal player.
- `/random reset` with `includeWorldSeed=false` requires no third-party
  access; it is vanilla command syntax run from the console.
- Performance: one `SecureRandom` draw and one console command per
  ejection, one 32-bit draw per enchant preparation. Negligible.
- Determinism for map/datapack creators who *want* fixed loot is lost
  while the plugin runs; those servers leave `loot.reseed-on-dispense`
  off.

## Building

```bash
gradle jar   # → build/libs/SequenceGuard-<version>.jar
```

GitHub Actions builds on every push; tags publish a release.
