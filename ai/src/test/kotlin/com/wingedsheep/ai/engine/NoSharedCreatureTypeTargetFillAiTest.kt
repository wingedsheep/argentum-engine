package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.mechanics.targeting.CreatureTypeTargets
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.RivalsDuel
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Choose two target creatures that share no creature types" (Rivals' Duel) is offered as
 * overlapping exclusive pools, one per shared creature type. The AI must fill both targets with a
 * pair that shares none — never the two Warriors — so the engine accepts the cast.
 */
class NoSharedCreatureTypeTargetFillAiTest : FunSpec({

    test("the AI fills both targets with creatures that share no creature type") {
        val registry = CardRegistry().apply { register(TestCards.all + RivalsDuel) }
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + RivalsDuel)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        val player = driver.player1
        val opponent = driver.player2
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        // The opponent's two Warriors are the biggest threats; they can't both be chosen.
        driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.putCreatureOnBattlefield(opponent, "Phantom Warrior")
        driver.putCreatureOnBattlefield(player, "Force of Nature")
        val spell = driver.putCardInHand(player, "Rivals' Duel")
        driver.giveMana(player, Color.RED, 4)

        val cast = GameSimulator(registry).getLegalActions(driver.state, player)
            .first { (it.action as? CastSpell)?.cardId == spell }
        val filled = TargetSelection.fillHeuristically(driver.state, cast, player, fillPartialRequirements = true)

        val targets = (filled as CastSpell).targets.map { (it as ChosenTarget.Permanent).entityId }
        targets.size shouldBe 2
        CreatureTypeTargets.shareNone(driver.state, targets) shouldBe true
        driver.submit(filled).outcome shouldBe Outcome.Done
    }
})
