package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.hml.cards.Torture
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Torture (HML #59a) — {B} Enchantment — Aura.
 * "Enchant creature
 *  {1}{B}: Put a -1/-1 counter on enchanted creature."
 */
class TortureScenarioTest : ScenarioTestBase() {

    private val abilityId = Torture.activatedAbilities.first().id

    init {
        fun game(swamps: Int) = scenario()
            .withPlayers("P1", "P2")
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardAttachedTo(1, "Torture", "Hill Giant")
            .withLandsOnBattlefield(1, "Swamp", swamps)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.activate() = execute(
            ActivateAbility(playerId = player1Id, sourceId = findPermanent("Torture")!!, abilityId = abilityId)
        )

        test("each {1}{B} activation puts a -1/-1 counter on the enchanted creature") {
            val game = game(swamps = 4)
            val giant = game.findPermanent("Hill Giant")!!

            repeat(2) {
                game.activate().error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()
            }

            game.state.getEntity(giant)!!.get<CountersComponent>()!!
                .getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
            game.state.projectedState.getPower(giant) shouldBe 1
            game.state.projectedState.getToughness(giant) shouldBe 1
        }

        test("it can't be activated without {1}{B}") {
            val game = game(swamps = 1)
            game.activate().error shouldNotBe null
        }
    }
}
