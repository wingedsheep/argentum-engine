package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.PowerOfFire
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

/**
 * Power of Fire (SHM #101): "Enchant creature. Enchanted creature has '{T}: This creature deals 1
 * damage to any target.'"
 */
class PowerOfFireScenarioTest : ScenarioTestBase() {
    private val grantedId = PowerOfFire.script.staticAbilities
        .filterIsInstance<GrantActivatedAbility>().single().ability.id

    init {
        test("the enchanted creature taps to deal 1 damage to any target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Power of Fire", "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = bears,
                    abilityId = grantedId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            game.getLifeTotal(2) shouldBe 19
        }
    }
}
