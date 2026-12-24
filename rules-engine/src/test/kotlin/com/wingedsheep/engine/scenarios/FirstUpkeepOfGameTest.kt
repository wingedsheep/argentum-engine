package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.AdditionalUpkeepStepsAfterStepComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FirstUpkeepOfGameTest : FunSpec({
    val witness = card("First Upkeep Witness") {
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.beginningOfFirstUpkeep()
            effect = Effects.GainLife(1)
        }
    }
    val skip = card("Skip Upkeep") {
        typeLine = "Artifact"
        staticAbility { ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(witness, skip))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a skipped upkeep does not consume the first occurrence, extra upkeeps do not repeat it") {
        val game = driver()
        val player = game.player2
        val life = game.getLifeTotal(player)
        game.putPermanentOnBattlefield(player, witness.name)
        val skipper = game.putPermanentOnBattlefield(player, skip.name)
        game.passPriorityUntil(Step.DRAW, player)
        game.getLifeTotal(player) shouldBe life
        game.replaceState(game.services.zones.moveToZone(game.state, skipper, Zone.GRAVEYARD).state)

        game.passPriorityUntil(Step.UPKEEP, player)
        game.replaceState(game.state.updateEntity(player) { it.with(AdditionalUpkeepStepsAfterStepComponent(2)) })
        game.passPriorityUntil(Step.DRAW, player)
        game.getLifeTotal(player) shouldBe life + 1
    }

    test("a player whose first upkeep passed with no permanents cannot trigger it later") {
        val game = driver()
        val player = game.player2
        game.passPriorityUntil(Step.DRAW, player)
        game.putPermanentOnBattlefield(player, witness.name)
        val life = game.getLifeTotal(player)
        game.passPriorityUntil(Step.UPKEEP, player)
        game.passPriorityUntil(Step.DRAW, player)
        game.getLifeTotal(player) shouldBe life
    }
})
