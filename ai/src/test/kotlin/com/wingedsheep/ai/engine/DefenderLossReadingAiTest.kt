package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CombatReach
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Until end of turn, this creature loses defender and gains flying" (Manor Gargoyle, Gargoyle
 * Sentinel): losing defender is an attack opened for this turn — [CombatReach.ATTACKER], the new
 * attacker an opponent's swing back can bring — and a payoff spent only in that attack: on our
 * turn before attackers are declared, never on theirs.
 *
 * The decision it changes: the activation is refused after our attack, and left open in our first
 * main phase. (On their turn before blocks the flying it also grants can still meet a flier.)
 */
class DefenderLossReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private val gargoyle by lazy { cardRegistry.requireCard("Manor Gargoyle") }

    private val policy by lazy { HoldPolicy(intents, refuseUnspendableGrants = true) }

    private fun verdictOn(activePlayer: Int, step: Step, summoningSick: Boolean = false): TimingVerdict {
        val game = scenario()
            .withPlayers()
            .withTurnNumber(6)
            .withActivePlayer(activePlayer)
            .withCardOnBattlefield(1, "Manor Gargoyle", summoningSickness = summoningSick)
            .withLandsOnBattlefield(1, "Plains", 2)
            .withCardOnBattlefield(2, "Grizzly Bears")
            .build()
            .advanceToPriority(1, step)
        return policy.verdictFor(
            game.state, game.player1Id, "Manor Gargoyle",
            activation = ActivateAbility(
                game.player1Id, game.findPermanent("Manor Gargoyle")!!, gargoyle.script.activatedAbilities[0].id,
            ),
        )
    }

    init {
        test("losing defender reads as an attacker for combat and has a timing") {
            CombatReach.of(gargoyle.script.activatedAbilities[0]) shouldContain CombatReach.ATTACKER
            val reading = AiReadingAudit.read(gargoyle)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("the activation is open before our attack and refused after it, when sick, or at their end step") {
            withClue("in our first main phase the Gargoyle can still attack") {
                verdictOn(activePlayer = 1, step = Step.PRECOMBAT_MAIN) shouldNotBe TimingVerdict.NoWindow
            }
            withClue("a Gargoyle that entered this turn can't attack whatever it loses") {
                verdictOn(activePlayer = 1, step = Step.PRECOMBAT_MAIN, summoningSick = true) shouldBe TimingVerdict.NoWindow
            }
            withClue("in our second main phase the attack it opens is gone") {
                verdictOn(activePlayer = 1, step = Step.POSTCOMBAT_MAIN) shouldBe TimingVerdict.NoWindow
            }
            withClue("at their end step neither the attack nor the flier's block is left") {
                verdictOn(activePlayer = 2, step = Step.END) shouldBe TimingVerdict.NoWindow
            }
        }
    }
}
