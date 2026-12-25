package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JasmineBorealOfTheSevenScenarioTest : ScenarioTestBase() {

    init {
        test("restricted mana casts a vanilla creature but not a mana elf") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jasmine Boreal of the Seven")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Llanowar Elves")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Jasmine Boreal of the Seven")!!
            val ability = cardRegistry.getCard("Jasmine Boreal of the Seven")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            (game.castSpell(1, "Llanowar Elves").error != null) shouldBe true
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("a creature with an ability cannot block the Bears but a vanilla creature can") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jasmine Boreal of the Seven")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            (game.declareBlockers(mapOf("Llanowar Elves" to listOf("Grizzly Bears"))).error != null) shouldBe true
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
        }
    }
}
