package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AuntieOolCursewretchScenarioTest : ScenarioTestBase() {

    init {
        test("blighting pays ward and costs the caster one life for the entire placement") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Auntie Ool, Cursewretch")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val auntie = game.findPermanent("Auntie Ool, Cursewretch")!!
            game.castSpell(1, "Unsummon", auntie).error shouldBe null
            game.resolveStack()
            val giant = game.findPermanent("Hill Giant")!!
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 1
            game.getLifeTotal(1) shouldBe 19
            game.isInHand(2, "Auntie Ool, Cursewretch") shouldBe true
        }

        test("ward counters the spell when the caster cannot blight") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Auntie Ool, Cursewretch")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val auntie = game.findPermanent("Auntie Ool, Cursewretch")!!
            game.castSpell(1, "Unsummon", auntie).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Auntie Ool, Cursewretch") shouldBe true
            game.isInGraveyard(1, "Unsummon") shouldBe true
        }

        test("declining to blight counters the spell and leaves the creature unchanged") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Auntie Ool, Cursewretch")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val auntie = game.findPermanent("Auntie Ool, Cursewretch")!!
            game.castSpell(1, "Unsummon", auntie).error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Auntie Ool, Cursewretch") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}
