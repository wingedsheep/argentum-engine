package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CounterThresholds
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.insight.AiDecisionInsight
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.blb.cards.EssenceChanneler
import com.wingedsheep.mtg.sets.definitions.dsk.cards.Chainsaw
import com.wingedsheep.mtg.sets.definitions.eoe.cards.LumenClassFrigate
import com.wingedsheep.mtg.sets.definitions.eoe.cards.TheEternityElevator
import com.wingedsheep.mtg.sets.definitions.eoe.cards.WarmakerGunship
import com.wingedsheep.mtg.sets.definitions.sos.cards.RubbleRouser
import com.wingedsheep.mtg.sets.definitions.tdm.cards.StadiumHeadliner
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * The AI reads Station's charge thresholds ([CounterThresholds]).
 *
 * The player report (2026-12-01): with a Warmaker Gunship already at 8 charge and a fresh one
 * beside it, the engine AI tapped Rubble Rouser to charge the *full* ship, then Stadium Headliner
 * (5 power) onto the fresh one, and then had to tap the stationed 4/3 flyer to finish it — when
 * Rouser and Headliner make exactly 6. The board below is that turn.
 */
class StationThresholdAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun TestGame.counters(id: EntityId, type: CounterType, n: Int) {
        if (n == 0) return
        state = state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withCounters(type, n))
        }
    }

    private fun TestGame.name(id: EntityId) = state.getEntity(id)?.get<CardComponent>()?.name

    /** Seat 1: a Gunship at 8 charge, one at [freshCharge], a 1/4 Rouser and a 5/1 Headliner; seat 2 a 7/6. */
    private fun board(freshCharge: Int): Triple<TestGame, EntityId, EntityId> {
        val game = scenario().withPlayers()
            .withRngSeed(20261201L)
            .withActivePlayer(1)
            .withLifeTotal(1, 18)
            .withLifeTotal(2, 28)
            .withCardOnBattlefield(1, "Stadium Headliner")
            .withCardAttachedTo(1, "Chainsaw", "Stadium Headliner")
            .withCardOnBattlefield(1, "Rubble Rouser")
            .withCardOnBattlefield(1, "Warmaker Gunship")
            .apply { repeat(3) { withCardOnBattlefield(1, "Mountain", tapped = true) } }
            .withLandsOnBattlefield(2, "Plains", 6)
            .apply { repeat(8) { withCardInLibrary(1, "Mountain"); withCardInLibrary(2, "Plains") } }
            .withCardOnBattlefield(1, "Warmaker Gunship", summoningSickness = true, enteredThisTurn = true)
            .withCardOnBattlefield(2, "Essence Channeler")
            .build()
        val (stationed, fresh) = game.findPermanents("Warmaker Gunship")
        game.counters(stationed, CounterType.CHARGE, 8)
        game.counters(fresh, CounterType.CHARGE, freshCharge)
        game.counters(game.findPermanent("Chainsaw")!!, CounterType.REV, 4)
        game.counters(game.findPermanent("Essence Channeler")!!, CounterType.PLUS_ONE_PLUS_ONE, 5)
        return Triple(game.advanceToPriority(1, Step.PRECOMBAT_MAIN), stationed, fresh)
    }

    private fun TestGame.stationOffer(ship: EntityId): LegalAction =
        services.legalActionEnumerator.enumerate(state, player1Id, EnumerationMode.ACTIONS_ONLY)
            .first { (it.action as? ActivateAbility)?.sourceId == ship }

    private fun TestGame.tappedFor(ship: EntityId): List<String?> {
        val offer = stationOffer(ship)
        val paid = SelectionCostPayment.withPlainCosts(state, offer, offer.action, intents) as ActivateAbility
        return paid.costPayment!!.tappedPermanents.map { name(it) }
    }

    init {
        cardRegistry.register(
            listOf(WarmakerGunship, StadiumHeadliner, RubbleRouser, Chainsaw, EssenceChanneler, TheEternityElevator, LumenClassFrigate)
        )

        test("a Spacecraft's charge is read as its thresholds, and one that counts its charge is left alone") {
            val gunship = cardRegistry.getCard("Warmaker Gunship")!!
            CounterThresholds.reading(gunship, gunship.script.activatedAbilities.single())!!.thresholds shouldContainExactly listOf(6)

            // The Eternity Elevator spends its charge as mana ("add X mana, where X is the number of
            // charge counters"), so a counter past 20 is not worthless there.
            val elevator = cardRegistry.getCard("The Eternity Elevator")!!
            elevator.script.activatedAbilities
                .mapNotNull { CounterThresholds.reading(elevator, it) }.firstOrNull().shouldBeNull()
        }

        test("a two-threshold Spacecraft aims at the next threshold and is idle only past the last") {
            val frigate = cardRegistry.getCard("Lumen-Class Frigate")!!
            val reading = frigate.script.activatedAbilities.firstNotNullOf { CounterThresholds.reading(frigate, it) }
            reading.thresholds shouldContainExactly listOf(2, 12)

            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lumen-Class Frigate")
                .apply { repeat(4) { withCardInLibrary(1, "Mountain"); withCardInLibrary(2, "Plains") } }
                .build()
            val ship = game.findPermanent("Lumen-Class Frigate")!!
            CounterThresholds.shortfall(game.state, ship, reading) shouldBe CounterThresholds.Shortfall(toNext = 2, toLast = 12)
            game.counters(ship, CounterType.CHARGE, 5)
            CounterThresholds.shortfall(game.state, ship, reading) shouldBe CounterThresholds.Shortfall(toNext = 7, toLast = 7)
            game.counters(ship, CounterType.CHARGE, 12)
            CounterThresholds.shortfall(game.state, ship, reading) shouldBe CounterThresholds.Shortfall(toNext = 0, toLast = 0)
        }

        test("six short, no creature reaches alone: the biggest power is tapped, not the cheapest body") {
            val (game, _, fresh) = board(freshCharge = 0)
            game.tappedFor(fresh) shouldContainExactly listOf("Stadium Headliner")
        }

        test("one short: the cheapest creature that reaches is tapped, and the stationed flyer stays up") {
            val (game, _, fresh) = board(freshCharge = 5)
            game.tappedFor(fresh) shouldContainExactly listOf("Rubble Rouser")
        }

        test("a ship past its last threshold is not charged, in the decision or in a playout") {
            val (game, stationed, _) = board(freshCharge = 0)
            val offer = game.stationOffer(stationed)
            CounterThresholds.idle(game.state, offer.action, intents) shouldBe true
            CounterThresholds.idle(game.state, game.stationOffer(game.findPermanents("Warmaker Gunship")[1]).action, intents) shouldBe false

            val captured = mutableListOf<AiDecisionInsight>()
            AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE, insightSink = { _, i -> captured += i })
                .chooseAction(game.state)
            val dropped = captured.last().options.filter { it.note?.contains("past its last counter threshold") == true }
            withClue("options: ${captured.last().options.map { it.label to it.note }}") { dropped.size shouldBe 1 }

            val evaluator = com.wingedsheep.ai.engine.evaluation.EvaluationWeights.DEFAULT.toEvaluator()
            val policy = com.wingedsheep.ai.engine.rollout.PlayoutPolicy(
                CombatAdvisor(GameSimulator(cardRegistry), evaluator, cardRegistry), intents,
            )
            var charged = 0
            (1L..64L).forEach { seed ->
                val (action, _) = policy.decide(game.state, game.player1Id, com.wingedsheep.sdk.model.GameRng(seed)) {
                    services.legalActionEnumerator.enumerate(game.state, game.player1Id, EnumerationMode.ACTIONS_ONLY)
                }
                val source = (action as? ActivateAbility)?.sourceId ?: return@forEach
                if (game.name(source) == "Warmaker Gunship") charged++
                withClue("seed $seed") { source shouldNotBe stationed }
            }
            // The fresh ship is still sampled, so the loop above is about the stationed one.
            withClue("playouts that charged the fresh ship") { (charged > 0) shouldBe true }
        }

        test("played through, the fresh ship is stationed without charging the full one or tapping it") {
            val (game, stationed, fresh) = board(freshCharge = 0)
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
            val log = mutableListOf<String>()
            repeat(6) {
                if (game.state.step != Step.PRECOMBAT_MAIN) return@repeat
                val action = ai.chooseAction(game.state) as? ActivateAbility ?: return@repeat
                log += "${game.name(action.sourceId)}#${action.sourceId} <- ${action.costPayment?.tappedPermanents?.map { game.name(it) }}"
                withClue(log) { action.sourceId shouldNotBe stationed }
                game.execute(action)
                game.resolveStack()
            }
            withClue(log) {
                game.state.getEntity(fresh)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 6
                game.state.getEntity(stationed)?.has<TappedComponent>() shouldBe false
                game.state.getEntity(stationed)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 8
            }
        }
    }
}
