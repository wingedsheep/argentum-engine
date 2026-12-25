package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.mechanics.mana.ManaPool
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UlalekFusedAtrocityScenarioTest : ScenarioTestBase() {

    init {
        test("a colorless hybrid pip accepts colorless or its own color but no others") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ulalek, Fused Atrocity")
                .withLandsOnBattlefield(1, "Wastes", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cost = cardRegistry.getCard("Ulalek, Fused Atrocity")!!.manaCost
            cost.cmc shouldBe 5
            ManaPool(colorless = 5).canPay(cost) shouldBe true
            ManaPool(white = 1, blue = 1, black = 1, red = 1, green = 1).canPay(cost) shouldBe true
            ManaPool(white = 2, blue = 1, black = 1, red = 1).canPay(cost) shouldBe false
            game.castSpell(1, "Ulalek, Fused Atrocity").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ulalek, Fused Atrocity") shouldBe true
        }

        test("its trigger copies your other spells and abilities, but not itself") {
            cardRegistry.register(card("Test Flash Eldrazi") {
                manaCost = "{1}"
                typeLine = "Creature — Eldrazi"
                power = 1
                toughness = 1
                keywords(Keyword.FLASH)
            })
            cardRegistry.register(card("Test Life Fountain") {
                manaCost = "{1}"
                typeLine = "Artifact"
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.GainLife(1)
                }
            })
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ulalek, Fused Atrocity")
                .withCardOnBattlefield(1, "Test Life Fountain")
                .withCardInHand(1, "Test Flash Eldrazi")
                .withLandsOnBattlefield(1, "Wastes", 3)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val fountain = game.findPermanent("Test Life Fountain")!!
            val ability = cardRegistry.getCard("Test Life Fountain")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, fountain, ability.id)).error shouldBe null
            game.castSpell(1, "Test Flash Eldrazi").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null

            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            // The Eldrazi and its copy, the life gain and its copy: no second Ulalek trigger.
            game.state.stack.size shouldBe 4
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 22
            game.findPermanents("Test Flash Eldrazi").size shouldBe 2
        }
    }
}
