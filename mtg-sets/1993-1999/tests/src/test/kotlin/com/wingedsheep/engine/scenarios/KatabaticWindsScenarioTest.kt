package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class KatabaticWindsScenarioTest : ScenarioTestBase() {
    init {
        test("forbids the tap symbol on flyers including mana abilities but leaves other costs available") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Katabatic Winds")
                .withCardOnBattlefield(1, "Birds of Paradise")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Rainbow Efreet")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val sources = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id)
                .mapNotNull { (it.action as? ActivateAbility)?.sourceId }
            (game.findPermanent("Birds of Paradise")!! in sources) shouldBe false
            (game.findPermanent("Llanowar Elves")!! in sources) shouldBe true
            (game.findPermanent("Rainbow Efreet")!! in sources) shouldBe true
        }

        test("creatures with flying can't attack or block") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Katabatic Winds")
                .withCardOnBattlefield(1, "Air Elemental")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Air Elemental" to 2)).error shouldNotBe null
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Serra Angel" to listOf("Hill Giant"))).error shouldNotBe null
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
        }
    }
}
