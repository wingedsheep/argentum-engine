package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Merrow Levitator (EVE #26) — {3}{U} Creature — Merfolk Wizard 2/3.
 *
 *   {T}: Target creature gains flying until end of turn.
 *   Whenever you cast a blue spell, you may untap this creature.
 */
class MerrowLevitatorScenarioTest : ScenarioTestBase() {

    init {
        test("taps to give a creature flying, then a blue spell lets it untap") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Merrow Levitator")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val levitator = game.findPermanent("Merrow Levitator")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val abilityId = cardRegistry.getCard("Merrow Levitator")!!.activatedAbilities.single().id

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = levitator,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(bears)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
            game.state.getEntity(levitator)?.has<TappedComponent>() shouldBe true

            game.castSpell(1, "Unsummon", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            withClue("the blue spell's trigger untapped the Levitator") {
                game.state.getEntity(levitator)?.has<TappedComponent>() shouldBe false
            }
            game.isInHand(2, "Hill Giant") shouldBe true
        }
    }
}
