package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Aura Graft (ODY #62) — "Gain control of target Aura that's attached to a permanent. Attach it to
 * another permanent it can enchant."
 *
 * Control changes before the new host is chosen, so an Aura whose enchant ability names its
 * controller ("enchant creature you control") may only go to the caster's permanents. The host is
 * chosen at resolution, never the Aura's current one.
 */
class AuraGraftScenarioTest : ScenarioTestBase() {

    private fun TestGame.hostOf(id: EntityId) = state.getEntity(id)!!.get<AttachedToComponent>()?.targetId

    init {
        context("Aura Graft") {

            test("steals an opponent's Aura and moves it onto the caster's creature") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Aura Graft")
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardAttachedTo(2, "Holy Strength", "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val holyStrength = game.findPermanent("Holy Strength")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Aura Graft", holyStrength).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("another permanent it can enchant — not the Hill Giant it is on") {
                    decision.legalTargets[0]!!.shouldContainExactlyInAnyOrder(bears)
                }
                game.selectTargets(listOf(bears)).error shouldBe null
                game.resolveStack()

                withClue("Alice controls Holy Strength, now on her Grizzly Bears") {
                    game.state.projectedState.getController(holyStrength) shouldBe game.player1Id
                    game.hostOf(holyStrength) shouldBe bears
                    game.state.projectedState.getPower(bears) shouldBe 3
                    game.state.projectedState.getPower(giant) shouldBe 3
                }
            }

            test("an 'enchant creature you control' Aura may only move to the caster's creatures") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Aura Graft")
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Craw Wurm")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardOnBattlefield(2, "Black Knight")
                    .withCardAttachedTo(2, "Breath of Fury", "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val fury = game.findPermanent("Breath of Fury")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val wurm = game.findPermanent("Craw Wurm")!!

                game.castSpell(1, "Aura Graft", fury).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("only Alice's creatures — never Bob's, now that Alice controls the Aura") {
                    decision.legalTargets[0]!!.shouldContainExactlyInAnyOrder(bears, wurm)
                }
                game.selectTargets(listOf(wurm)).error shouldBe null
                game.resolveStack()

                game.hostOf(fury) shouldBe wurm
                game.state.projectedState.getController(fury) shouldBe game.player1Id
            }

            test("with no other permanent it can enchant, the Aura stays but changes control") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardInHand(1, "Aura Graft")
                    .withLandsOnBattlefield(1, "Island", 2)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withCardAttachedTo(2, "Holy Strength", "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val holyStrength = game.findPermanent("Holy Strength")!!
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Aura Graft", holyStrength).error shouldBe null
                game.resolveStack()

                game.getPendingDecision() shouldBe null
                game.hostOf(holyStrength) shouldBe giant
                game.state.projectedState.getController(holyStrength) shouldBe game.player1Id
            }
        }
    }
}
