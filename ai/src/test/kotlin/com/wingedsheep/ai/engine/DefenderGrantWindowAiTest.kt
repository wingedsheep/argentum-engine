package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Enchanted creature gains defender until end of turn" (Gelid Shackles) is "can't attack this turn":
 * worth its mana on the enchanted creature's controller's turn before attacks, and nothing on ours.
 */
class DefenderGrantWindowAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun position(activePlayer: Int) = scenario()
        .withPlayers()
        .withTurnNumber(20)
        .withActivePlayer(activePlayer)
        .withLandsOnBattlefield(1, "Snow-Covered Plains", 2)
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardAttachedTo(1, "Gelid Shackles", "Hill Giant")
        .withLandsOnBattlefield(2, "Mountain", 5)
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    private fun TestGame.shackles() = findPermanent("Gelid Shackles")!!

    private fun TestGame.verdict(): TimingVerdict = HoldPolicy(intents, refuseWastedPayoffs = true).verdictFor(
        state, player1Id, "Gelid Shackles",
        activation = ActivateAbility(
            player1Id, shackles(), intents.definition("Gelid Shackles")!!.script.activatedAbilities.single().id
        ),
    )

    private fun TestGame.choosesShackles(): Boolean =
        (AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state) as? ActivateAbility)?.sourceId == shackles()

    init {
        test("handing out defender reads as keeping a creature home") {
            intents.forName("Gelid Shackles")!!.tags shouldContain IntentTag.TAPPER
        }

        test("on our own turn defender on their creature buys nothing") {
            val game = position(activePlayer = 1)
            game.verdict() shouldBe TimingVerdict.NoWindow
            game.choosesShackles() shouldBe false
        }

        test("on their turn before attacks it keeps the attacker home") {
            val game = position(activePlayer = 2)
            game.verdict() shouldNotBe TimingVerdict.NoWindow
            game.choosesShackles() shouldBe true
        }
    }
}
