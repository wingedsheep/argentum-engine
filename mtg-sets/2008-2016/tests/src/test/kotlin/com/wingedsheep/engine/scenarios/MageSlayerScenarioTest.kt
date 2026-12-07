package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.MageSlayer
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Mage Slayer (ARB #57) — "Whenever equipped creature attacks, it deals damage equal to its power
 * to the player or planeswalker it's attacking."
 *
 * Pins the two things the script could get wrong: the recipient is the attacked planeswalker
 * itself (not its controller), and the damage source is the equipped creature (its lifelink
 * gains life), checked in the declare attackers step before any combat damage.
 */
class MageSlayerScenarioTest : ScenarioTestBase() {

    private fun TestGame.loyalty(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    init {
        cardRegistry.register(MageSlayer)

        context("Mage Slayer") {

            test("the equipped creature deals its power to the attacked player, as the source (lifelink)") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Vampire Nighthawk", summoningSickness = false)
                    .withCardAttachedTo(1, "Mage Slayer", "Vampire Nighthawk")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Vampire Nighthawk" to 2)).error shouldBe null
                game.resolveStack()

                withClue("still in the declare attackers step, so this is the trigger, not combat damage") {
                    game.state.step shouldBe Step.DECLARE_ATTACKERS
                }
                game.getLifeTotal(2) shouldBe 18
                withClue("the Nighthawk, not the Equipment, dealt the damage: its lifelink applies") {
                    game.getLifeTotal(1) shouldBe 22
                }
            }

            test("a planeswalker being attacked takes the damage, not its controller") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Hill Giant", summoningSickness = false)
                    .withCardAttachedTo(1, "Mage Slayer", "Hill Giant")
                    .withCardOnBattlefield(2, "Vraska the Unseen")
                    .withCardInLibrary(1, "Forest")
                    .withCardInLibrary(2, "Swamp")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val vraska = game.findPermanent("Vraska the Unseen")!!
                game.state = game.state.updateEntity(vraska) { c ->
                    c.with(CountersComponent().withAdded(CounterType.LOYALTY, 5))
                }

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackersWithPermanentTargets(
                    permanentAttackers = mapOf("Hill Giant" to "Vraska the Unseen"),
                ).error shouldBe null
                game.resolveStack()

                game.loyalty(vraska) shouldBe 2
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }
}
