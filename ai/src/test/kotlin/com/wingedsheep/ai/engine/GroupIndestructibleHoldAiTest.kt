package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HoldPolicy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TimingVerdict
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Creatures you control gain indestructible until end of turn" is spent only if one of them would be
 * destroyed before cleanup. Unbreakable Formation's addendum ("if you cast this spell during your main
 * phase, put a +1/+1 counter on each of those creatures") is the exception: cast in our main phase it
 * buys something that lasts, so it isn't held there.
 */
class GroupIndestructibleHoldAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun game(activePlayer: Int, step: Step, spell: String, attack: Boolean = false) = scenario().withPlayers()
        .withActivePlayer(activePlayer)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(1, spell)
        .withLandsOnBattlefield(1, "Plains", 3)
        .withCardInHand(2, "Murder")
        .withLandsOnBattlefield(2, "Swamp", 3)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Swamp")
        .build().let { game ->
            if (!attack) return@let game.advanceToPriority(activePlayer, step)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game
        }

    private fun verdict(game: TestGame, spell: String): TimingVerdict =
        HoldPolicy(intents, refuseUnspendableGrants = true).verdictFor(
            game.state, game.player1Id, spell,
            cast = CastSpell(game.player1Id, game.findCardsInHand(1, spell).first()),
        )

    init {
        test("held on an empty stack, and answers Murder") {
            val game = game(activePlayer = 2, Step.PRECOMBAT_MAIN, "Unbreakable Formation")
            verdict(game, "Unbreakable Formation") shouldBe TimingVerdict.NoWindow

            game.castSpell(2, "Murder", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            verdict(game, "Unbreakable Formation") shouldNotBe TimingVerdict.NoWindow
        }

        test("the addendum makes our own main phase a window; a card without one is still held there") {
            withClue("the counters and vigilance are live") {
                verdict(game(1, Step.PRECOMBAT_MAIN, "Unbreakable Formation"), "Unbreakable Formation") shouldBe
                    TimingVerdict.Neutral
            }
            verdict(game(1, Step.PRECOMBAT_MAIN, "Flawless Maneuver"), "Flawless Maneuver") shouldBe TimingVerdict.NoWindow
        }

        test("a creature of ours in a fight is a window") {
            val game = game(1, Step.DECLARE_ATTACKERS, "Flawless Maneuver", attack = true)
            verdict(game, "Flawless Maneuver") shouldNotBe TimingVerdict.NoWindow
        }

        test("a spell that also leaves something behind isn't held for the shield") {
            val bodies = game(2, Step.PRECOMBAT_MAIN, "Rootborn Defenses")
            verdict(bodies, "Rootborn Defenses") shouldBe TimingVerdict.Neutral
        }

        test("a shield over permanents answers removal aimed at a noncreature one") {
            val game = scenario().withPlayers()
                .withActivePlayer(2)
                .withCardOnBattlefield(1, "Renegade Map")
                .withCardInHand(1, "Heroic Intervention")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInHand(2, "Shatter")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Mountain")
                .build().advanceToPriority(2, Step.PRECOMBAT_MAIN)
            game.castSpell(2, "Shatter", game.findPermanent("Renegade Map")!!).error shouldBe null
            verdict(game, "Heroic Intervention") shouldNotBe TimingVerdict.NoWindow
        }

        test("The One Ring's protection from everything is protection") {
            val ring = cardRegistry.getCard("The One Ring")!!
            CardIntentAnalyzer.analyze(ring).tags shouldContain IntentTag.PROTECTION
        }
    }
}
