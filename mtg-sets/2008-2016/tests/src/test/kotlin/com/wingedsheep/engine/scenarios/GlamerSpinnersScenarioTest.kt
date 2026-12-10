package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Glamer Spinners (SHM #141) — {4}{W/U} 2/4 Flash, Flying.
 * "When this creature enters, attach all Auras enchanting target permanent to another permanent with
 * the same controller."
 */
class GlamerSpinnersScenarioTest : ScenarioTestBase() {

    init {
        fun board(withGiant: Boolean = true) = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Glamer Spinners")
            .withLandsOnBattlefield(1, "Plains", 5)
            .withCardOnBattlefield(1, "Hill Giant")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardAttachedTo(1, "Pacifism", "Grizzly Bears")
            .withCardAttachedTo(2, "Holy Strength", "Grizzly Bears")
            .withLandsOnBattlefield(2, "Forest", 1)
            .apply { if (withGiant) withCardOnBattlefield(2, "Hill Giant") }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun hostOf(game: TestGame, aura: String) =
            game.state.getEntity(game.findPermanent(aura)!!)!!.get<AttachedToComponent>()!!.targetId

        test("every Aura on the target moves onto the one permanent its controller controls that they can all enchant") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!
            val theirGiant = game.state.getBattlefield().single {
                game.state.getEntity(it)?.get<CardComponent>()?.name == "Hill Giant" &&
                    game.state.getEntity(it)?.get<ControllerComponent>()?.playerId == game.player2Id
            }
            game.castSpell(1, "Glamer Spinners").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            val question = game.state.pendingDecision as ChooseTargetsDecision
            withClue("only the target controller's other permanents every Aura can enchant — not the Forest, not Player1's Giant") {
                question.playerId shouldBe game.player1Id
                question.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(theirGiant)
            }
            game.selectTargets(listOf(theirGiant)).error shouldBe null
            game.resolveStack()

            hostOf(game, "Pacifism") shouldBe theirGiant
            hostOf(game, "Holy Strength") shouldBe theirGiant
        }

        test("with no other permanent the Auras could all enchant, none of them move") {
            val game = board(withGiant = false)
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Glamer Spinners").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            hostOf(game, "Pacifism") shouldBe bears
            hostOf(game, "Holy Strength") shouldBe bears
        }
        test("a host only some of the Auras could enchant is not offered, so none of them move") {
            // Faith's Fetters (enchant permanent) could go on the Forest; Pacifism (enchant creature) can't.
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Glamer Spinners")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Pacifism", "Grizzly Bears")
                .withCardAttachedTo(2, "Faith's Fetters", "Grizzly Bears")
                .withLandsOnBattlefield(2, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Glamer Spinners").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.state.pendingDecision shouldBe null
            hostOf(game, "Pacifism") shouldBe bears
            hostOf(game, "Faith's Fetters") shouldBe bears
        }
    }
}
