package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.SutureSpirit
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Suture Spirit (EVE #16) — {1}{W} Creature — Spirit 1/1.
 *
 *   Flying
 *   {W/B}{W/B}{W/B}: Regenerate target creature.
 *
 * The shield goes on another creature: a regenerated Grizzly Bears survives a Lightning Bolt, tapped.
 */
class SutureSpiritScenarioTest : ScenarioTestBase() {

    private val regenId = SutureSpirit.activatedAbilities.first().id

    init {
        test("regenerates another creature through lethal damage") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Suture Spirit")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val spirit = game.findPermanent("Suture Spirit")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = spirit,
                    abilityId = regenId,
                    targets = listOf(ChosenTarget.Permanent(bears))
                )
            ).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()

            withClue("the regeneration shield keeps the Bears on the battlefield, tapped") {
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            }
        }
    }
}
