package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/** How the AI reads and plays Torment's Nightmares and its cards that spend or refill a graveyard. */
class TormentNightmareAiTest : ScenarioTestBase() {

    private fun TestGame.name(id: EntityId): String = state.getEntity(id)!!.get<CardComponent>()!!.name

    private fun TestGame.graveyard(player: EntityId) = state.getGraveyard(player).map { name(it) }

    private fun TestGame.exiled(player: EntityId) = state.getExile(player).map { name(it) }

    private fun TestGame.choice() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun ScenarioBuilder.main(): TestGame {
        repeat(20) { withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Forest") }
        return build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
    }

    /** Both players pass, the AI answering each decision [answer] doesn't, until [done] holds. */
    private fun TestGame.passUntil(answer: TestGame.(PendingDecision) -> Boolean = { false }, done: TestGame.() -> Boolean) {
        var steps = 0
        while (!done()) {
            withClue("never got there") { (steps++ < 60) shouldBe true }
            val decision = state.pendingDecision
            when {
                decision == null -> execute(PassPriority(state.priorityPlayerId!!)).error shouldBe null
                !answer(decision) -> submitDecision(
                    AIPlayer.create(cardRegistry, decision.playerId, AiProfile.LIVE).respondToDecision(state, decision)
                ).error shouldBe null
            }
        }
    }

    init {
        test("False Memories' own-graveyard mill and exile leave nothing unread") {
            AiReadingAudit.read(cardRegistry.requireCard("False Memories")).readFully shouldBe true
        }

        test("life given back to the player a Nightmare drained is no lifegain of ours") {
            for (name in listOf("Laquatus's Champion", "Soul Scourge")) withClue(name) {
                val card = cardRegistry.requireCard(name)
                AiReadingAudit.read(card).readFully shouldBe true
                CardIntentAnalyzer.analyze(card).tags shouldNotContain IntentTag.LIFEGAIN
                SynergyAxes.of(card).feeds shouldNotContain SynergyAxis.LIFEGAIN
            }
        }

        test("Gravegouger's returned cards don't stock our graveyard") {
            SynergyAxes.of(cardRegistry.requireCard("Gravegouger")).feeds shouldNotContain SynergyAxis.GRAVEYARD
        }

        test("1 damage to each creature is not rated as a sweeper that kills them all") {
            // Rancid Earth adds a threshold ping to Stone Rain's effect; a real sweeper is worth far more.
            fun rate(name: String) = LimitedCardRater.heuristicRate(cardRegistry.requireCard(name))
            (rate("Rancid Earth") - rate("Stone Rain")) shouldBeLessThan 1.5
        }

        test("Gravegouger exiles the opponent's two best graveyard cards, and none of ours") {
            fun game(theirs: List<String>): TestGame {
                val builder = scenario().withPlayers()
                    .withLandsOnBattlefield(1, "Swamp", 3)
                    .withCardInHand(1, "Gravegouger")
                    .withCardInGraveyard(1, "Serra Angel")
                    .withCardInGraveyard(1, "Shock")
                theirs.forEach { builder.withCardInGraveyard(2, it) }
                val game = builder.main()
                game.castSpell(1, "Gravegouger").error shouldBe null
                game.passUntil { state.stack.isEmpty() && state.pendingDecision == null }
                return game
            }
            val both = game(listOf("Forest", "Grizzly Bears", "Roar of the Wurm", "Craw Wurm"))
            both.exiled(both.player2Id) shouldContainExactlyInAnyOrder listOf("Roar of the Wurm", "Craw Wurm")
            both.graveyard(both.player1Id) shouldContainExactlyInAnyOrder listOf("Serra Angel", "Shock")
            val ours = game(emptyList())
            ours.graveyard(ours.player1Id) shouldContainExactlyInAnyOrder listOf("Serra Angel", "Shock")
        }

        test("Shade's Form goes on our own creature, and waits when only theirs can wear it") {
            fun host(own: Boolean): String? {
                val builder = scenario().withPlayers()
                    .withLandsOnBattlefield(1, "Swamp", 3)
                    .withCardInHand(1, "Shade's Form")
                    .withCardOnBattlefield(2, "Serra Angel")
                if (own) builder.withCardOnBattlefield(1, "Craw Wurm")
                val game = builder.main()
                val target = (game.choice() as? CastSpell)?.targets?.single() as? ChosenTarget.Permanent
                return target?.let { game.name(it.entityId) }
            }
            host(own = true) shouldBe "Craw Wurm"
            host(own = false) shouldBe null
        }

        test("Ichorid is paid for with the creature card that does least in the graveyard") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Ichorid")
                .withCardInGraveyard(1, "Gravedigger")
                .withCardInGraveyard(1, "Laquatus's Champion")
                .apply { repeat(5) { withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest") } }
                .withActivePlayer(2).withPriorityPlayer(2)
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            game.passUntil { state.activePlayerId == player1Id && state.step == Step.DRAW }
            game.findPermanent("Ichorid") shouldBe game.state.getBattlefield().single()
            game.exiled(game.player1Id) shouldBe listOf("Gravedigger")
        }

        test("False Memories exiles spare cards and keeps the ones that work from the graveyard") {
            val builder = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardInHand(1, "False Memories")
            listOf("Roar of the Wurm", "Ichorid", "Serra Angel").forEach { builder.withCardInGraveyard(1, it) }
            val game = builder.main()
            game.castSpell(1, "False Memories").error shouldBe null
            game.passUntil { state.activePlayerId == player2Id }
            game.exiled(game.player1Id) shouldBe List(7) { "Mountain" }
            val kept = game.graveyard(game.player1Id)
            listOf("Roar of the Wurm", "Ichorid", "Serra Angel").forEach { kept shouldContain it }
        }

        test("Cemetery Desecrator exiles its own six-drop, not the land, when -X/-X reads the exiled card") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardInHand(1, "Cemetery Desecrator")
                .withCardInGraveyard(1, "Forest")
                .withCardInGraveyard(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Serra Angel")
                .main()
            game.castSpell(1, "Cemetery Desecrator").error shouldBe null
            game.passUntil { state.stack.isEmpty() && state.pendingDecision == null }
            game.exiled(game.player1Id) shouldBe listOf("Craw Wurm")
        }

        test("Pitchstone Wall is sacrificed for a discarded Shivan Dragon, not for a land") {
            fun sacrifices(discarded: String): Boolean {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Pitchstone Wall")
                    .withCardOnBattlefield(1, "Merfolk Looter")
                    .withLandsOnBattlefield(1, "Mountain", 6)
                    .withCardInHand(1, discarded)
                    .withCardOnBattlefield(2, "Hill Giant")
                    .main()
                val loot = cardRegistry.requireCard("Merfolk Looter").activatedAbilities.single()
                game.execute(ActivateAbility(game.player1Id, game.findPermanent("Merfolk Looter")!!, loot.id)).error shouldBe null
                var answer: Boolean? = null
                game.passUntil(answer = { decision ->
                    when (decision) {
                        is SelectCardsDecision -> submitDecision(
                            CardsSelectedResponse(decision.id, decision.options.filter { name(it) == discarded }.take(1))
                        ).error == null
                        is YesNoDecision -> {
                            val response = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).respondToDecision(state, decision)
                            answer = (response as YesNoResponse).choice
                            submitDecision(response).error == null
                        }
                        else -> false
                    }
                }) { answer != null }
                return answer!!
            }
            sacrifices("Shivan Dragon") shouldBe true
            sacrifices("Forest") shouldBe false
        }
    }
}
