package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class MagneticWebScenarioTest : ScenarioTestBase() {
    init {
        test("a magnetized attacker requires another able magnetized creature to join") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magnetic Web")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Aphetto Alchemist")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magnetic Web")!!,
                cardRegistry.getCard("Magnetic Web")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Aphetto Alchemist")!!,
                cardRegistry.getCard("Aphetto Alchemist")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Magnetic Web")!!))
            )).error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magnetic Web")!!,
                cardRegistry.getCard("Magnetic Web")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldNotBe null
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Hill Giant" to 2)).error shouldBe null
        }
    }
}
