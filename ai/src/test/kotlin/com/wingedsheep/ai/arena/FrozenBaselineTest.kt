package com.wingedsheep.ai.arena

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.mtg.sets.definitions.por.PortalSet
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Guards `AiProfile.LEGACY_V0` against silent drift.
 *
 * `LEGACY_V0` is the permanent reference opponent: every later version quotes its win rate against
 * it, so if a refactor quietly changes how V0 plays, months of numbers stop being comparable and
 * nothing says so. This test plays one fixed game and asserts the action stream hashes to a
 * constant, which is far cheaper and more honest than copying 5,575 LOC into a `frozen/v0/`
 * package that would then rot on its own.
 *
 * **The deck is deliberately all-vanilla.** Four Portal creatures with no abilities and 24
 * Mountains exercise the parts of V0 that matter — the curve, the candidate scoring, the whole
 * `CombatAdvisor` attack/block search — while touching almost none of the engine surface that
 * changes week to week. A hash over a Bloomburrow sealed game would go red every time somebody
 * implemented a card.
 *
 * **If this fails:**
 * - You changed how the AI plays. If that was intentional, it belongs behind a *new* profile,
 *   not inside `LEGACY_V0`. Re-bless [GOLDEN_HASH] only if `LEGACY_V0` genuinely had to move, and
 *   say so in the commit message — the arena numbers in `docs/ai/` were measured against the old
 *   one.
 * - You changed the engine's behaviour for a vanilla creature, a Mountain, or combat damage. Then
 *   re-blessing is correct and uninteresting.
 */
