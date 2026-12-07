package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m10.cards.MagebaneArmor
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Magebane Armor (M10 #214) — {3} Artifact — Equipment.
 * "Equipped creature gets +2/+4 and loses flying.
 *  Prevent all noncombat damage that would be dealt to equipped creature. Equip {2}"
 */
class MagebaneArmorScenarioTest : ScenarioTestBase() {
    init {
        test("equip {2} gives +2/+4 and removes flying") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Magebane Armor")
                .withCardOnBattlefield(1, "Serra Angel")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val angel = game.findPermanent("Serra Angel")!!

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Magebane Armor")!!,
                    abilityId = MagebaneArmor.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(angel)),
                )
            )
            withClue("${result.error}") { result.error shouldBe null }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.state.projectedState.getPower(angel) shouldBe 6
            game.state.projectedState.getToughness(angel) shouldBe 8
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe false
            withClue("only flying is removed") {
                game.state.projectedState.hasKeyword(angel, Keyword.VIGILANCE) shouldBe true
            }
        }

        test("noncombat damage to the equipped creature is prevented") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(2, "Magebane Armor", "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            withClue("Lightning Bolt's 3 damage is prevented") {
                (game.state.getEntity(bears)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
            }
        }

        test("noncombat damage to an unequipped creature is not prevented") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Magebane Armor")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpell(1, "Lightning Bolt", wurm).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.state.getEntity(wurm)?.get<DamageComponent>()?.amount shouldBe 3
        }

        test("combat damage to the equipped creature is not prevented") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Magebane Armor", "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Craw Wurm" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            withClue("Craw Wurm's 6 combat damage kills the 4/6 Bears") {
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }
            withClue("the 4/6 Bears' 4 damage kills the 6/4 Craw Wurm") {
                game.isInGraveyard(2, "Craw Wurm") shouldBe true
            }
        }
    }
}
