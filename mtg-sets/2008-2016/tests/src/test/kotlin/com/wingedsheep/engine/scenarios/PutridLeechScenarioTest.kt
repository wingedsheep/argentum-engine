package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Putrid Leech (Alara Reborn #95) — {B}{G} Creature — Zombie Leech 2/2.
 *
 * "Pay 2 life: This creature gets +2/+2 until end of turn. Activate only once each turn."
 */
class PutridLeechScenarioTest : ScenarioTestBase() {

    private val pumpAbilityId = cardRegistry.getCard("Putrid Leech")!!.activatedAbilities.first().id

    init {
        test("paying 2 life makes it 4/4, and only once each turn") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Putrid Leech")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val leech = game.findPermanent("Putrid Leech")!!
            val activate = ActivateAbility(playerId = game.player1Id, sourceId = leech, abilityId = pumpAbilityId)

            game.execute(activate).error shouldBe null
            withClue("2 life paid up front") { game.getLifeTotal(1) shouldBe 18 }
            game.resolveStack()

            game.state.projectedState.getPower(leech) shouldBe 4
            game.state.projectedState.getToughness(leech) shouldBe 4

            withClue("a second activation this turn is illegal") {
                game.execute(activate).error shouldNotBe null
                game.getLifeTotal(1) shouldBe 18
            }
        }
    }
}
