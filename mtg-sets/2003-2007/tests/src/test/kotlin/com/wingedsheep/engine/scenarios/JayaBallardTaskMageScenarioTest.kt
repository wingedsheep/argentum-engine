package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Jaya Ballard, Task Mage — three Spellshaper abilities: destroy a blue permanent, 3 damage to any
 * target with no regeneration, and 6 damage to each creature and each player.
 */
class JayaBallardTaskMageScenarioTest : ScenarioTestBase() {

    private val jayaName = "Jaya Ballard, Task Mage"
    private val abilityIds = cardRegistry.getCard(jayaName)!!.activatedAbilities.map { it.id }
    private val skeletonsRegenerateId = cardRegistry.getCard("Drudge Skeletons")!!.activatedAbilities.single().id

    private fun board(mountains: Int) = scenario()
        .withPlayers("Jaya", "Opponent")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .withCardOnBattlefield(1, jayaName)
        .withLandsOnBattlefield(1, "Mountain", mountains)
        .withCardInHand(1, "Plains")

    private fun TestGame.activateJaya(index: Int, vararg targets: ChosenTarget): ExecutionResult =
        execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent(jayaName)!!,
                abilityId = abilityIds[index],
                targets = targets.toList(),
                costPayment = AdditionalCostPayment(discardedCards = findCardsInHand(1, "Plains")),
            )
        )

    /** The opponent regenerates Drudge Skeletons in response to Jaya's ability. */
    private fun TestGame.respondByRegeneratingSkeletons() {
        passPriority().error shouldBe null
        execute(
            ActivateAbility(
                playerId = player2Id,
                sourceId = findPermanent("Drudge Skeletons")!!,
                abilityId = skeletonsRegenerateId,
            )
        ).error shouldBe null
    }

    init {
        test("the first ability discards a card and destroys a blue permanent") {
            val game = board(mountains = 1).withCardOnBattlefield(2, "Air Elemental").build()

            game.activateJaya(0, ChosenTarget.Permanent(game.findPermanent("Air Elemental")!!)).error shouldBe null
            game.isInGraveyard(1, "Plains") shouldBe true
            game.resolveStack()

            game.isInGraveyard(2, "Air Elemental") shouldBe true
        }

        test("the first ability can't target a nonblue permanent") {
            val game = board(mountains = 1).withCardOnBattlefield(2, "Hill Giant").build()

            game.activateJaya(0, ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!)).error shouldNotBe null
        }

        test("the second ability deals 3 damage to a player") {
            val game = board(mountains = 2).build()

            game.activateJaya(1, ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
        }

        test("a regeneration shield doesn't save a creature from the second ability") {
            val game = board(mountains = 2)
                .withCardOnBattlefield(2, "Drudge Skeletons")
                .withLandsOnBattlefield(2, "Swamp", 1)
                .build()

            game.activateJaya(1, ChosenTarget.Permanent(game.findPermanent("Drudge Skeletons")!!)).error shouldBe null
            game.respondByRegeneratingSkeletons()
            game.resolveStack()

            game.isInGraveyard(2, "Drudge Skeletons") shouldBe true
        }

        test("a creature that survives the second ability can't be regenerated later that turn") {
            val game = board(mountains = 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Air Elemental")
                .withCardAttachedTo(1, "Regeneration", "Air Elemental")
                .build()
            val elemental = game.findPermanent("Air Elemental")!!

            game.activateJaya(1, ChosenTarget.Permanent(elemental)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Air Elemental") shouldBe true

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Regeneration")!!,
                    abilityId = cardRegistry.getCard("Regeneration")!!.activatedAbilities.single().id,
                )
            ).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", elemental).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Air Elemental") shouldBe true
        }

        test("the third ability hits each creature, Jaya included, and each player, and allows regeneration") {
            val game = board(mountains = 7)
                .withCardOnBattlefield(2, "Air Elemental")
                .withCardOnBattlefield(2, "Drudge Skeletons")
                .withLandsOnBattlefield(2, "Swamp", 1)
                .build()

            game.activateJaya(2).error shouldBe null
            game.respondByRegeneratingSkeletons()
            game.resolveStack()

            game.isInGraveyard(1, jayaName) shouldBe true
            game.isInGraveyard(2, "Air Elemental") shouldBe true
            game.isOnBattlefield("Drudge Skeletons") shouldBe true
            game.getLifeTotal(1) shouldBe 14
            game.getLifeTotal(2) shouldBe 14
        }
    }
}
