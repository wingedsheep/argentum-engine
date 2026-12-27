package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class ExiledCardChoiceAiTest : FunSpec({
    test("pay X for the bigger copy even when the smallest body is the first option") {
        val maker = card("Copy maker") {
            manaCost = "{1}"
            typeLine = "Artifact"
            activatedAbility {
                cost = Costs.Mana("{X}")
                effect = Effects.CreateTokenCopyOfTarget(target = xFromExiledCard(GameObjectFilter.Creature))
            }
        }
        val d = GameTestDriver()
        d.registerCards(TestCards.all + maker)
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = d.activePlayer!!
        val source = d.putPermanentOnBattlefield(player, maker.name)
        d.putCardInExile(player, "Raging Goblin")
        d.putCardInExile(player, "Grizzly Bears")
        d.giveColorlessMana(player, 2)
        d.submit(ActivateAbility(player, source, maker.activatedAbilities.single().id))
        val ask = d.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        val answer = AIPlayer.create(d.cardRegistry, player).respondToDecision(d.state, ask)
            .shouldBeInstanceOf<OptionChosenResponse>()
        ask.options[answer.optionIndex] shouldBe "Grizzly Bears (X = 2)"
    }
})
