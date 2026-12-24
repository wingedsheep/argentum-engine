package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Saffi Eriksdotter (TSP #245) — "Sacrifice Saffi Eriksdotter: When target creature is put into your
 * graveyard this turn, return that card to the battlefield."
 */
class SaffiEriksdotterScenarioTest : ScenarioTestBase() {

    private val saffiAbility = cardRegistry.getCard("Saffi Eriksdotter")!!.activatedAbilities.single().id
    private val cryptAbility = cardRegistry.getCard("Tormod's Crypt")!!.activatedAbilities.single().id

    private fun setup(bearsOwner: Int = 1, activePlayer: Int = 1): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Saffi Eriksdotter")
            .withCardOnBattlefield(1, "Tormod's Crypt")
            .withCardOnBattlefield(bearsOwner, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withLandsOnBattlefield(1, "Plains", 1)
            .withLandsOnBattlefield(2, "Mountain", 5)
            .withCardsInHand(1, "Lightning Bolt", 2)
            .withCardInHand(1, "Threaten")
            .withCardInHand(1, "Cloudshift")
            .withCardInHand(2, "Lightning Bolt")
            .withCardInHand(2, "Threaten")
            .withActivePlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        repeat(5) {
            builder.withCardInLibrary(1, "Forest")
            builder.withCardInLibrary(2, "Mountain")
        }
        return builder.build()
    }

    private fun TestGame.saffiTargeting(target: EntityId) {
        execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Saffi Eriksdotter")!!,
                abilityId = saffiAbility,
                targets = listOf(ChosenTarget.Permanent(target)),
            )
        ).error shouldBe null
        withClue("Saffi is sacrificed as a cost") { isInGraveyard(1, "Saffi Eriksdotter") shouldBe true }
        resolveStack()
    }

    private fun TestGame.boltBears(player: Int = 1) {
        castSpell(player, "Lightning Bolt", findPermanent("Grizzly Bears")!!).error shouldBe null
        resolveStack()
    }

    init {
        context("Saffi Eriksdotter") {

            test("the target returns when it dies, but only once") {
                val game = setup()
                game.saffiTargeting(game.findPermanent("Grizzly Bears")!!)

                game.boltBears()
                withClue("the first death is undone") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe true
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe false
                }

                game.boltBears()
                withClue("the returned creature is a new object") {
                    game.isOnBattlefield("Grizzly Bears") shouldBe false
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                }
            }

            test("a creature you control but don't own goes to its owner's graveyard and stays there") {
                val game = setup(bearsOwner = 2)
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Threaten", bears).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getController(bears) shouldBe game.player1Id

                game.saffiTargeting(bears)
                game.boltBears()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }

            test("a creature you own that an opponent controls returns under your control") {
                val game = setup(activePlayer = 2)
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(2, "Threaten", bears).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getController(bears) shouldBe game.player2Id

                game.passPriority().error shouldBe null
                game.saffiTargeting(bears)
                game.boltBears(player = 2)

                val returned = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getController(returned) shouldBe game.player1Id
            }

            test("a target that left and came back before dying is no longer watched") {
                val game = setup()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.saffiTargeting(bears)
                game.castSpell(1, "Cloudshift", bears).error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Grizzly Bears") shouldBe true

                game.boltBears()

                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }

            test("nothing returns if the card leaves the graveyard before the trigger resolves") {
                val game = setup()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.saffiTargeting(bears)

                game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
                game.passPriority().error shouldBe null
                game.passPriority().error shouldBe null
                withClue("Saffi's delayed trigger is waiting on the stack") {
                    game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                    game.state.stack.size shouldBe 1
                }

                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = game.findPermanent("Tormod's Crypt")!!,
                        abilityId = cryptAbility,
                        targets = listOf(ChosenTarget.Player(game.player1Id)),
                    )
                ).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInExile(1, "Grizzly Bears") shouldBe true
            }

            test("the effect ends with the turn") {
                val game = setup()
                game.saffiTargeting(game.findPermanent("Grizzly Bears")!!)

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                game.state.activePlayerId shouldBe game.player2Id
                game.passPriority().error shouldBe null
                game.boltBears()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }

            test("Saffi can target herself, but the ability then has no legal target and she stays dead") {
                val game = setup()
                game.saffiTargeting(game.findPermanent("Saffi Eriksdotter")!!)

                game.isOnBattlefield("Saffi Eriksdotter") shouldBe false
                game.isInGraveyard(1, "Saffi Eriksdotter") shouldBe true
            }
        }
    }
}
