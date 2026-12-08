package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gwafa Hazid, Profiteer (CON #110) — {1}{W}{U} Legendary Creature — Human Rogue, 2/2.
 *
 *   {W}{U}, {T}: Put a bribery counter on target creature you don't control. Its controller draws a card.
 *   Creatures with bribery counters on them can't attack or block.
 */
class GwafaHazidProfiteerScenarioTest : ScenarioTestBase() {
    init {
        context("Gwafa Hazid, Profiteer") {
            test("the bribe marks the creature, its controller draws, and the marked creature can't block") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gwafa Hazid, Profiteer")
                    .withCardOnBattlefield(1, "Glory Seeker")
                    .withLandsOnBattlefield(1, "Plains", 1)
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val gwafa = game.findPermanent("Gwafa Hazid, Profiteer")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Gwafa Hazid, Profiteer")!!.activatedAbilities.single().id
                val opponentHand = game.handSize(2)
                val myHand = game.handSize(1)

                val result = game.execute(
                    ActivateAbility(
                        playerId = game.player1Id, sourceId = gwafa, abilityId = abilityId,
                        targets = listOf(ChosenTarget.Permanent(bears))
                    )
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                game.resolveStack()

                game.state.getEntity(bears)?.get<CountersComponent>()?.getCount(CounterType.BRIBERY) shouldBe 1
                withClue("the bribed creature's controller draws, not Gwafa's") {
                    game.handSize(2) shouldBe opponentHand + 1
                    game.handSize(1) shouldBe myHand
                }

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Glory Seeker" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                withClue("the bribed Bears can't block") {
                    game.declareBlockers(mapOf("Grizzly Bears" to listOf("Glory Seeker"))).error shouldNotBe null
                }
                withClue("an unmarked creature still blocks") {
                    game.declareBlockers(mapOf("Hill Giant" to listOf("Glory Seeker"))).error shouldBe null
                }
            }

            test("a creature with a bribery counter can't attack while one without can") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, "Gwafa Hazid, Profiteer")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.state = game.state.updateEntity(bears) { c ->
                    c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.BRIBERY, 1))
                }

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                withClue("the bribed Bears can't attack") {
                    game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldNotBe null
                }
                withClue("an unmarked creature still attacks") {
                    game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
                }
            }
        }
    }
}
