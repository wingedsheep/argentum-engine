package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Voidstone Gargoyle — "As this creature enters, choose a nonland card name. Spells with the chosen
 * name can't be cast. Activated abilities of sources with the chosen name can't be activated."
 */
class VoidstoneGargoyleScenarioTest : ScenarioTestBase() {

    private fun board(vararg hand: String, setup: ScenarioBuilder.() -> Unit = {}): TestGame = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Voidstone Gargoyle")
        .apply { hand.forEach { withCardInHand(1, it) } }
        .withLandsOnBattlefield(1, "Plains", 8)
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withCardOnBattlefield(2, "Sol Ring")
        .withCardOnBattlefield(2, "Intangible Virtue")
        .apply(setup)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.nameWithGargoyle(name: String): List<String> {
        castSpell(1, "Voidstone Gargoyle").error.shouldBeNull()
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        decision.options shouldContain name
        submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(name)))
        return decision.options
    }

    private fun TestGame.castOffers(): List<String> =
        getLegalActions(1).filter { it.action is CastSpell }.map { it.description }

    init {
        test("a split card is named one half at a time, never both") {
            val options = board().nameWithGargoyle("Wear")
            options shouldContain "Tear"
            options shouldNotContain "Wear // Tear"
            options shouldNotContain "Plains"
        }

        test("naming one half stops that half and the fused spell, and leaves the other half") {
            val game = board("Wear // Tear")
            game.castOffers() shouldContainExactlyInAnyOrder
                listOf("Cast Voidstone Gargoyle", "Cast Wear", "Cast Tear", "Cast Wear // Tear (fused)")

            game.nameWithGargoyle("Wear")

            game.castOffers() shouldContainExactlyInAnyOrder listOf("Cast Tear")
            val card = game.findCardsInHand(1, "Wear // Tear").single()
            val ring = ChosenTarget.Permanent(game.findPermanent("Sol Ring")!!)
            val virtue = ChosenTarget.Permanent(game.findPermanent("Intangible Virtue")!!)
            withClue("the fused spell has both names") {
                game.execute(CastSpell(game.player1Id, card, targets = listOf(ring, virtue), castFused = true))
                    .error.shouldNotBeNull()
            }
            game.execute(CastSpell(game.player1Id, card, targets = listOf(ring), faceIndex = 0)).error.shouldNotBeNull()
            game.execute(CastSpell(game.player1Id, card, targets = listOf(virtue), faceIndex = 1)).error.shouldBeNull()
        }

        test("the opponent can't activate abilities of the named source, mana abilities included") {
            val game = board()
            val ring = game.findPermanent("Sol Ring")!!
            val ability = cardRegistry.requireCard("Sol Ring").script.activatedAbilities.single().id
            game.nameWithGargoyle("Sol Ring")
            game.passPriority()
            game.execute(ActivateAbility(game.player2Id, ring, ability)).error.shouldNotBeNull()
        }

        test("abilities of other sources still work") {
            val game = board()
            val ring = game.findPermanent("Sol Ring")!!
            val ability = cardRegistry.requireCard("Sol Ring").script.activatedAbilities.single().id
            game.nameWithGargoyle("Wear")
            game.passPriority()
            game.execute(ActivateAbility(game.player2Id, ring, ability)).error shouldBe null
        }

        test("a named card can still be cast face down") {
            val game = board("Whipcorder")
            game.nameWithGargoyle("Whipcorder")
            val morph = game.findCardsInHand(1, "Whipcorder").single()
            game.execute(CastSpell(game.player1Id, morph)).error.shouldNotBeNull()
            game.execute(CastSpell(game.player1Id, morph, castFaceDown = true)).error.shouldBeNull()
        }
    }
}
