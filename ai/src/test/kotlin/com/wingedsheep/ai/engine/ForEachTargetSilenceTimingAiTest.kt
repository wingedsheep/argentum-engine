package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.SoulParry
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Prevent all damage one or two target creatures would deal this turn" (Soul Parry): the
 * single-target silence run once per chosen target. Like the single-target spell it needs no hold —
 * cast before any damage it could stop it changes nothing the simulation scores; cast into the
 * damage, the simulation prices what it stops — so the audit reads its timing, and the AI spends it
 * on the opposing attackers about to deal lethal damage.
 */
class ForEachTargetSilenceTimingAiTest : ScenarioTestBase() {

    init {
        test("a per-target silence reads fully, harmful to the creatures it silences") {
            TargetPolarityAnalyzer.forSpell(SoulParry) shouldBe listOf(TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(SoulParry)
            withClue("$reading") { reading.readFully shouldBe true }
        }

        test("Soul Parry silences both attackers of a lethal attack") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withActivePlayer(2)
                .withLifeTotal(1, 4)
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInHand(1, "Soul Parry")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
                .also { it.declareAttackers(mapOf("Hill Giant" to 1, "Grizzly Bears" to 1)) }
                .advanceToPriority(1, Step.DECLARE_BLOCKERS)

            val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
            val cast = withClue("chose $action") { action.shouldBeInstanceOf<CastSpell>() }
            game.state.getEntity(cast.cardId)?.get<CardComponent>()?.name shouldBe "Soul Parry"
            cast.targets.map { (it as ChosenTarget.Permanent).entityId } shouldContainExactlyInAnyOrder
                listOf(game.findPermanent("Hill Giant")!!, game.findPermanent("Grizzly Bears")!!)
        }
    }
}
