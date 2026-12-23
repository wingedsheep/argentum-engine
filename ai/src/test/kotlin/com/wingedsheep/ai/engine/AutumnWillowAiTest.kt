package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class AutumnWillowAiTest : ScenarioTestBase() {
    init {
        val ability = cardRegistry.getCard("Autumn Willow")!!.activatedAbilities.single()
        val intents = IntentCatalog.of(cardRegistry)

        test("wait for a spell that helps Willow and grant permission only once to its caster") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Autumn Willow")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Giant Growth")
                .build()
            val willow = game.findPermanent("Autumn Willow")!!
            val action = ActivateAbility(game.player1Id, willow, ability.id, listOf(ChosenTarget.Player(game.player1Id)))
            val opponent = action.copy(targets = listOf(ChosenTarget.Player(game.player2Id)))
            fun held(candidate: ActivateAbility) =
                ExpiringGrantWindow.holds(game.state, game.player1Id, ability, intents, candidate)

            held(opponent) shouldBe true
            held(action) shouldBe false
            game.execute(action).error shouldBe null
            game.resolveStack()
            held(action) shouldBe true
        }

        test("an empty hand offers no follow-up") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Autumn Willow")
                .withCardOnBattlefield(1, "Forest")
                .build()
            val action = ActivateAbility(game.player1Id, game.findPermanent("Autumn Willow")!!, ability.id,
                listOf(ChosenTarget.Player(game.player1Id)))
            ExpiringGrantWindow.holds(game.state, game.player1Id, ability, intents, action) shouldBe true
        }
    }
}
