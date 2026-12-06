package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Kalitas, Bloodchief of Ghet (ZEN #99) — {5}{B}{B} Legendary Creature — Vampire Warrior 5/5.
 * "{B}{B}{B}, {T}: Destroy target creature. If that creature dies this way, create a black Vampire
 *  creature token. Its power is equal to that creature's power and its toughness is equal to that
 *  creature's toughness."
 *
 * Proves the token reads the destroyed creature's last-known P/T (a resolved pump included), that
 * it is created under Kalitas's controller, and that a creature which doesn't die (indestructible)
 * yields no token.
 */
class KalitasBloodchiefOfGhetScenarioTest : ScenarioTestBase() {

    init {
        val abilityId = cardRegistry.getCard("Kalitas, Bloodchief of Ghet")!!.script.activatedAbilities[0].id

        test("destroying a pumped creature makes a Vampire with its last-known power and toughness, under your control") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kalitas, Bloodchief of Ghet")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.execute(
                CastSpell(
                    game.player1Id,
                    game.findCardsInHand(1, "Giant Growth").single(),
                    listOf(ChosenTarget.Permanent(giant)),
                )
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 6

            val result = game.execute(
                ActivateAbility(
                    game.player1Id,
                    game.findPermanent("Kalitas, Bloodchief of Ghet")!!,
                    abilityId,
                    targets = listOf(ChosenTarget.Permanent(giant)),
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            val vampire = game.findPermanent("Vampire Token")
            vampire shouldNotBe null
            val projected = game.state.projectedState
            projected.getPower(vampire!!) shouldBe 6
            projected.getToughness(vampire) shouldBe 6
            projected.hasColor(vampire, Color.BLACK) shouldBe true
            projected.getController(vampire) shouldBe game.player1Id
        }

        test("an indestructible creature doesn't die, so no Vampire token") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kalitas, Bloodchief of Ghet")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(2, "Darksteel Myr")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val myr = game.findPermanent("Darksteel Myr")!!
            game.execute(
                ActivateAbility(
                    game.player1Id,
                    game.findPermanent("Kalitas, Bloodchief of Ghet")!!,
                    abilityId,
                    targets = listOf(ChosenTarget.Permanent(myr)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.findPermanent("Darksteel Myr") shouldNotBe null
            game.findPermanent("Vampire Token") shouldBe null
        }
    }
}
