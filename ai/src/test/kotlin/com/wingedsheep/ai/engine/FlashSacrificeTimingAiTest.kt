package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have
 * been cast, … sacrifices it at the beginning of the next cleanup step" (Parapet, Mystic Veil).
 *
 * Cast that way with no fight on, the enchantment is thrown away for nothing: our next main phase
 * would have kept it.
 */
class FlashSacrificeTimingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun position(activePlayer: Int, step: Step) = scenario()
        .withPlayers()
        .withTurnNumber(6)
        .withActivePlayer(activePlayer)
        .withLandsOnBattlefield(1, "Plains", 2)
        .withCardInHand(1, "Parapet")
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Grizzly Bears")
        .build()
        .advanceToPriority(1, step)

    private fun TestGame.verdict(flash: Boolean?): TimingVerdict {
        val cast = CastSpell(player1Id, findCardsInHand(1, "Parapet").single(), useFlashSacrifice = flash)
        return HoldPolicy(intents, refuseWastedPayoffs = true).verdictFor(state, player1Id, "Parapet", cast = cast)
    }

    init {
        test("Parapet isn't flashed in for a sacrifice with no fight on") {
            withClue("our own upkeep") {
                position(1, Step.UPKEEP).verdict(flash = true) shouldBe TimingVerdict.NoWindow
            }
            withClue("their end step") {
                position(2, Step.END).verdict(flash = true) shouldBe TimingVerdict.NoWindow
            }
            withClue("our main phase, where it stays") {
                position(1, Step.PRECOMBAT_MAIN).verdict(flash = null) shouldNotBe TimingVerdict.NoWindow
            }
        }

        test("the live AI passes in its own upkeep and casts Parapet in its main phase") {
            val upkeep = position(1, Step.UPKEEP)
            val choice = AIPlayer.create(cardRegistry, upkeep.player1Id, AiProfile.LIVE).chooseAction(upkeep.state)
            withClue("chose $choice") { (choice is CastSpell) shouldBe false }
        }
    }
}
