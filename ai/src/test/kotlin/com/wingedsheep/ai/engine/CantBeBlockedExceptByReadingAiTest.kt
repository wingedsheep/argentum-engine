package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.CombatReach
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Target creature can't be blocked this turn except by artifact creatures and/or red creatures"
 * ([com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByEffect]) — Firefright Mage. The
 * blocker filter only narrows who may block, so the readers see it as the evasion grant it is: a
 * beneficial target, [IntentTag.EVASION_GRANT], blocks denied to combat, and — since it ends this
 * turn and is spent only by an attack of ours — a window on our turn before attacks, none on theirs.
 */
class CantBeBlockedExceptByReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private val mageAbility by lazy {
        intents.definition("Firefright Mage")!!.script.activatedAbilities.single()
    }

    private fun TestGame.verdict(): TimingVerdict =
        HoldPolicy(intents, refuseUnspendableGrants = true, refuseWastedPayoffs = true).verdictFor(
            state, player1Id, "Firefright Mage",
            activation = ActivateAbility(
                player1Id, findPermanent("Firefright Mage")!!, mageAbility.id,
                listOf(ChosenTarget.Permanent(findPermanent("Hill Giant")!!)),
            ),
        )

    private fun position(activePlayer: Int) = scenario()
        .withPlayers()
        .withTurnNumber(20)
        .withActivePlayer(activePlayer)
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withCardOnBattlefield(1, "Firefright Mage")
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardInHand(1, "Mountain")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .withLandsOnBattlefield(2, "Forest", 5)
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        test("the filtered can't-be-blocked is read as an evasion grant on a creature we help") {
            val card = cardRegistry.requireCard("Firefright Mage")
            val reading = AiReadingAudit.read(card)
            withClue("$reading") { reading.readFully shouldBe true }
            TargetPolarityAnalyzer.forAbility(card, mageAbility) shouldBe listOf(TargetPolarity.BENEFICIAL)
            CardIntentAnalyzer.analyzeEffect(mageAbility.effect).tags shouldContain IntentTag.EVASION_GRANT
            CombatReach.of(mageAbility.effect) shouldContain CombatReach.BLOCK_DENIAL
        }

        test("on our turn before attacks, an untapped creature of ours is the window") {
            position(activePlayer = 1).verdict() shouldNotBe TimingVerdict.NoWindow
        }

        test("on their turn no attack of ours can be made unblockable") {
            position(activePlayer = 2).verdict() shouldBe TimingVerdict.NoWindow
        }
    }
}
