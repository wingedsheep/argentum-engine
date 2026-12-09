package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.RestlessApparition
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Restless Apparition (EVE #94) — {W/B}{W/B}{W/B} Creature — Spirit 2/2.
 *
 *   {W/B}{W/B}{W/B}: This creature gets +3/+3 until end of turn.
 *   Persist
 */
class RestlessApparitionScenarioTest : ScenarioTestBase() {

    private val pumpId = RestlessApparition.activatedAbilities.first().id

    init {
        test("the hybrid pump makes it a 5/5") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Restless Apparition")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val apparition = game.findPermanent("Restless Apparition")!!
            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = apparition, abilityId = pumpId)
            ).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(apparition) shouldBe 5
            game.state.projectedState.getToughness(apparition) shouldBe 5
        }

        test("killed, it persists back as a 1/1") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Restless Apparition")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Restless Apparition")!!).error shouldBe null
            game.resolveStack()

            val returned = game.findPermanent("Restless Apparition")
            withClue("persist returns it with a -1/-1 counter") {
                returned shouldNotBe null
                game.state.getEntity(returned!!)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(returned) shouldBe 1
            }
        }
    }
}
