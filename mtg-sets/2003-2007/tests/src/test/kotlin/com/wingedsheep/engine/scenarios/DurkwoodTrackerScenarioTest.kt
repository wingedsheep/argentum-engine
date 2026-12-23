package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DurkwoodTracker
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Durkwood Tracker (TSP #194) — "{1}{G}, {T}: If this creature is on the battlefield, it deals damage
 * equal to its power to target attacking creature. That creature deals damage equal to its power to
 * this creature."
 */
class DurkwoodTrackerScenarioTest : ScenarioTestBase() {

    private val trackAbility = DurkwoodTracker.activatedAbilities.single().id

    init {
        // Player 1 attacks; Player 2 defends with the Tracker.
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardOnBattlefield(2, "Durkwood Tracker")
            .withLandsOnBattlefield(2, "Forest", 2)
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.attackWithBears() {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            passPriority()
            state.priorityPlayerId shouldBe player2Id
        }

        fun TestGame.track(targetName: String) = execute(
            ActivateAbility(
                playerId = player2Id,
                sourceId = findPermanent("Durkwood Tracker")!!,
                abilityId = trackAbility,
                targets = listOf(ChosenTarget.Permanent(findPermanent(targetName)!!)),
            )
        )

        fun TestGame.damageOn(name: String): Int =
            state.getEntity(findPermanent(name)!!)?.get<DamageComponent>()?.amount ?: 0

        test("the Tracker and the attacker each deal damage equal to their own power") {
            val game = board().build()
            game.attackWithBears()

            game.track("Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            withClue("the Bears deal 2 back to the 4/3 Tracker") { game.damageOn("Durkwood Tracker") shouldBe 2 }
        }

        test("both amounts are read from current power on resolution") {
            val game = board()
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardsInHand(2, "Giant Growth", 2)
                .build()
            game.attackWithBears()

            game.track("Grizzly Bears").error shouldBe null
            game.castSpell(2, "Giant Growth", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.castSpell(2, "Giant Growth", game.findPermanent("Durkwood Tracker")!!).error shouldBe null
            game.resolveStack()

            withClue("7 damage kills the 5/5 Bears") { game.isInGraveyard(1, "Grizzly Bears") shouldBe true }
            withClue("the Bears deal 5 to the 7/6 Tracker") { game.damageOn("Durkwood Tracker") shouldBe 5 }
        }

        test("a creature that isn't attacking can't be targeted") {
            val game = board().build()
            game.attackWithBears()

            game.track("Hill Giant").error shouldNotBe null
        }

        test("nothing is dealt if the Tracker has left the battlefield") {
            val game = board()
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInHand(2, "Unsummon")
                .build()
            game.attackWithBears()

            game.track("Grizzly Bears").error shouldBe null
            game.castSpell(2, "Unsummon", game.findPermanent("Durkwood Tracker")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Durkwood Tracker") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.damageOn("Grizzly Bears") shouldBe 0
        }

        test("a Tracker that left and returned is a new object, so nothing is dealt") {
            val game = board()
                .withLandsOnBattlefield(2, "Plains", 2)
                .withCardInHand(2, "Momentary Blink")
                .build()
            game.attackWithBears()

            game.track("Grizzly Bears").error shouldBe null
            game.castSpell(2, "Momentary Blink", game.findPermanent("Durkwood Tracker")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.damageOn("Grizzly Bears") shouldBe 0
            game.damageOn("Durkwood Tracker") shouldBe 0
        }

        test("the Tracker is dealt no damage if the target has left the battlefield") {
            val game = board()
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInHand(2, "Unsummon")
                .build()
            game.attackWithBears()

            game.track("Grizzly Bears").error shouldBe null
            game.castSpell(2, "Unsummon", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.damageOn("Durkwood Tracker") shouldBe 0
        }
    }
}
