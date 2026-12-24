package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class MarshlandBloodcasterScenarioTest : ScenarioTestBase() {
    init {
        test("the alternative payment consumes life and expires on the first cast") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marshland Bloodcaster")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Marshland Bloodcaster")!!,
                cardRegistry.getCard("Marshland Bloodcaster")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val first = CastSpell(
                game.player1Id, game.findCardsInHand(1, "Grizzly Bears").single(),
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED,
            )
            game.execute(first).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.pendingFreeCastSpells.isEmpty() shouldBe true
            game.castSpell(1, "Hill Giant").error shouldNotBe null
        }

        test("the alternative payment leaves the commander surcharge payable in mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marshland Bloodcaster")
                .withCardInCommandZone(1, "Osgir, the Reconstructor")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .build()
            val commander = game.state.getZone(ZoneKey(game.player1Id, Zone.COMMAND)).single()
            game.state = game.state.updateEntity(commander) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 1))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Marshland Bloodcaster")!!,
                cardRegistry.getCard("Marshland Bloodcaster")!!.activatedAbilities[0].id,
            )).error shouldBe null
            game.resolveStack()

            val cast = game.getLegalActions(1).map { it.action }.filterIsInstance<CastSpell>().single {
                it.cardId == commander && it.alternativeCostType == AlternativeCostType.GRANTED
            }
            game.execute(cast).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 16
            game.isOnBattlefield("Osgir, the Reconstructor") shouldBe true
            game.findAllPermanents("Swamp").all { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe true
        }

        test("the life alternative fixes a chosen X to zero") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marshland Bloodcaster")
                .withCardInHand(1, "Fractal Harness")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Marshland Bloodcaster")!!,
                cardRegistry.getCard("Marshland Bloodcaster")!!.activatedAbilities[0].id,
            )).error shouldBe null
            game.resolveStack()

            val cast = CastSpell(
                game.player1Id, game.findCardsInHand(1, "Fractal Harness").single(),
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED,
            )
            game.execute(cast.copy(xValue = 2)).error shouldNotBe null
            game.execute(cast.copy(xValue = 0)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 17
            game.isOnBattlefield("Fractal Harness") shouldBe true
            game.findAllPermanents("Fractal Token").size shouldBe 0
        }

        test("paying mana for the next spell also consumes the choice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marshland Bloodcaster")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Marshland Bloodcaster")!!,
                cardRegistry.getCard("Marshland Bloodcaster")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 20
            game.state.pendingFreeCastSpells.isEmpty() shouldBe true
        }

        test("the offer shows the spell's own additional cost beside the life, and the face cast sets the life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Marshland Bloodcaster")
                .withCardInHand(1, "Village Rites")
                .withCardInHand(1, "Rimrock Knight")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Marshland Bloodcaster")!!,
                cardRegistry.getCard("Marshland Bloodcaster")!!.activatedAbilities[0].id,
            )).error shouldBe null
            game.resolveStack()

            val rites = game.findCardsInHand(1, "Village Rites").single()
            val offer = game.getLegalActions(1).single {
                (it.action as? CastSpell)?.let { a -> a.cardId == rites && a.alternativeCostType == AlternativeCostType.GRANTED } == true
            }
            offer.additionalCostInfo!!.validSacrificeTargets.contains(game.findPermanent("Grizzly Bears")) shouldBe true
            offer.additionalCostInfo!!.description.contains("life") shouldBe true

            val knight = game.findCardsInHand(1, "Rimrock Knight").single()
            game.execute(CastSpell(
                game.player1Id, knight, listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)), faceIndex = 0,
                useAlternativeCost = true, alternativeCostType = AlternativeCostType.GRANTED,
            )).error shouldBe null
            game.getLifeTotal(1) shouldBe 19
        }
    }
}
