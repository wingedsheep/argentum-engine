package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Permanents that spend the cards they exiled: Void Maw's free "+2/+2 until end of turn", which must
 * buy a fight, Jester's Scepter's counterspell, which only works when the card paid shares the
 * spell's name, and Shelob, Dread Weaver's reanimation out of her own pile.
 */
class ExilePileSpendingAiTest : ScenarioTestBase() {

    private fun ScenarioBuilder.libraries() = apply {
        repeat(5) { withCardInLibrary(1, "Forest"); withCardInLibrary(2, "Forest") }
    }

    /** Link every card in exile to [source], as if it had exiled them; face down and seen by [looker] when [faceDown]. */
    private fun TestGame.pile(source: String, faceDown: Boolean = false, looker: EntityId? = null): Map<String, EntityId> {
        val ids = state.getExile(player1Id) + state.getExile(player2Id)
        state = state.updateEntity(findPermanent(source)!!) { it.with(LinkedExileComponent(ids)) }
        if (faceDown) for (id in ids) state = state.updateEntity(id) {
            val hidden = it.with(FaceDownComponent)
            if (looker == null) hidden else hidden.with(RevealedToComponent.to(looker))
        }
        return ids.associateBy { state.getEntity(it)!!.get<CardComponent>()!!.name }
    }

    private fun TestGame.choose(seat: EntityId) = AIPlayer.create(cardRegistry, seat, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.activation(seat: EntityId, source: String): ActivateAbility? =
        (choose(seat) as? ActivateAbility)?.takeIf { it.sourceId == findPermanent(source) }

    private fun voidMaw(phase: Phase, step: Step, life: Int = 20) = scenario().withPlayers()
        .withTurnNumber(5)
        .withCardOnBattlefield(1, "Void Maw")
        .withCardInExile(2, "Grizzly Bears").withCardInExile(2, "Hill Giant")
        .libraries().withLifeTotal(2, life)
        .withActivePlayer(1).inPhase(phase, step).build().apply { pile("Void Maw") }

    /** The opponent's [attacker] attacks, Void Maw blocks it, and the AI has priority in the declare blockers step. */
    private fun blockWithVoidMaw(attacker: String): TestGame {
        val game = scenario().withPlayers().withTurnNumber(5)
            .withCardOnBattlefield(1, "Void Maw").withCardOnBattlefield(2, attacker)
            .withCardInExile(2, "Hill Giant").withCardInExile(2, "Gray Ogre")
            .libraries().withActivePlayer(2).inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS).build()
        game.pile("Void Maw")
        game.declareAttackers(mapOf(attacker to 1)).error.shouldBeNull()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(mapOf("Void Maw" to listOf(attacker))).error.shouldBeNull()
        game.execute(PassPriority(game.player2Id)).error.shouldBeNull()
        return game
    }

