package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chandra Ablaze (ZEN #120, {4}{R}{R}, loyalty 5).
 *
 *  - +1: the target is chosen on activation; the discard happens on resolution, and only a red
 *    discarded card (any card type) makes Chandra deal 4 damage.
 *  - −2: every player discards their whole hand, then draws three.
 *  - −7: only red instants and sorceries in your graveyard are offered, and they're cast for free
 *    during resolution, ignoring sorcery timing.
 */
class ChandraAblazeScenarioTest : ScenarioTestBase() {

    init {
        context("the +1") {

            test("discarding a red card deals 4 damage to the target chosen on activation") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Chandra Ablaze")
                    .withCardInHand(1, "Raging Goblin")
                    .withCardInHand(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val chandra = game.findPermanent("Chandra Ablaze")!!
                activate(game, chandra, index = 0, targets = listOf(ChosenTarget.Player(game.player2Id)))
                game.resolveStack()

                discard(game, "Raging Goblin")
                game.resolveStack()

                loyalty(game, chandra) shouldBe 6
                game.isInGraveyard(1, "Raging Goblin") shouldBe true
                game.findCardsInHand(1, "Grizzly Bears").size shouldBe 1
                withClue("a red creature card counts — 4 damage to the opponent") {
                    game.getLifeTotal(2) shouldBe 16
                }
            }

            test("discarding a nonred card deals no damage") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Chandra Ablaze")
                    .withCardInHand(1, "Raging Goblin")
                    .withCardInHand(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val chandra = game.findPermanent("Chandra Ablaze")!!
                activate(game, chandra, index = 0, targets = listOf(ChosenTarget.Player(game.player2Id)))
                game.resolveStack()

                discard(game, "Grizzly Bears")
                game.resolveStack()

                loyalty(game, chandra) shouldBe 6
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.findCardsInHand(1, "Raging Goblin").size shouldBe 1
                game.getLifeTotal(2) shouldBe 20
            }
        }

        context("the −2") {

            test("each player discards their hand, then draws three cards") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Chandra Ablaze")
                    .withCardInHand(1, "Raging Goblin")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(2, "Lightning Bolt")
                    .apply { repeat(3) { withCardInLibrary(1, "Mountain") } }
                    .apply { repeat(3) { withCardInLibrary(2, "Forest") } }
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val chandra = game.findPermanent("Chandra Ablaze")!!
                activate(game, chandra, index = 1)
                game.resolveStack()

                loyalty(game, chandra) shouldBe 3
                game.isInGraveyard(1, "Raging Goblin") shouldBe true
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
                withClue("the fresh draws are not discarded") {
                    game.findCardsInHand(1, "Mountain").size shouldBe 3
                    game.findCardsInHand(2, "Forest").size shouldBe 3
                    game.handSize(1) shouldBe 3
                    game.handSize(2) shouldBe 3
                }
            }
        }

        context("the −7") {

            test("casts red instants and sorceries from your graveyard for free, and nothing else") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Chandra Ablaze")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInGraveyard(1, "Pyroclasm")
                    .withCardInGraveyard(1, "Divination")
                    .withCardInGraveyard(1, "Raging Goblin")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val chandra = game.findPermanent("Chandra Ablaze")!!
                setLoyalty(game, chandra, 7)
                activate(game, chandra, index = 2)
                game.resolveStack()

                val cast = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                cast.playerId shouldBe game.player1Id
                withClue("only the red sorcery is offered — not the blue sorcery or the red creature") {
                    optionNames(game, cast) shouldBe setOf("Pyroclasm")
                }
                game.selectCards(cast.options).error shouldBe null
                game.resolveStack()

                withClue("Pyroclasm resolved without mana and went back to the graveyard") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe false
                    game.isInGraveyard(1, "Pyroclasm") shouldBe true
                }
                game.isInGraveyard(1, "Divination") shouldBe true
                game.isInGraveyard(1, "Raging Goblin") shouldBe true
            }
        }
    }

    private fun discard(game: TestGame, name: String) {
        val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe game.player1Id
        game.selectCards(listOf(game.findCardsInHand(1, name).single())).error shouldBe null
    }

    private fun optionNames(game: TestGame, decision: SelectCardsDecision): Set<String> =
        decision.options.mapNotNull { game.state.getEntity(it)?.get<CardComponent>()?.name }.toSet()

    private fun activate(game: TestGame, source: EntityId, index: Int, targets: List<ChosenTarget> = emptyList()) {
        val ability = cardRegistry.getCard("Chandra Ablaze")!!.script.activatedAbilities[index]
        game.execute(
            ActivateAbility(
                playerId = game.player1Id,
                sourceId = source,
                abilityId = ability.id,
                targets = targets,
            )
        ).error shouldBe null
    }

    private fun loyalty(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    private fun setLoyalty(game: TestGame, id: EntityId, amount: Int) {
        game.state = game.state.updateEntity(id) { c ->
            c.with(CountersComponent().withAdded(CounterType.LOYALTY, amount))
        }
    }
}
