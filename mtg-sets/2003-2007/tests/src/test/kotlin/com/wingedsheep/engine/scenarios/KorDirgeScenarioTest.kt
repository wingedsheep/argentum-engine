package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Kor Dirge — {2}{B} Instant: all damage a source of your choice would deal this turn to target
 * creature you control is dealt to another target creature instead.
 */
class KorDirgeScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario().withPlayers("Player", "Opponent")
            .withCardInHand(1, "Kor Dirge").withLandsOnBattlefield(1, "Swamp", 3)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Prodigal Sorcerer")
            .withCardOnBattlefield(2, "Serra Angel")
            .withCardInHand(2, "Lightning Bolt").withCardInHand(2, "Shock").withLandsOnBattlefield(2, "Mountain", 2)
            .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest")
            .withActivePlayer(2).withPriorityPlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

        fun TestGame.dirge(shielded: EntityId, recipient: EntityId) = execute(CastSpell(
            player1Id, findCardsInHand(1, "Kor Dirge").single(),
            listOf(ChosenTarget.Permanent(shielded), ChosenTarget.Permanent(recipient))
        ))

        test("the source is chosen on resolution and only its damage goes to the second creature") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            val angel = game.findPermanent("Serra Angel")!!
            game.castSpell(2, "Lightning Bolt", bears).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority().error shouldBe null
            game.dirge(bears, angel).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(bolt)).error shouldBe null
            game.resolveStack()

            game.findPermanent("Grizzly Bears") shouldBe bears
            game.state.getEntity(angel)!!
                .get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()!!.amount shouldBe 3

            // Another source isn't covered.
            game.castSpell(2, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.findPermanent("Grizzly Bears").shouldBeNull()
        }

        test("every instance the source deals this turn is redirected") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            val angel = game.findPermanent("Serra Angel")!!
            val pinger = game.findPermanent("Prodigal Sorcerer")!!
            game.passPriority().error shouldBe null
            game.dirge(bears, angel).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(pinger)).error shouldBe null

            val ping = cardRegistry.requireCard("Prodigal Sorcerer").script.activatedAbilities.single().id
            repeat(2) {
                game.state = game.state.updateEntity(pinger) {
                    it.without<com.wingedsheep.engine.state.components.battlefield.TappedComponent>()
                }
                game.execute(ActivateAbility(game.player2Id, pinger, ping,
                    targets = listOf(ChosenTarget.Permanent(bears)))).error shouldBe null
                game.resolveStack()
            }
            game.state.getEntity(angel)!!
                .get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()!!.amount shouldBe 2
            game.state.getEntity(bears)!!
                .get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>().shouldBeNull()
        }

        test("a second creature that has left leaves the damage where it was") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            val pinger = game.findPermanent("Prodigal Sorcerer")!!
            game.castSpell(2, "Lightning Bolt", bears).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority().error shouldBe null
            game.dirge(bears, pinger).error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bolt)).error shouldBe null
            // In response to the Bolt, the second creature dies.
            game.castSpell(2, "Shock", pinger).error shouldBe null
            game.resolveStack()
            game.findPermanent("Prodigal Sorcerer").shouldBeNull()
            game.findPermanent("Grizzly Bears").shouldBeNull()
        }

        test("the two targets must be different, and the first one yours") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            val angel = game.findPermanent("Serra Angel")!!
            game.passPriority().error shouldBe null
            game.dirge(bears, bears).error shouldNotBe null
            game.dirge(angel, bears).error shouldNotBe null
            game.dirge(bears, angel).error.shouldBeNull()
            game.findPermanent("Grizzly Bears").shouldNotBeNull()
        }
    }
}
