package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Sarkhan the Mad (ROE #214, {3}{B}{R}, Loyalty 7).
 *
 *   0: Reveal the top card of your library and put it into your hand. Sarkhan deals damage to
 *      himself equal to that card's mana value.
 *   −2: Target creature's controller sacrifices it, then that player creates a 5/5 red Dragon
 *      creature token with flying.
 *   −4: Each Dragon creature you control deals damage equal to its power to target player or
 *      planeswalker.
 *
 * Pins that the 0's self-damage removes loyalty (and can kill him), that the −2's Dragon goes to
 * the sacrificing player rather than Sarkhan's controller, and that the −4 counts only Dragons and
 * reads each one's power.
 */
class SarkhanTheMadScenarioTest : ScenarioTestBase() {

    init {
        context("the 0") {

            test("puts the top card into hand and removes loyalty equal to its mana value") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Sarkhan the Mad")
                    .withCardInLibrary(1, "Hill Giant")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sarkhan = game.findPermanent("Sarkhan the Mad")!!
                activate(game, sarkhan, index = 0).error shouldBe null
                game.resolveStack()

                withClue("Hill Giant (mana value 4) is in hand and Sarkhan went 7 -> 3") {
                    game.isInHand(1, "Hill Giant") shouldBe true
                    loyalty(game, sarkhan) shouldBe 3
                    game.getLifeTotal(1) shouldBe 20
                }
            }

            test("damage at least his loyalty puts Sarkhan into the graveyard") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Sarkhan the Mad")
                    .withCardInLibrary(1, "Hill Giant")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sarkhan = game.findPermanent("Sarkhan the Mad")!!
                setLoyalty(game, sarkhan, 3)
                activate(game, sarkhan, index = 0).error shouldBe null
                game.resolveStack()

                game.isInHand(1, "Hill Giant") shouldBe true
                game.isInGraveyard(1, "Sarkhan the Mad") shouldBe true
            }
        }

        context("the −2") {

            test("the creature's controller sacrifices it and gets the 5/5 flying Dragon") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Sarkhan the Mad")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sarkhan = game.findPermanent("Sarkhan the Mad")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                activate(game, sarkhan, index = 1, targets = listOf(ChosenTarget.Permanent(bears)))
                    .error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                loyalty(game, sarkhan) shouldBe 5

                val dragons = game.findPermanents("Dragon Token")
                dragons shouldHaveSize 1
                val dragon = dragons.single()
                val projected = game.state.projectedState
                withClue("the Dragon belongs to the opponent who sacrificed, not to Sarkhan's controller") {
                    projected.getController(dragon) shouldBe game.player2Id
                }
                projected.getPower(dragon) shouldBe 5
                projected.getToughness(dragon) shouldBe 5
                projected.hasKeyword(dragon, Keyword.FLYING) shouldBe true
            }
        }

        context("the −4") {

            test("each Dragon you control deals damage equal to its power; non-Dragons don't") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Sarkhan the Mad")
                    .withCardOnBattlefield(1, "Shivan Dragon")
                    .withCardOnBattlefield(1, "Shivan Dragon")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardOnBattlefield(2, "Shivan Dragon")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sarkhan = game.findPermanent("Sarkhan the Mad")!!
                activate(game, sarkhan, index = 2, targets = listOf(ChosenTarget.Player(game.player2Id)))
                    .error shouldBe null
                game.resolveStack()

                withClue("two 5-power Dragons hit for 10; the Giant and the opponent's Dragon don't count") {
                    game.getLifeTotal(2) shouldBe 10
                    game.getLifeTotal(1) shouldBe 20
                }
                loyalty(game, sarkhan) shouldBe 3
            }

            test("can target a planeswalker") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Sarkhan the Mad")
                    .withCardOnBattlefield(1, "Shivan Dragon")
                    .withCardOnBattlefield(2, "Chandra, Pyromaster")
                    .withCardInLibrary(1, "Mountain")
                    .withCardInLibrary(2, "Mountain")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val sarkhan = game.findPermanent("Sarkhan the Mad")!!
                val chandra = game.findPermanent("Chandra, Pyromaster")!!
                activate(game, sarkhan, index = 2, targets = listOf(ChosenTarget.Permanent(chandra)))
                    .error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Chandra, Pyromaster") shouldBe true
                game.getLifeTotal(2) shouldBe 20
            }
        }
    }

    private fun activate(
        game: TestGame,
        source: EntityId,
        index: Int,
        targets: List<ChosenTarget> = emptyList(),
    ): ExecutionResult {
        val ability = cardRegistry.getCard("Sarkhan the Mad")!!.script.activatedAbilities[index]
        return game.execute(
            ActivateAbility(
                playerId = game.player1Id,
                sourceId = source,
                abilityId = ability.id,
                targets = targets,
            )
        )
    }

    private fun loyalty(game: TestGame, id: EntityId): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    private fun setLoyalty(game: TestGame, id: EntityId, amount: Int) {
        game.state = game.state.updateEntity(id) { c ->
            c.with(CountersComponent(mapOf(CounterType.LOYALTY to amount)))
        }
    }
}
