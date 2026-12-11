package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Reins of the Vinesteed (MOR #134, {3}{G} Enchantment — Aura).
 *
 *   Enchant creature
 *   Enchanted creature gets +2/+2.
 *   When enchanted creature dies, you may return this card from your graveyard to the battlefield
 *   attached to a creature that shares a creature type with that creature.
 *
 * The new host is chosen (not targeted) on resolution among any player's creatures sharing a type
 * with the dead creature; the host filter reads the trigger's dead creature.
 */
class ReinsOfTheVinesteedScenarioTest : ScenarioTestBase() {

    init {
        test("returns attached to a creature of any player that shares a creature type with the dead one") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardAttachedTo(1, "Reins of the Vinesteed", "Llanowar Elves")
                .withCardOnBattlefield(1, "Elvish Warrior")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Elvish Visionary")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val elves = game.findPermanent("Llanowar Elves")!!
            game.state.projectedState.getPower(elves) shouldBe 3

            game.castSpell(1, "Lightning Bolt", elves).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Llanowar Elves") shouldBe true
            game.isInGraveyard(1, "Reins of the Vinesteed") shouldBe true

            game.answerYesNo(true)
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseTargetsDecision>()
            withClue("only Elves are offered — mine and the opponent's — not the Bears") {
                decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(
                    game.findPermanent("Elvish Warrior")!!,
                    game.findPermanent("Elvish Visionary")!!,
                )
            }

            val warrior = game.findPermanent("Elvish Warrior")!!
            game.selectTargets(listOf(warrior))
            val reins = game.findPermanent("Reins of the Vinesteed")!!
            game.state.getEntity(reins)?.get<AttachedToComponent>()?.targetId shouldBe warrior
            game.state.projectedState.getController(reins) shouldBe game.player1Id
            game.state.projectedState.getPower(warrior) shouldBe 4
        }

        test("declining leaves it in the graveyard") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardAttachedTo(1, "Reins of the Vinesteed", "Llanowar Elves")
                .withCardOnBattlefield(1, "Elvish Warrior")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Llanowar Elves")!!).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false)
            game.isInGraveyard(1, "Reins of the Vinesteed") shouldBe true
            game.findPermanent("Reins of the Vinesteed") shouldBe null
        }

        test("with no creature sharing a type, it stays in the graveyard") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardAttachedTo(1, "Reins of the Vinesteed", "Llanowar Elves")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Llanowar Elves")!!).error shouldBe null
            game.resolveStack()
            if (game.getPendingDecision() != null) game.answerYesNo(true)
            withClue("no Elf to attach to, so no host prompt and the Aura can't enter") {
                (game.getPendingDecision() is ChooseTargetsDecision) shouldBe false
                game.isInGraveyard(1, "Reins of the Vinesteed") shouldBe true
            }
        }
    }
}
