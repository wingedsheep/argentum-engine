package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Crackleburr (EVE) — {T} plus "tap two untapped red creatures", and {Q} plus "untap two tapped
 * blue creatures". Crackleburr is blue and red itself, but it is turned by its own {T}/{Q}, so it
 * never counts as one of the two: either ability needs Crackleburr plus two *other* creatures.
 */
class CrackleburrScenarioTest : ScenarioTestBase() {

    private fun TestGame.crackleburrAbilityIds() = getLegalActions(1)
        .filter { it.isAffordable }
        .mapNotNull { it.action as? ActivateAbility }
        .filter { it.sourceId == findPermanent("Crackleburr") }
        .map { it.abilityId }
        .toSet()

    private fun TestGame.activate(index: Int, chosen: List<EntityId>, target: ChosenTarget) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Crackleburr")!!,
            abilityId = cardRegistry.getCard("Crackleburr")!!.activatedAbilities[index].id,
            targets = listOf(target),
            costPayment = AdditionalCostPayment(tappedPermanents = chosen)
        )
    )

    init {
        context("Crackleburr") {
            test("tapping itself and two other red creatures deals 3 damage") {
                val game = scenario()
                    .withPlayers()
                    .withCardOnBattlefield(1, "Crackleburr")
                    .withCardOnBattlefield(1, "Raging Goblin")
                    .withCardOnBattlefield(1, "Raging Goblin", summoningSickness = true)
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val goblins = game.findPermanents("Raging Goblin")
                game.activate(0, goblins, ChosenTarget.Player(game.player2Id)).error shouldBe null
                withClue("Crackleburr and both Goblins are tapped") {
                    (goblins + game.findPermanent("Crackleburr")!!)
                        .all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
                }
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 17
            }

            test("one other red creature is not enough — Crackleburr can't tap for itself twice") {
                val game = scenario()
                    .withPlayers()
                    .withCardOnBattlefield(1, "Crackleburr")
                    .withCardOnBattlefield(1, "Raging Goblin")
                    .withLandsOnBattlefield(1, "Mountain", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.crackleburrAbilityIds() shouldBe emptySet()
            }

            test("untapping itself and two other blue creatures bounces a creature") {
                val game = scenario()
                    .withPlayers()
                    .withCardOnBattlefield(1, "Crackleburr", tapped = true)
                    .withCardOnBattlefield(1, "Merfolk of the Pearl Trident", tapped = true)
                    .withCardOnBattlefield(1, "Merfolk of the Pearl Trident", tapped = true, summoningSickness = true)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val abilities = cardRegistry.getCard("Crackleburr")!!.activatedAbilities
                withClue("only the {Q} ability is offered while Crackleburr is tapped") {
                    game.crackleburrAbilityIds() shouldBe setOf(abilities[1].id)
                }

                val merfolk = game.findPermanents("Merfolk of the Pearl Trident")
                val bears = game.findPermanent("Grizzly Bears")!!
                game.activate(1, merfolk, ChosenTarget.Permanent(bears)).error shouldBe null
                withClue("Crackleburr and both Merfolk are untapped") {
                    (merfolk + game.findPermanent("Crackleburr")!!)
                        .none { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
                }
                game.resolveStack()

                game.isInHand(2, "Grizzly Bears") shouldBe true
            }

            test("one other tapped blue creature is not enough for the {Q} ability") {
                val game = scenario()
                    .withPlayers()
                    .withCardOnBattlefield(1, "Crackleburr", tapped = true)
                    .withCardOnBattlefield(1, "Merfolk of the Pearl Trident", tapped = true)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.crackleburrAbilityIds() shouldBe emptySet()
            }
        }
    }
}