class FrozenBaselineTest : FunSpec({

    test("LEGACY_V0 plays the frozen baseline game exactly as it always has") {
        val registry = CardRegistry().apply {
            register(PortalSet.cards)
            register(PortalSet.basicLands)
        }
        val v0 = ArenaAgents.resolve("v0")

        val outcome = ArenaGameRunner.play(
            registry = registry,
            seat0 = v0, seat1 = v0,
            seat0Deck = FROZEN_DECK, seat1Deck = FROZEN_DECK,
            seed = FROZEN_SEED, pairId = 0, gameIndex = 0,
            maxTurns = 30,
            recordActionStream = true,
            // Preserve the historical action stream before owner ordering became a game rule.
            preserveGraveyardOrder = false,
            // …and from before every player was asked about their opening hand, which here holds
            // no card to use: the question adds two empty answers and no play.
            openingHandQuestionPerCard = true,
        )

        withClue(
            "LEGACY_V0's behaviour moved. Actual hash: ${outcome.actionStreamHash} " +
                "(${outcome.turns} turns, winner seat ${outcome.winnerSeat}, " +
                "life ${outcome.seat0Life}/${outcome.seat1Life}). See this test's KDoc before re-blessing."
        ) {
            outcome.actionStreamHash shouldBe GOLDEN_HASH
        }
    }
}) {
    companion object {
        private const val FROZEN_SEED = 20260727L

        /**
         * Mono-red vanilla: no triggers, no targets, no activated abilities, nothing on the stack
         * but creature spells. Pinned as a literal so a change to the sealed-pool generator or to
         * Portal's card list cannot move the baseline.
         */
        private val FROZEN_DECK = Deck(
            List(24) { "Mountain" } +
                List(4) { "Goblin Bully" } +      // {1}{R} 2/1
                List(4) { "Minotaur Warrior" } +  // {2}{R} 2/3
                List(4) { "Lizard Warrior" } +    // {3}{R} 4/2
                List(4) { "Highland Giant" }      // {2}{R}{R} 3/4
        )

        /**
         * Blessed 2026-07-27 against `AiProfile.LEGACY_V0` as pinned in Phase 1: seat 1 wins on
         * turn 10, life -8 / 16. Re-bless only for the reasons listed in this class's KDoc.
         *
         * Re-blessed 2026-07-28 for the turn-numbering change (`GameState.turnNumber` counts player
         * turns rather than rounds). **`LEGACY_V0` did not move.** The stream's only turn-number
         * carrier is its trailing `END|turns=` record, so the same game now hashes differently while
         * every action in it is identical — verified by re-running both turn-numbering schemes with
         * that record's turn count elided: both produced `8ae37a73f24d4e42`. The game itself is
         * unchanged down to the outcome: seat 1 still wins at life -8 / 16, on what is now turn 20.
         *
         * Re-blessed 2026-08-08 for the splice keyword adding `CastSpell.splicedCardIds`.
         * **`LEGACY_V0` did not move.** `TableGameRunner` records each action as its data-class
         * `toString()`, so a new `CastSpell` field appears in every recorded action — as
         * `splicedCardIds=[]` — even though no Portal card has splice and the list is empty all game.
         * Verified the same way as the 2026-07-28 entry: with `", splicedCardIds=[]"` stripped from
         * the recorded action text, this branch reproduces the previous golden `d7d1bf75e6eb1a33`
         * exactly, so the stream is identical apart from that insertion. The outcome is untouched:
         * seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-08-24 for modal double-faced lands adding `PlayLand.asBackFace`.
         * **`LEGACY_V0` did not move.** Every recorded land play now carries `asBackFace=false` —
         * the Pathway cycle is the only user of the flag and the frozen deck is 24 Mountains and
         * four vanilla Portal creatures, so it is false on every action all game. Verified the same
         * way as the two entries above: with `", asBackFace=false"` stripped from the recorded
         * action text, this branch reproduces the previous golden `6ff9ded1403d59ac` exactly. The
         * outcome is untouched: seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Note for whoever hits this next: hashing `GameAction.toString()` means *any* new field on
         * a cast/action data class moves this hash without the AI having changed. Check the outcome
         * line in the failure clue first — if turns/winner/life match the values above, you are
         * almost certainly in this benign case rather than a real behavioural drift.
         *
         * Re-blessed 2026-09-24 for Chorus of the Conclave adding `CastSpell.additionalManaForCounters`.
         * **`LEGACY_V0` did not move.** Every recorded cast now carries `additionalManaForCounters=0`;
         * with `", additionalManaForCounters=0"` stripped from the recorded action text, this branch
         * reproduces the previous golden `47e993c61a57ebbd` exactly. Seat 1 still wins on turn 20 at
         * life -8 / 16.
         *
         * Re-blessed 2026-09-28 for deck IDs minted in a seeded shuffled order. **`LEGACY_V0` did not
         * move.** Recorded actions name cards by entity ID, and the same seed now hands each deck its
         * IDs in a different order. With `shuffledDeckIds = false` in the runner's `GameConfig`, this
         * branch reproduces the previous golden `c0db41664c50719f` exactly. Seat 1 still wins on turn
         * 20 at life -8 / 16.
         *
         * Re-blessed 2026-09-29 for named additional-cost branches adding
         * `CastSpell.additionalCostChoices`. **`LEGACY_V0` did not move.** With
         * `", additionalCostChoices={}"` stripped from the recorded action text, this branch
         * reproduces the previous golden `6193d6504283455a` exactly. Seat 1 still wins on turn
         * 20 at life -8 / 16.
         *
         * Re-blessed 2026-09-30 for replicate adding `CastSpell.declaredCostTimes`. **`LEGACY_V0` did
         * not move.** With `", declaredCostTimes=1"` stripped from the recorded action text, this
         * branch reproduces the previous golden `d8f35146e25ee2b1` exactly. Seat 1 still wins on turn
         * 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-02 for prototype adding `CastSpell.castPrototyped`. **`LEGACY_V0` did
         * not move.** With `", castPrototyped=false"` stripped from the recorded action text, this
         * branch reproduces the previous golden `b1efc4d47dce9a1c` exactly. Seat 1 still wins on turn
         * 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-02 for linked kicker costs adding `CastSpell.declaredCostIndices`.
         * **`LEGACY_V0` did not move.** With `", declaredCostIndices=[]"` stripped from the recorded
         * action text, this branch reproduces the previous golden `5abfc5a4162d88b6` exactly. Seat 1
         * still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-06 for target-group binding adding `CastSpell.targetGroupCounts`.
         * **`LEGACY_V0` did not move.** With `", targetGroupCounts=null"` stripped from the recorded
         * action text, this branch reproduces the previous golden `e42743d277e9ae6d` exactly. Seat 1
         * still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-08 for the declare attackers step no longer being skipped when the
         * active player has no creature able to attack (#2704; CR 508.8 skips only blockers and
         * damage). An engine change, not a V0 one: those turns now hold the step's priority window
         * (CR 508.2), so the stream gains a pass from each player there. With a vanilla deck and
         * nothing castable at instant speed, a pass is the only legal action in that window. Seat 1
         * still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-09 for optional life-funded cost reductions adding
         * `CastSpell.optionalCostPayments`. **`LEGACY_V0` did not move.** With
         * `", optionalCostPayments=[]"` stripped from the recorded action text, this branch
         * reproduces the previous golden `bc675a46de11e5b2` exactly. Seat 1 still wins on turn
         * 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-13 for fuse adding `CastSpell.castFused`, which only changes the
         * recorded action text. **`LEGACY_V0` did not move.** Seat 1 still wins on turn 20 at
         * life -8 / 16.
         *
         * Re-blessed 2026-10-13 for selected escape costs adding `CastSpell.escapeAbility`.
         * **`LEGACY_V0` did not move.** With `", escapeAbility=null"` stripped from the recorded
         * action text, this branch reproduces the previous golden `d5d18cc7f6eb856b` exactly.
         * Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-19 for games with skipped mulligans beginning their first turn the way
         * a kept game does (#3446): the runner now starts at turn 1's upkeep, since no player
         * receives priority in the untap step (CR 502.4). An engine change, not a V0 one: the stream
         * loses the two passes it used to open with in that step, where a pass was the only legal
         * action. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-10-27 for beam me up adding `CastSpell.beamMeUpSource`, which only changes
         * the recorded action text. **`LEGACY_V0` did not move.** With `", beamMeUpSource=null"`
         * stripped from the recorded action text, this branch reproduces the previous golden
         * `1f2cad605b93ae18` exactly. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-14 for cast-this-way riders adding `CastSpell.topLibraryCastRider`.
         * **`LEGACY_V0` did not move.** With `", topLibraryCastRider=null"` stripped from the
         * recorded action text, this branch reproduces the previous golden `94e1186d5a2372f8`
         * exactly. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-16 for resolution-time casts announcing an either/or additional cost
         * adding `CastSpell.costLeg` and `CastSpell.askCostLeg`. **`LEGACY_V0` did not move.** With
         * `", costLeg=null, askCostLeg=false"` stripped from the recorded action text, this branch
         * reproduces the previous golden `b5383a6dae1475c8` exactly. Seat 1 still wins on turn 20
         * at life -8 / 16.
         *
         * Re-blessed 2026-12-22 for flash with a delayed sacrifice adding `CastSpell.useFlashSacrifice`.
         * **`LEGACY_V0` did not move.** With `", useFlashSacrifice=null"` stripped from the recorded
         * action text, this branch reproduces the previous golden `07be5628f897f558` exactly. Seat 1
         * still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-23 for Alliances' split mana payments and opponent-chosen modes.
         * Removing only `", declaredSecondCostTimes=0"` and `", modeChooserId=null"` from recorded
         * casts reproduced `fbdeea9215ae7fa4` exactly. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-23 for a spell's targets "of an opponent's choice" adding
         * `CastSpell.opponentTargetChooserId`. **`LEGACY_V0` did not move.** With
         * `", opponentTargetChooserId=null"` stripped from the recorded action text, this branch
         * reproduces the previous golden `6015e5ad7fa5247a` exactly. Seat 1 still wins on turn 20
         * at life -8 / 16.
         *
         * Re-blessed 2026-12-23 because the engine's combat moved: once blockers are declared the
         * active player gets priority first (CR 509.2), so the two passes of every declare
         * blockers step swap. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-24 for choosing between granted alternative costs adding
         * `CastSpell.alternativeCostSource`. **`LEGACY_V0` did not move.** With
         * `", alternativeCostSource=null"` stripped from the recorded action text, this branch
         * reproduces the previous golden `960509d9af202f90` exactly. Seat 1 still wins on turn 20
         * at life -8 / 16.
         *
         * Re-blessed 2026-12-24 for a second foretell price adding CastSpell.useOtherFixedCost.
         * Removing only the 14 occurrences of ", useOtherFixedCost=false" reproduces the
         * upstream hash d131a15f3535d0b5. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-25 for the selected flashback and harmonize costs on CastSpell.
         * All 14 casts recorded ", flashbackAbility=null, harmonizeAbility=null". Removing that
         * pair alone reproduced d22304c425ac1700. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-26 for the creature type announced while casting a spell.
         * Removing only the 14 occurrences of ", chosenCreatureType=null" reproduces
         * f9286c46cc22b71b. Seat 1 still wins on turn 20 at life -8 / 16.
         *
         * Re-blessed 2026-12-27 for sticker kicker on CastSpell. Removing only the 14
         * occurrences of ", stickerKicks=0" reproduces b0da1e5f584dacc8. Seat 1 still
         * wins on turn 20 at life -8 / 16.
         */
        private const val GOLDEN_HASH = "a95989d8291b3507"
    }
}
