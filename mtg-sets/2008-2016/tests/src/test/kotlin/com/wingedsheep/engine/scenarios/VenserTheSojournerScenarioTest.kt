package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.VenserTheSojourner
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Venser, the Sojourner {3}{W}{U} — Legendary Planeswalker — Venser (loyalty 3)
 *   +2: Exile target permanent you own. Return it to the battlefield under your control at the
 *       beginning of the next end step.
 *   −1: Creatures can't be blocked this turn.
 *   −8: You get an emblem with "Whenever you cast a spell, exile target permanent."
 */
class VenserTheSojournerScenarioTest : ScenarioTestBase() {

    private val plusTwo = VenserTheSojourner.activatedAbilities[0].id
    private val minusOne = VenserTheSojourner.activatedAbilities[1].id
    private val minusEight = VenserTheSojourner.activatedAbilities[2].id

    init {
        context("Venser, the Sojourner") {

            test("+2 exiles a permanent you own and returns it under your control at the next end step") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Venser, the Sojourner")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val venser = game.findPermanent("Venser, the Sojourner")!!
                seedLoyalty(game, venser, 3)
                val bears = game.findPermanent("Grizzly Bears")!!

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = venser,
                        abilityId = plusTwo,
                        targets = listOf(ChosenTarget.Permanent(bears))
                    )
                ).error shouldBe null
                game.resolveStack()

                loyalty(game, venser) shouldBe 5
                withClue("the Bears are in exile until the end step") {
                    game.findPermanent("Grizzly Bears") shouldBe null
                    game.isInExile(1, "Grizzly Bears") shouldBe true
                }

                game.passUntilPhase(Phase.ENDING, Step.END)
                game.resolveStack()

                val returned = game.findPermanent("Grizzly Bears")
                withClue("the Bears came back at the beginning of the end step") { returned shouldNotBe null }
                game.state.getEntity(returned!!)?.get<ControllerComponent>()?.playerId shouldBe game.player1Id
            }

            test("+2 can't target a permanent you don't own") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Venser, the Sojourner")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val venser = game.findPermanent("Venser, the Sojourner")!!
                seedLoyalty(game, venser, 3)

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = venser,
                        abilityId = plusTwo,
                        targets = listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
                    )
                ).error shouldNotBe null
            }

            test("−1 makes every creature unblockable this turn, on both sides") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Venser, the Sojourner")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val venser = game.findPermanent("Venser, the Sojourner")!!
                seedLoyalty(game, venser, 3)

                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = venser, abilityId = minusOne)
                ).error shouldBe null
                game.resolveStack()
                loyalty(game, venser) shouldBe 2

                val projected = game.state.projectedState
                projected.hasKeyword(game.findPermanent("Grizzly Bears")!!, AbilityFlag.CANT_BE_BLOCKED) shouldBe true
                withClue("\"Creatures\" includes the opponent's") {
                    projected.hasKeyword(game.findPermanent("Hill Giant")!!, AbilityFlag.CANT_BE_BLOCKED) shouldBe true
                }
            }

            test("−8 emblem exiles target permanent whenever you cast a spell") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Venser, the Sojourner")
                    .withCardInHand(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val venser = game.findPermanent("Venser, the Sojourner")!!
                seedLoyalty(game, venser, 8)

                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = venser, abilityId = minusEight)
                ).error shouldBe null
                game.resolveStack()

                withClue("Venser paid all 8 loyalty, but the emblem stays") {
                    game.findPermanent("Venser, the Sojourner") shouldBe null
                    game.state.globalGrantedTriggeredAbilities.size shouldBe 1
                }

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                withClue("the emblem triggers on the cast and asks for a target permanent") {
                    game.hasPendingDecision() shouldBe true
                }
                game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
                game.resolveStack()

                game.isInExile(2, "Hill Giant") shouldBe true
                withClue("the spell that triggered it still resolves") {
                    game.findPermanent("Grizzly Bears") shouldNotBe null
                }
            }
        }
    }

    /** The scenario builder places planeswalkers without their entry loyalty, so seed it. */
    private fun seedLoyalty(game: TestGame, id: EntityId, amount: Int) {
        game.state = game.state.updateEntity(id) { c ->
            c.with(CountersComponent().withAdded(CounterType.LOYALTY, amount))
        }
    }

    private fun loyalty(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0
}
