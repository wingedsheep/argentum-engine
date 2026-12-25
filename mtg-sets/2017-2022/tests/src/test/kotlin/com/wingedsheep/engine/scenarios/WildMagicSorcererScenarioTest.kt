package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.afc.cards.WildMagicSorcerer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WildMagicSorcererScenarioTest : FunSpec({
    test("only the first spell cast from exile in a turn has cascade") {
        val visitor = card("Exile visitor") {
            typeLine = "Creature — Elf"
            manaCost = "{G}"
            power = 1
            toughness = 1
            staticAbility { ability = MayCastSelfFromZones(zones = listOf(Zone.EXILE)) }
        }
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(WildMagicSorcerer, visitor))
        game.initMirrorMatch(Deck.of("Island" to 40))
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = game.activePlayer!!
        game.putCreatureOnBattlefield(player, WildMagicSorcerer.name)
        val first = game.putCardInExile(player, visitor.name)
        val second = game.putCardInExile(player, visitor.name)
        game.giveMana(player, Color.GREEN, 2)
        game.castSpell(player, first).error shouldBe null
        game.assertStackSize(2)
        game.bothPass()
        game.bothPass()
        game.castSpell(player, second).error shouldBe null
        game.assertStackSize(1)
    }
})
