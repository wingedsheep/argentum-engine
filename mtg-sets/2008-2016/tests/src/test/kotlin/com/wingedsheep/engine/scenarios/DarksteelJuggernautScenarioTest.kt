package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Darksteel Juggernaut (SOM #150, {5}, Artifact Creature — Juggernaut, * / *).
 *
 *   Indestructible
 *   Darksteel Juggernaut's power and toughness are each equal to the number of artifacts you control.
 *   This creature attacks each combat if able.
 */
class DarksteelJuggernautScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Darksteel Juggernaut")
        .withCardOnBattlefield(1, "Ornithopter")
        .withCardOnBattlefield(2, "Ornithopter")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("P/T counts the artifacts you control, itself included; lethal damage doesn't destroy it") {
            val game = board()
            val juggernaut = game.findPermanent("Darksteel Juggernaut")!!
            withClue("itself + your Ornithopter = 2; the opponent's Ornithopter doesn't count") {
                game.state.projectedState.getPower(juggernaut) shouldBe 2
                game.state.projectedState.getToughness(juggernaut) shouldBe 2
            }

            game.castSpell(1, "Lightning Bolt", juggernaut).error shouldBe null
            game.resolveStack()
            withClue("indestructible: 3 damage on a 2-toughness Juggernaut doesn't destroy it") {
                game.isOnBattlefield("Darksteel Juggernaut") shouldBe true
            }
        }

        test("must attack: declaring no attackers is rejected") {
            val game = board()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.execute(DeclareAttackers(game.player1Id, emptyMap())).error shouldNotBe null
            game.declareAttackers(mapOf("Darksteel Juggernaut" to 2)).error shouldBe null
        }
    }
}
