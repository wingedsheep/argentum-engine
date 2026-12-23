package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MistfolkScenarioTest : ScenarioTestBase() {
    init {
        test("Mistfolk counters a spell aimed at itself but cannot protect a teammate") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Mistfolk")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardsInHand(2, "Unsummon", 2)
                .build()
            val mistfolk = game.findPermanent("Mistfolk")!!
            val ability = cardRegistry.getCard("Mistfolk")!!.script.activatedAbilities.single()
            for (name in listOf("Grizzly Bears", "Mistfolk")) {
                if (game.state.priorityPlayerId != game.player2Id) game.passPriority()
                game.castSpell(2, "Unsummon", game.findPermanent(name)!!).error shouldBe null
                if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
                val activation = ActivateAbility(
                    game.player1Id, mistfolk, ability.id, targets = listOf(ChosenTarget.Spell(game.state.stack.last()))
                )
                (game.execute(activation).error == null) shouldBe (name == "Mistfolk")
                game.resolveStack()
            }
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Mistfolk") shouldBe true
        }
    }
}
