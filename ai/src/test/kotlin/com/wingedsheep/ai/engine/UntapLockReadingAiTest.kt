package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A symmetric cap on how many permanents each player untaps — Stoic Angel's "players can't untap
 * more than one creature during their untap steps". Unread, its static was "abilities not
 * recognised" and the Angel read as a vanilla flier.
 */
class UntapLockReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("an untap pick helps a teammate instead of choosing a creature that cannot untap") {
            val mist = card("Mist of Stagnation")
            val locked = com.wingedsheep.sdk.dsl.card("Locked creature") {
                typeLine = "Creature — Wurm"
                power = 6
                toughness = 4
                staticAbility {
                    ability = GrantKeyword(AbilityFlag.CANT_BECOME_UNTAPPED.name, GroupFilter.source())
                }
            }
            val game = GameTestDriver().apply {
                registerCards(listOf(mist, locked, card("Forest")))
                initMultiplayer(List(4) { Deck.of("Forest" to 40) },
                    format = Format.TwoHeadedGiant(), teams = listOf(listOf(0, 1), listOf(2, 3)))
                passPriorityUntil(Step.PRECOMBAT_MAIN)
            }
            val (owner, _, player, teammate) = game.state.turnOrder
            game.putPermanentOnBattlefield(owner, mist.name)
            game.tapPermanent(game.putCreatureOnBattlefield(player, locked.name))
            val land = game.putLandOnBattlefield(teammate, "Forest")
            game.tapPermanent(land)
            game.putCardInGraveyard(player, "Forest")
            game.passPriorityUntil(Step.UPKEEP, activePlayer = player)
            // The partner has no cards in their graveyard and makes no choices.
            repeat(4) { if (game.pendingDecision == null) game.bothPass() }
            val decision = game.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe player
            val response = AIPlayer.create(game.cardRegistry, player, AiProfile.LIVE)
                .respondToDecision(game.state, decision).shouldBeInstanceOf<CardsSelectedResponse>()
            response.selectedCards shouldBe listOf(land)
        }

        test("the upkeep player untaps their own land and spends a spare pick on an untapped permanent") {
            val mist = card("Mist of Stagnation")
            AiReadingAudit.read(mist).readFully shouldBe true
            SynergyAxes.of(mist).rewards shouldContain SynergyAxis.GRAVEYARD
            val game = GameTestDriver().apply {
                registerCards(listOf(mist, card("Forest"), card("Craw Wurm")))
                initMirrorMatch(Deck.of("Forest" to 30), skipMulligans = true, startingPlayer = 0)
                passPriorityUntil(Step.PRECOMBAT_MAIN)
            }
            val enchantment = game.putPermanentOnBattlefield(game.player1, mist.name)
            val threat = game.putCreatureOnBattlefield(game.player1, "Craw Wurm")
            val land = game.putLandOnBattlefield(game.player2, "Forest")
            game.tapPermanent(threat)
            game.tapPermanent(land)
            repeat(2) { game.putCardInGraveyard(game.player2, "Forest") }
            game.passPriorityUntil(Step.UPKEEP, activePlayer = game.player2)
            game.bothPass()
            val decision = game.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player2
            val response = AIPlayer.create(game.cardRegistry, game.player2, AiProfile.LIVE)
                .respondToDecision(game.state, decision).shouldBeInstanceOf<CardsSelectedResponse>()
            response.selectedCards.toSet() shouldBe setOf(land, enchantment)
        }

        test("a symmetric untap cap reads as an untap lock") {
            CardIntentAnalyzer.analyze(card("Stoic Angel")).tags shouldContain IntentTag.UNTAP_LOCK
        }

        test("an opponents-only cap stays a tapper, and one on its controller alone is a price") {
            val opponents = CardIntentAnalyzer.staticTags(
                UntapLimitPerStep(GameObjectFilter.Creature, 1, Player.EachOpponent)
            )
            opponents shouldContain IntentTag.TAPPER
            opponents shouldNotContain IntentTag.UNTAP_LOCK
            CardIntentAnalyzer.staticTags(UntapLimitPerStep(GameObjectFilter.Creature, 1, Player.You)) shouldNotContain
                IntentTag.UNTAP_LOCK
        }

        test("the draft heuristic gives the lock a static term") {
            val terms = LimitedCardRater.explain(card("Stoic Angel")).heuristic
            withClue("terms: $terms") {
                terms.filter { it.part.startsWith("Static") }.sumOf { it.value } shouldBeGreaterThan 0.0
            }
        }
    }
}
