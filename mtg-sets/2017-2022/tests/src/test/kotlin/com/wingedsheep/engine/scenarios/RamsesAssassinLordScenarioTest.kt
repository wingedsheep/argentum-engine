package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.GameEndReason
import com.wingedsheep.engine.core.PlayerLostEvent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RamsesAssassinLordScenarioTest : ScenarioTestBase() {

    init {
        test("the attack record includes a declared Assassin even after it dies") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ramses, Assassin Lord")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Royal Assassin")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Royal Assassin" to 2)).error shouldBe null

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Royal Assassin")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Royal Assassin") shouldBe true
            val ramses = game.findPermanent("Ramses, Assassin Lord")!!
            val triggers = services.triggerDetector.detectTriggers(
                game.state, listOf(PlayerLostEvent(game.player2Id, GameEndReason.LIFE_ZERO))
            )
            val trigger = triggers.single { it.sourceId == ramses }
            trigger.triggerContext.triggeringPlayerId shouldBe game.player2Id
            (trigger.ability.interveningIf != null) shouldBe true
        }

        test("the attack record excludes an attack by a Bear") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ramses, Assassin Lord")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Royal Assassin")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Royal Assassin")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Royal Assassin") shouldBe true
            val ramses = game.findPermanent("Ramses, Assassin Lord")!!
            val triggers = services.triggerDetector.detectTriggers(
                game.state, listOf(PlayerLostEvent(game.player2Id, GameEndReason.LIFE_ZERO))
            )
            triggers.none { it.sourceId == ramses } shouldBe true
        }
    }
}
