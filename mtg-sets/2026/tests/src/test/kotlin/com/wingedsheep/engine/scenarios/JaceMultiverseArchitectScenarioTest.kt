package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JaceMultiverseArchitectScenarioTest : ScenarioTestBase() {

    init {
        test("declining the payment protects Jace but leaves its controller open") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Jace, Multiverse Architect")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val question = game.state.pendingDecision as YesNoDecision
            question.playerId shouldBe game.player1Id

            game.answerYesNo(false).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            val attack = game.declareAttackersWithPermanentTargets(permanentAttackers = mapOf("Grizzly Bears" to "Jace, Multiverse Architect"))
            (attack.error != null) shouldBe true
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
        }

        test("the active opponent can pay once to attack Jace") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Jace, Multiverse Architect")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val question = game.state.pendingDecision as YesNoDecision
            question.playerId shouldBe game.player1Id

            game.answerYesNo(true).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.findPermanents("Forest").count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 2
            game.declareAttackersWithPermanentTargets(permanentAttackers = mapOf("Grizzly Bears" to "Jace, Multiverse Architect")).error shouldBe null
        }

        test("the minus ability trades another creature for the next matching permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jace, Multiverse Architect")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Island")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val source = game.findPermanent("Jace, Multiverse Architect")!!
            val ability = cardRegistry.getCard("Jace, Multiverse Architect")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Permanent(bears)))).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.librarySize(1) shouldBe 1
        }
    }
}
