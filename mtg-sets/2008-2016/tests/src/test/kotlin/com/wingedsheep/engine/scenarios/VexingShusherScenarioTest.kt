package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vexing Shusher (SHM #222) — {R/G}{R/G} 2/2 Goblin Shaman.
 * "This spell can't be countered. {R/G}: Target spell can't be countered."
 *
 * Cancel is the counterspell probe; Unsubstantiate ("Return target spell or creature to its owner's
 * hand") proves the protection belongs to the stack object, not the card (CR 400.7).
 */
class VexingShusherScenarioTest : ScenarioTestBase() {
    init {
        val shushId = cardRegistry.getCard("Vexing Shusher")!!.script.activatedAbilities.single().id

        fun board(vararg opponentHand: String) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Vexing Shusher")
            .withCardInHand(1, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Forest", 6)
            .apply { opponentHand.forEach { withCardInHand(2, it) } }
            .withLandsOnBattlefield(2, "Island", 8)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.onStack(name: String): EntityId =
            state.stack.single { state.getEntity(it)?.get<CardComponent>()?.name == name }

        fun TestGame.shush(spell: EntityId) {
            val shusher = findPermanent("Vexing Shusher")!!
            val result = execute(ActivateAbility(player1Id, shusher, shushId, listOf(ChosenTarget.Spell(spell))))
            withClue("activate: ${result.error}") { result.error shouldBe null }
        }

        test("activated in response to a counterspell, the target spell can't be countered") {
            val game = board("Cancel")
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.passPriority() // opponent gets priority
            game.castSpellTargetingStackSpell(2, "Cancel", "Grizzly Bears").error shouldBe null
            game.passPriority() // back to us
            game.shush(game.onStack("Grizzly Bears"))
            game.resolveStack()

            withClue("Cancel resolved but did nothing; the Bears resolved") {
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isInGraveyard(2, "Cancel") shouldBe true
            }
        }

        test("without the activation, Cancel counters the spell") {
            val game = board("Cancel")
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Cancel", "Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("it can protect an opponent's spell too, even from our own counterspell") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Vexing Shusher")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Counterspell")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withActivePlayer(2)
                .withPriorityPlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(2, "Grizzly Bears").error shouldBe null
            game.passPriority() // to us
            game.castSpellTargetingStackSpell(1, "Counterspell", "Grizzly Bears").error shouldBe null
            // The counterspell is ours; we respond to it ourselves by shushing the opponent's Bears.
            game.shush(game.onStack("Grizzly Bears"))
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("the protection ends when the spell leaves the stack: bounced and recast, it can be countered") {
            val game = board("Cancel", "Unsubstantiate", "Cancel")
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.shush(game.onStack("Grizzly Bears"))
            game.passPriority()
            game.passPriority() // the Shusher's ability resolves; the Bears are now protected
            withClue("only the Bears remain on the stack") { game.state.stack.size shouldBe 1 }

            game.passPriority() // opponent gets priority
            game.castSpellTargetingStackSpell(2, "Cancel", "Grizzly Bears").error shouldBe null
            game.passPriority()
            game.passPriority() // Cancel resolves and does nothing
            withClue("a counter cast after the ability resolved can't counter the protected Bears") {
                game.state.stack.size shouldBe 1
                game.isInGraveyard(2, "Cancel") shouldBe true
            }

            game.passPriority() // opponent gets priority
            game.castSpellTargetingStackSpell(2, "Unsubstantiate", "Grizzly Bears").error shouldBe null
            game.passPriority()
            game.passPriority() // Unsubstantiate resolves
            game.isInHand(1, "Grizzly Bears") shouldBe true

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Cancel", "Grizzly Bears").error shouldBe null
            game.resolveStack()

            withClue("the recast Bears are a new object (CR 400.7) and were countered") {
                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }
        }

        test("this spell can't be countered") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Vexing Shusher")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInHand(2, "Cancel")
                .withLandsOnBattlefield(2, "Island", 3)
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Vexing Shusher").error shouldBe null
            game.passPriority()
            game.castSpellTargetingStackSpell(2, "Cancel", "Vexing Shusher").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Vexing Shusher") shouldBe true
        }
    }
}
