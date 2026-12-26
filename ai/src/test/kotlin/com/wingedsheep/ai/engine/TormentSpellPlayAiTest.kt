package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** How the AI reads and plays Torment's discard-X Dreams, Skullscorch, Insist and Radiate. */
class TormentSpellPlayAiTest : ScenarioTestBase() {

    private fun TestGame.choice() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.castName(): String? =
        (choice() as? CastSpell)?.let { state.getEntity(it.cardId)?.get<CardComponent>()?.name }

    init {
        test("permanents bounced together read as a bounce, graveyard cards as recursion") {
            for ((name, tag) in mapOf(
                "Turbulent Dreams" to IntentTag.REMOVAL,
                "Churning Eddy" to IntentTag.REMOVAL,
                "Paradoxical Outcome" to IntentTag.PROTECTION,
                "The Eagles Are Coming!" to IntentTag.PROTECTION,
                "Restless Dreams" to IntentTag.RECURSION,
            )) withClue(name) {
                val card = cardRegistry.requireCard(name)
                AiReadingAudit.read(card).readFully shouldBe true
                val bounceOrReturn = setOf(IntentTag.REMOVAL, IntentTag.PROTECTION, IntentTag.RECURSION)
                CardIntentAnalyzer.analyze(card).tags intersect bounceOrReturn shouldBe setOf(tag)
            }
        }

        test("returning creatures we own rates as a save, not as a bounce of theirs") {
            fun bounce(name: String, own: Boolean) = card(name) {
                manaCost = "{1}{W}"
                typeLine = "Instant"
                spell {
                    val creature = GameObjectFilter.Creature
                    target = TargetObject(filter = TargetFilter(
                        if (own) creature.withControllerPredicate(ControllerPredicate.OwnedByYou) else creature
                    ))
                    effect = Effects.Pipeline {
                        move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.HAND, Player.You))
                    }
                }
            }
            val ours = LimitedCardRater.heuristicRate(bounce("Test Rescue", own = true))
            ours shouldBeLessThan LimitedCardRater.heuristicRate(bounce("Test Unsummon", own = false))
        }

        test("Skullscorch reads as either of the branches its target picks between") {
            val card = cardRegistry.requireCard("Skullscorch")
            AiReadingAudit.read(card).readFully shouldBe true
            CardIntentAnalyzer.analyze(card).tags shouldContainExactlyInAnyOrder
                setOf(IntentTag.DAMAGE_TO_PLAYERS, IntentTag.DISCARD)
        }

        test("a full hand still considers discarding a single card to Sickening Dreams") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInHand(1, "Sickening Dreams")
                .apply { repeat(6) { withCardInHand(1, "Swamp") } }
                .withCardOnBattlefield(2, "Raging Goblin")
                .withCardOnBattlefield(2, "Mons's Goblin Raiders")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.choice().shouldBeInstanceOf<CastSpell>().xValue shouldBe 1
        }

        test("Insist is cast before the creature it shields, unless the mana doesn't cover both") {
            fun first(forests: Int) = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", forests)
                .withLandsOnBattlefield(2, "Island", 3)
                .withCardInHand(1, "Insist")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN).castName()
            first(forests = 3) shouldBe "Insist"
            first(forests = 2) shouldBe "Grizzly Bears"
        }

        fun copyOrder(spell: String, manaLand: String, target: TestGame.() -> ChosenTarget): List<String> {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, manaLand, 1)
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withCardInHand(1, spell)
                .withCardInHand(1, "Radiate")
                .withCardOnBattlefield(1, "Serra Angel")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
            game.execute(CastSpell(game.player1Id, game.findCardsInHand(1, spell).single(), listOf(game.target()))).error shouldBe null
            val original = game.state.stack.last()
            game.execute(
                CastSpell(game.player1Id, game.findCardsInHand(1, "Radiate").single(), listOf(ChosenTarget.Spell(original)))
            ).error shouldBe null
            var passes = 0
            while (game.state.pendingDecision == null && passes++ < 4) {
                game.execute(PassPriority(game.state.priorityPlayerId!!))
            }
            val decision = game.state.pendingDecision.shouldBeInstanceOf<OrderObjectsDecision>()
            val answer = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .respondToDecision(game.state, decision).shouldBeInstanceOf<OrderedResponse>()
            return answer.orderedObjects.map {
                when (it) {
                    game.player1Id -> "us"
                    game.player2Id -> "them"
                    else -> game.state.getEntity(it)!!.get<CardComponent>()!!.name
                }
            }
        }

        test("Radiate's burn copies resolve on the opponent first and on us last") {
            val order = copyOrder("Lightning Bolt", "Mountain") { ChosenTarget.Permanent(findPermanent("Grizzly Bears")!!) }
            order shouldBe listOf("them", "Craw Wurm", "Serra Angel", "Hill Giant", "us")
        }

        test("Radiate's helpful copies resolve on our creatures first") {
            val order = copyOrder("Giant Growth", "Forest") { ChosenTarget.Permanent(findPermanent("Hill Giant")!!) }
            order shouldBe listOf("Serra Angel", "Craw Wurm", "Grizzly Bears")
        }
    }
}
