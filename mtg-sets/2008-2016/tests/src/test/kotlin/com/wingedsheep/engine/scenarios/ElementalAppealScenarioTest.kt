package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Elemental Appeal (ZEN #123) — {R}{R}{R}{R} Sorcery, Kicker {5}.
 * "Create a 7/1 red Elemental creature token with trample and haste. Exile it at the beginning of
 * the next end step. If this spell was kicked, that creature gets +7/+0 until end of turn."
 */
class ElementalAppealScenarioTest : ScenarioTestBase() {
    init {
        test("unkicked: a 7/1 trample haste Elemental that is exiled at the next end step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Elemental Appeal")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Elemental Appeal").error shouldBe null
            game.resolveStack()

            val token = game.findPermanent("Elemental Token").shouldNotBeNull()
            val projected = game.state.projectedState
            projected.getPower(token) shouldBe 7
            projected.getToughness(token) shouldBe 1
            projected.hasKeyword(token, Keyword.TRAMPLE) shouldBe true
            projected.hasKeyword(token, Keyword.HASTE) shouldBe true

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanent("Elemental Token") shouldBe null
        }

        test("kicked: the token gets +7/+0 until end of turn") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Elemental Appeal")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 9)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val card = game.findCardsInHand(1, "Elemental Appeal").single()
            game.execute(CastSpell(game.player1Id, card, declaredCostSlot = ChoiceSlot.KICKED)).error shouldBe null
            game.resolveStack()

            val token = game.findPermanent("Elemental Token").shouldNotBeNull()
            val projected = game.state.projectedState
            projected.getPower(token) shouldBe 14
            projected.getToughness(token) shouldBe 1
            // Only the created token is pumped.
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.findPermanent("Elemental Token") shouldBe null
        }
    }
}
