package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Cast Through Time (ROE #55) — {4}{U}{U}{U} Enchantment.
 *
 * "Instant and sorcery spells you control have rebound."
 *
 * The grant is a static ability read as the spell resolves: a spell cast from hand is exiled and
 * recast for free at its controller's next upkeep; the free recast (cast from exile) doesn't
 * rebound again; a spell whose controller lost Cast Through Time before it resolved goes to the
 * graveyard; an opponent's spells don't get rebound.
 */
class CastThroughTimeScenarioTest : ScenarioTestBase() {

    init {
        context("Cast Through Time") {

            test("a sorcery cast from hand rebounds, is recast free at the next upkeep, then goes to the graveyard") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Cast Through Time")
                    .withCardInHand(1, "Divination")
                    .withLandsOnBattlefield(1, "Island", 3)
                    .apply { repeat(10) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Island") } }
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Divination").error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()

                withClue("Divination drew two cards") { game.handSize(1) shouldBe 2 }
                withClue("rebound exiled it instead of putting it in the graveyard") {
                    game.isInExile(1, "Divination") shouldBe true
                    game.isInGraveyard(1, "Divination") shouldBe false
                    game.state.delayedTriggers.size shouldBe 1
                }

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)               // Bob's upkeep
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)  // Bob's main
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)               // Alice's upkeep
                var guard = 0
                while (game.getPendingDecision() !is YesNoDecision && guard++ < 10) game.resolveStack()
                val yesNo = game.getPendingDecision() as YesNoDecision
                game.submitDecision(YesNoResponse(yesNo.id, true)).error shouldBe null
                game.resolveStack()

                withClue("the free recast drew two more (draw step not reached yet)") { game.handSize(1) shouldBe 4 }
                withClue("cast from exile, the recast doesn't rebound again") {
                    game.isInGraveyard(1, "Divination") shouldBe true
                    game.isInExile(1, "Divination") shouldBe false
                }
            }

            test("a spell whose controller lost Cast Through Time before it resolved goes to the graveyard") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Cast Through Time")
                    .withCardInHand(1, "Lightning Bolt")
                    .withCardInHand(1, "Disenchant")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                // Holding priority, destroy Cast Through Time on top of the Bolt.
                game.castSpell(1, "Disenchant", game.findPermanent("Cast Through Time")!!).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()

                game.findPermanent("Cast Through Time") shouldBe null
                game.getLifeTotal(2) shouldBe 17
                withClue("Disenchant destroyed Cast Through Time mid-resolution, so it had no rebound left to leave by") {
                    game.isInGraveyard(1, "Disenchant") shouldBe true
                    game.isInExile(1, "Disenchant") shouldBe false
                }
                withClue("the Bolt no longer had rebound as it resolved") {
                    game.isInGraveyard(1, "Lightning Bolt") shouldBe true
                    game.isInExile(1, "Lightning Bolt") shouldBe false
                }
            }

            test("an opponent's instant doesn't get rebound") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Cast Through Time")
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 17
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
                game.isInExile(2, "Lightning Bolt") shouldBe false
            }
        }
    }
}
