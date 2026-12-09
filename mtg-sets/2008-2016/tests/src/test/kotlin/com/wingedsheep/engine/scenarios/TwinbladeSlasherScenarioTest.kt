package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.TwinbladeSlasher
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Twinblade Slasher (EVE #79) — {G} Creature — Elf Warrior 1/1.
 *
 *   Wither
 *   {1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn.
 */
class TwinbladeSlasherScenarioTest : ScenarioTestBase() {

    private val pumpId = TwinbladeSlasher.activatedAbilities.first().id

    init {
        test("the pump makes it a 3/3, and only once each turn") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Twinblade Slasher")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val slasher = game.findPermanent("Twinblade Slasher")!!
            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = slasher, abilityId = pumpId)
            ).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(slasher) shouldBe 3
            game.state.projectedState.getToughness(slasher) shouldBe 3

            withClue("a second activation this turn is refused") {
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = slasher, abilityId = pumpId)
                ).error shouldNotBe null
            }
        }

        test("wither: its combat damage to a blocker is a -1/-1 counter") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Twinblade Slasher")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val courser = game.findPermanent("Centaur Courser")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Twinblade Slasher" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Centaur Courser" to listOf("Twinblade Slasher"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()

            withClue("the Courser has one -1/-1 counter and is a 2/2") {
                game.state.getEntity(courser)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getPower(courser) shouldBe 2
                game.state.projectedState.getToughness(courser) shouldBe 2
            }
        }
    }
}