    init {
        test("Void Maw keeps its pile when the pump has no fight to win") {
            for ((phase, step) in listOf(
                Phase.PRECOMBAT_MAIN to Step.PRECOMBAT_MAIN,
                Phase.POSTCOMBAT_MAIN to Step.POSTCOMBAT_MAIN,
                Phase.ENDING to Step.END,
            )) voidMaw(phase, step).let { it.activation(it.player1Id, "Void Maw").shouldBeNull() }
        }

        test("Void Maw keeps its pile in a block it already wins") {
            // Blocking, so trample turns no extra power into damage to a player.
            val game = blockWithVoidMaw("Grizzly Bears")
            game.activation(game.player1Id, "Void Maw").shouldBeNull()
        }

        test("Void Maw spends one card to survive the block, and stops there") {
            val game = blockWithVoidMaw("Craw Wurm")
            game.execute(game.activation(game.player1Id, "Void Maw").shouldNotBeNull()).error.shouldBeNull()
            game.state.priorityPlayerId shouldBe game.player1Id
            game.activation(game.player1Id, "Void Maw").shouldBeNull()
        }

        test("Void Maw spends its whole pile when unblocked and lethal") {
            val game = voidMaw(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN, life = 8)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Void Maw" to 2)).error.shouldBeNull()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error.shouldBeNull()
            repeat(2) { game.execute(game.activation(game.player1Id, "Void Maw").shouldNotBeNull()).error.shouldBeNull() }
        }

        /** The opponent casts [spell] into the AI's Jester's Scepter with [exiled] under it. */
        fun scepter(spell: String, exiled: List<String>, seen: Boolean = true): Pair<TestGame, Map<String, EntityId>> {
            val game = scenario().withPlayers()
                .withTurnNumber(5)
                .withCardOnBattlefield(1, "Jester's Scepter")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(2, "Forest", 6)
                .withCardInHand(2, spell)
                .apply { exiled.forEach { withCardInExile(2, it) } }
                .libraries().withActivePlayer(2).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            val pile = game.pile("Jester's Scepter", faceDown = true, looker = game.player1Id.takeIf { seen })
            game.castSpell(2, spell).error.shouldBeNull()
            game.execute(PassPriority(game.player2Id)).error.shouldBeNull()
            return game to pile
        }

        test("Jester's Scepter pays with the exiled card that shares the spell's name") {
            val (game, pile) = scepter("Craw Wurm", listOf("Forest", "Grizzly Bears", "Craw Wurm", "Hill Giant"))
            val activation = game.activation(game.player1Id, "Jester's Scepter").shouldNotBeNull()
            activation.costPayment?.exiledCards shouldBe listOf(pile.getValue("Craw Wurm"))
            game.execute(activation).error.shouldBeNull()
            game.resolveStack()
            game.isOnBattlefield("Craw Wurm") shouldBe false
        }

        test("Jester's Scepter stays put when no exiled card shares the spell's name") {
            val (game, _) = scepter("Craw Wurm", listOf("Forest", "Grizzly Bears", "Hill Giant"))
            game.activation(game.player1Id, "Jester's Scepter").shouldBeNull()
        }

        test("Jester's Scepter does not act on a namesake its controller may not look at") {
            val (game, _) = scepter("Craw Wurm", listOf("Grizzly Bears", "Craw Wurm"), seen = false)
            game.activation(game.player1Id, "Jester's Scepter").shouldBeNull()
        }

        test("Shelob's pile is read as reanimation, aimed at the best card in it") {
            val shelob = cardRegistry.getCard("Shelob, Dread Weaver")!!
            AiReadingAudit.read(shelob).readFully shouldBe true
            val reanimate = shelob.script.activatedAbilities[1]
            TargetPolarityAnalyzer.forRequirements(reanimate.effect, reanimate.targetRequirements) shouldBe listOf(TargetPolarity.BENEFICIAL)
            (IntentTag.RECURSION in CardIntentAnalyzer.analyzeEffect(reanimate.effect, reanimate.targetRequirements).tags) shouldBe true
        }

        test("Shelob takes a big creature out of her pile rather than leaving it there") {
            val game = scenario().withPlayers().withTurnNumber(5)
                .withCardOnBattlefield(1, "Shelob, Dread Weaver")
                .withLandsOnBattlefield(1, "Swamp", 8)
                .withCardInExile(2, "Craw Wurm").withCardInExile(2, "Grizzly Bears")
                .libraries().withActivePlayer(1).inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
            game.pile("Shelob, Dread Weaver")
            val activation = game.activation(game.player1Id, "Shelob, Dread Weaver").shouldNotBeNull()
            activation.xValue shouldBe 6
            game.execute(activation).error.shouldBeNull()
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Craw Wurm").shouldNotBeNull()) shouldBe game.player1Id
        }

        test("Shelob grows by giving up the smallest card in her pile") {
            val game = scenario().withPlayers().withTurnNumber(5)
                .withCardOnBattlefield(1, "Shelob, Dread Weaver")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInExile(2, "Craw Wurm").withCardInExile(2, "Grizzly Bears").withCardInExile(2, "Hill Giant")
                .libraries().withActivePlayer(1).inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
            val pile = game.pile("Shelob, Dread Weaver")
            game.activation(game.player1Id, "Shelob, Dread Weaver").shouldNotBeNull()
                .costPayment?.exiledCards shouldBe listOf(pile.getValue("Grizzly Bears"))
        }
    }
}
