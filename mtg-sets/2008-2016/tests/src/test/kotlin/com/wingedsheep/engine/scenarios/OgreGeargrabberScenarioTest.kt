package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ogre Geargrabber (SOM #99) — {4}{R}{R} Creature — Ogre Warrior, 4/4.
 *
 *   Whenever this creature attacks, gain control of target Equipment an opponent controls until end
 *   of turn. Attach it to this creature. When you lose control of that Equipment, unattach it.
 *
 * The steal ends in the cleanup step; that revert is a control change, so the delayed trigger fires
 * there and the active player gets priority in that cleanup step (CR 514.3a, the card's ruling).
 */
class OgreGeargrabberScenarioTest : ScenarioTestBase() {
    init {
        /** The Ogre has attacked and grabbed the opponent's Bonesplitter off their Grizzly Bears. */
        fun ogreGrabsBonesplitter(): Pair<TestGame, EntityId> {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Ogre Geargrabber")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(2, "Bonesplitter", "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val ogre = game.findPermanent("Ogre Geargrabber")!!
            val bonesplitter = game.findPermanent("Bonesplitter")!!

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Ogre Geargrabber" to 2)).error shouldBe null
            game.selectTargets(listOf(bonesplitter)).error shouldBe null
            game.resolveStack()

            game.state.projectedState.getController(bonesplitter) shouldBe game.player1Id
            game.state.getEntity(bonesplitter)?.get<AttachedToComponent>()?.targetId shouldBe ogre
            game.state.projectedState.getPower(ogre) shouldBe 6
            return game to bonesplitter
        }

        test("it steals the Equipment and attaches it to itself") {
            ogreGrabsBonesplitter()
        }

        test("only Equipment an opponent controls can be targeted") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Ogre Geargrabber")
                .withCardOnBattlefield(1, "Bonesplitter")
                .withCardOnBattlefield(2, "Leonin Scimitar")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Ogre Geargrabber" to 2)).error shouldBe null
            val decision = game.getPendingDecision() as ChooseTargetsDecision
            decision.legalTargets[0]!!.toSet() shouldBe setOf(game.findPermanent("Leonin Scimitar")!!)
        }

        test("when the steal ends in cleanup, the trigger unattaches the Equipment during that cleanup step") {
            val (game, bonesplitter) = ogreGrabsBonesplitter()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.ENDING, Step.END)
            // Both players pass in the end step: the cleanup step's end-of-turn effects end.
            game.passPriority()
            game.passPriority()

            withClue("the revert triggers the unattach, which waits on the stack in the cleanup step") {
                game.state.step shouldBe Step.CLEANUP
                game.state.activePlayerId shouldBe game.player1Id
                game.state.stack.size shouldBe 1
                game.state.projectedState.getController(bonesplitter) shouldBe game.player2Id
                game.state.getEntity(bonesplitter)?.get<AttachedToComponent>()?.targetId shouldBe
                    game.findPermanent("Ogre Geargrabber")
            }

            game.resolveStack()
            game.state.getEntity(bonesplitter)?.get<AttachedToComponent>() shouldBe null
            game.state.projectedState.getController(bonesplitter) shouldBe game.player2Id
            game.state.projectedState.getPower(game.findPermanent("Ogre Geargrabber")!!) shouldBe 4
        }
    }
}
