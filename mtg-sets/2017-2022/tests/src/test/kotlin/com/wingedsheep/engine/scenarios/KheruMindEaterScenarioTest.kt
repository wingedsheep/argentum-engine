package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class KheruMindEaterScenarioTest : ScenarioTestBase() {
    init {
        test("a face-down card chosen by the damaged player leaves their hand") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kheru Mind-Eater")
                .withCardInHand(2, "Hill Giant")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Kheru Mind-Eater" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
            game.handSize(2) shouldBe 0
        }

        test("only the Mind-Eater's controller sees the card, and may cast it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kheru Mind-Eater")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(2, "Hill Giant")
                .build()
            val giant = game.findCardsInHand(2, "Hill Giant").single()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Kheru Mind-Eater" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.resolveStack()

            game.state.getEntity(giant)!!.has<FaceDownComponent>() shouldBe true
            game.getClientState(1).cards[giant]!!.revealedName shouldBe "Hill Giant"
            game.getClientState(2).cards[giant]?.revealedName shouldBe null

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpellFromExile(2, "Hill Giant").error shouldNotBe null
            val cast = game.getLegalActions(1).single { (it.action as? CastSpell)?.cardId == giant }
            game.execute(cast.action).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(giant) shouldBe game.player1Id
        }
    }
}
