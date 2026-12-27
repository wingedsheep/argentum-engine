package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CombatReach
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Remove target blocking creature from combat …, then it blocks an attacking creature of your choice"
 * (`BecomeBlockingEffect`): a combat trick on either side of the table, whose attacker is picked by the
 * combat it leads to, not as a card to keep.
 */
class BecomeBlockingReadingAiTest : ScenarioTestBase() {

    /** The AI activates Balduvian Warlord on [blocker] and then has it block [attacker]. */
    private fun TestGame.warlordSends(blocker: String, attacker: String) {
        val ai = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
        val action = ai.chooseAction(state)
        withClue("chose $action") {
            action.shouldBeInstanceOf<ActivateAbility>().sourceId shouldBe findPermanent("Balduvian Warlord")
            action.targets shouldBe listOf(ChosenTarget.Permanent(findPermanent(blocker)!!))
        }
        execute(action).error shouldBe null
        resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        ai.respondToDecision(state, decision).shouldBeInstanceOf<CardsSelectedResponse>()
            .selectedCards shouldBe listOf(findPermanent(attacker)!!)
    }

    init {
        test("a creature made to block after blocks is read as reaching the fight") {
            val warlord = cardRegistry.requireCard("Balduvian Warlord")
            CombatReach.of(warlord.script.activatedAbilities.single()) shouldContain CombatReach.FIGHT
            for (name in listOf("Balduvian Warlord", "False Orders")) {
                withClue(name) { AiReadingAudit.audit(cardRegistry.requireCard(name)).shouldBeEmpty() }
            }
        }

        test("defending, our doomed blocker is moved to the attacker it beats") {
            val game = scenario().withPlayers().withActivePlayer(2)
                .withCardOnBattlefield(1, "Balduvian Warlord")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Craw Wurm" to 1, "Grizzly Bears" to 1)).error shouldBe null }
                .advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
                .also { it.declareBlockers(mapOf("Hill Giant" to listOf("Craw Wurm"))).error shouldBe null }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)
            game.warlordSends("Hill Giant", "Grizzly Bears")
        }

        test("attacking, their blocker is moved off our Bears into our Wurm") {
            val game = scenario().withPlayers().withActivePlayer(1)
                .withCardOnBattlefield(1, "Balduvian Warlord")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Llanowar Elves" to 2, "Grizzly Bears" to 2, "Craw Wurm" to 2)).error shouldBe null }
                .advanceToDeclaration(2, Step.DECLARE_BLOCKERS)
                .also { it.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)
            game.warlordSends("Hill Giant", "Craw Wurm")
        }

        test("a token created blocking a target attacker is aimed at the attacker it stops") {
            val foliage = cardRegistry.requireCard("Flash Foliage")
            TargetPolarityAnalyzer.forSpell(foliage) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.audit(foliage).shouldBeEmpty()
        }
    }
}
