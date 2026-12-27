package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.CombatResolutionResponse
import com.wingedsheep.engine.core.DamageEdge
import com.wingedsheep.engine.core.DamageEdgeDirection
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.handlers.actions.decision.DecisionValidators
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.DivideCombatDamageFreely
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The AI divides an attacker's combat damage among several blockers to kill what it can
 * (CR 510.1c: divided as its controller chooses — no damage-assignment order), rather than
 * echoing the engine's lethal-in-declaration-order default.
 *
 * Self-play repro (TLA vs POR): Knight Errant (2/2) was double-blocked by a Monk token pumped to
 * 4/4 and Yuyan Archers (4/2); the AI put both points on the 4/4 and killed nothing.
 */
class CombatDamageAssignmentAiTest : FunSpec({

    fun creature(name: String, power: Int, toughness: Int) = CardDefinition.creature(
        name = name,
        manaCost = ManaCost.parse("{2}"),
        subtypes = setOf(Subtype("Human")),
        power = power,
        toughness = toughness,
    )

    val knight = creature("AI Test Knight Errant", 2, 2)
    val monk = creature("AI Test Monk", 4, 4)
    val archers = creature("AI Test Archers", 4, 2)

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(knight, monk, archers))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.advanceToCombatResolution(): CombatResolutionDecision {
        var passes = 0
        while (state.pendingDecision == null && passes++ < 50) submit(PassPriority(state.priorityPlayerId!!))
        return state.pendingDecision.shouldBeInstanceOf<CombatResolutionDecision>()
    }

    fun GameTestDriver.aiAnswer(decision: CombatResolutionDecision): CombatResolutionResponse {
        val responder = DecisionResponder(GameSimulator(cardRegistry), AIPlayer.defaultEvaluator())
        return responder.respond(state, decision, decision.playerId) as CombatResolutionResponse
    }

    fun CombatResolutionResponse.amountTo(decision: CombatResolutionDecision, source: EntityId, target: EntityId): Int {
        val edge = decision.edges.single { it.sourceId == source && it.targetId == target }
        return edges.single { it.edgeId == edge.id }.amount
    }

    test("2/2 double-blocked by a 4/4 and a 4/2 kills the 4/2 instead of chipping the 4/4") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val attacker = d.putCreatureOnBattlefield(me, knight.name)
        val bigMonk = d.putCreatureOnBattlefield(opponent, monk.name)
        val archer = d.putCreatureOnBattlefield(opponent, archers.name)
        d.removeSummoningSickness(attacker)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(attacker), opponent)
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        // The 4/4 is declared first, so the engine's default fill puts both points on it.
        d.declareBlockers(opponent, linkedMapOf(bigMonk to listOf(attacker), archer to listOf(attacker)))

        val decision = d.advanceToCombatResolution()
        decision.playerId shouldBe me
        decision.edges.single { it.sourceId == attacker && it.targetId == bigMonk }.amount shouldBe 2

        val answer = d.aiAnswer(decision)
        answer.amountTo(decision, attacker, archer) shouldBe 2
        answer.amountTo(decision, attacker, bigMonk) shouldBe 0

        d.submitDecision(me, answer).error shouldBe null
        d.findPermanent(opponent, archers.name) shouldBe null
        d.findPermanent(opponent, monk.name) shouldBe bigMonk
    }

    test("deathtouch trampler gives each blocker one point and tramples over the rest") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val trampler = d.putCreatureOnBattlefield(me, "Deathtouch Trampler")      // 3/3 deathtouch, trample
        val courser = d.putCreatureOnBattlefield(opponent, "Centaur Courser")     // 3/3
        val lions = d.putCreatureOnBattlefield(opponent, "Savannah Lions")        // 1/1
        d.removeSummoningSickness(trampler)
        val lifeBefore = d.getLifeTotal(opponent)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(trampler), opponent)
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(opponent, linkedMapOf(courser to listOf(trampler), lions to listOf(trampler)))

        val decision = d.advanceToCombatResolution()
        val answer = d.aiAnswer(decision)
        answer.amountTo(decision, trampler, courser) shouldBe 1
        answer.amountTo(decision, trampler, lions) shouldBe 1
        val drain = decision.edges.single { it.sourceId == trampler && it.isTrampleDrain }
        drain.direction shouldBe DamageEdgeDirection.ATTACKER_TO_PLAYER
        answer.edges.single { it.edgeId == drain.id }.amount shouldBe 1

        d.submitDecision(me, answer).error shouldBe null
        d.findPermanent(opponent, "Centaur Courser") shouldBe null
        d.findPermanent(opponent, "Savannah Lions") shouldBe null
        d.getLifeTotal(opponent) shouldBe lifeBefore - 1
    }

    test("a trampler that cannot bring every blocker to lethal sends nothing to the player and kills what it can") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val beast = d.putCreatureOnBattlefield(me, "Trample Beast")              // 5/5 trample
        val bigMonk = d.putCreatureOnBattlefield(opponent, monk.name)            // 4/4
        val courser = d.putCreatureOnBattlefield(opponent, "Centaur Courser")    // 3/3
        d.removeSummoningSickness(beast)
        val lifeBefore = d.getLifeTotal(opponent)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(beast), opponent)
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(opponent, linkedMapOf(courser to listOf(beast), bigMonk to listOf(beast)))

        val decision = d.advanceToCombatResolution()
        val answer = d.aiAnswer(decision)
        // 7 toughness across the blockers: no trample damage is legal, so kill the more valuable 4/4.
        answer.amountTo(decision, beast, bigMonk) shouldBe 4
        val drain = decision.edges.single { it.sourceId == beast && it.isTrampleDrain }
        answer.edges.single { it.edgeId == drain.id }.amount shouldBe 0

        d.submitDecision(me, answer).error shouldBe null
        d.findPermanent(opponent, monk.name) shouldBe null
        d.getLifeTotal(opponent) shouldBe lifeBefore
    }
    test("dividing an attacker's free damage among our own side under banding loses as little as possible") {
        val divider = CardDefinition.creature(
            name = "AI Test Divider", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Orgg")),
            power = 4, toughness = 4, script = CardScript.permanent(staticAbilities = listOf(DivideCombatDamageFreely())),
        )
        val bander = CardDefinition.creature(
            name = "AI Test Bander", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Human")),
            power = 1, toughness = 1, keywords = setOf(Keyword.BANDING),
        )
        fun answer(life: Int, wall: Boolean): Pair<List<EntityId>, Map<EntityId, Int>> {
            val d = driver()
            d.registerCards(listOf(divider, bander, creature("AI Test Wall", 0, 5)))
            val me = d.activePlayer!!
            val opponent = d.getOpponent(me)
            d.setLifeTotal(opponent, life)
            val attacker = d.putCreatureOnBattlefield(me, divider.name)
            val blocker = d.putCreatureOnBattlefield(opponent, bander.name)
            val other = d.putCreatureOnBattlefield(opponent, if (wall) "AI Test Wall" else archers.name)
            d.removeSummoningSickness(attacker)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, listOf(attacker), opponent)
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            d.declareBlockers(opponent, mapOf(blocker to listOf(attacker)))
            var passes = 0
            while (d.state.pendingDecision == null && passes++ < 50) d.submit(PassPriority(d.state.priorityPlayerId!!))
            val decision = d.state.pendingDecision.shouldBeInstanceOf<DistributeDecision>()
            decision.playerId shouldBe opponent
            val response = DecisionResponder(GameSimulator(d.cardRegistry), AIPlayer.defaultEvaluator())
                .respond(d.state, decision, opponent) as DistributionResponse
            d.submitDecision(opponent, response).error shouldBe null
            return listOf(blocker, other, opponent) to response.distribution.filterValues { it > 0 }
        }
        answer(life = 20, wall = true).let { (ids, dealt) -> dealt shouldBe mapOf(ids[1] to 4) }
        answer(life = 20, wall = false).let { (ids, dealt) -> dealt shouldBe mapOf(ids[2] to 4) }
        answer(life = 4, wall = false).let { (ids, dealt) -> dealt shouldBe mapOf(ids[0] to 4) }
    }

    test("a freely divided attacker's damage is taken ourselves only when the rest of the combat leaves us alive") {
        val divider = CardDefinition.creature(
            name = "AI Test Big Divider", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Orgg")),
            power = 6, toughness = 6, script = CardScript.permanent(staticAbilities = listOf(DivideCombatDamageFreely())),
        )
        val quickDivider = CardDefinition.creature(
            name = "AI Test Quick Divider", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Orgg")),
            power = 6, toughness = 6, keywords = setOf(Keyword.FIRST_STRIKE),
            script = CardScript.permanent(staticAbilities = listOf(DivideCombatDamageFreely())),
        )
        val infectious = CardDefinition.creature(
            name = "AI Test Infectious Divider", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Orgg")),
            power = 6, toughness = 6, keywords = setOf(Keyword.INFECT),
            script = CardScript.permanent(staticAbilities = listOf(DivideCombatDamageFreely())),
        )
        val bander = CardDefinition.creature(
            name = "AI Test Small Bander", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Human")),
            power = 1, toughness = 1, keywords = setOf(Keyword.BANDING),
        )
        val infecter = CardDefinition.creature(
            name = "AI Test Infecter", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Phyrexian")),
            power = 3, toughness = 3, keywords = setOf(Keyword.INFECT),
        )
        /** Whether the AI at [life] takes the six itself, with [beside] unblocked. */
        fun soaks(life: Int, beside: CardDefinition?, attacking: CardDefinition = divider, poison: Int = 0, shield: String? = null): Boolean {
            val d = driver()
            d.registerCards(listOf(divider, quickDivider, infectious, bander, infecter, creature("AI Test Ogre", 3, 3), com.wingedsheep.mtg.sets.definitions.lea.cards.Lich))
            val me = d.activePlayer!!
            val opponent = d.getOpponent(me)
            val attackers = listOfNotNull(attacking, beside).map { d.putCreatureOnBattlefield(me, it.name) }
            val blocker = d.putCreatureOnBattlefield(opponent, bander.name)
            repeat(8) { d.putPermanentOnBattlefield(opponent, "Forest") }
            shield?.let { d.putPermanentOnBattlefield(opponent, it) }
            d.setLifeTotal(opponent, life)
            if (poison > 0) d.replaceState(d.state.updateEntity(opponent) {
                it.with(CountersComponent().withAdded(CounterType.POISON, poison))
            })
            attackers.forEach(d::removeSummoningSickness)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, attackers, opponent)
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            d.declareBlockers(opponent, mapOf(blocker to listOf(attackers.first())))
            var passes = 0
            while (d.state.pendingDecision == null && passes++ < 50) d.submit(PassPriority(d.state.priorityPlayerId!!))
            val decision = d.state.pendingDecision.shouldBeInstanceOf<DistributeDecision>()
            decision.playerId shouldBe opponent
            val response = DecisionResponder(GameSimulator(d.cardRegistry), AIPlayer.defaultEvaluator())
                .respond(d.state, decision, opponent) as DistributionResponse
            return response.distribution.filterValues { it > 0 } == mapOf(opponent to 6)
        }
        val ogre = creature("AI Test Ogre", 3, 3)
        withClue("6 of 8") { soaks(8, null) shouldBe true }
        withClue("6 + 3 of 8") { soaks(8, ogre) shouldBe false }
        withClue("6 + 3 of 10") { soaks(10, ogre) shouldBe true }
        withClue("first strike 6, then 3, of 8") { soaks(8, ogre, quickDivider) shouldBe false }
        withClue("the other's three are poison, not life") { soaks(8, infecter) shouldBe true }
        withClue("plain damage at nine poison") { soaks(8, null, poison = 9) shouldBe true }
        withClue("infectious damage at four poison") { soaks(20, null, infectious, poison = 4) shouldBe false }
        withClue("Lich turns it into six sacrifices") { soaks(0, null, shield = "Lich") shouldBe false }
    }

    test("the division the other player makes first never has the AI's own refused, whoever holds the trampler") {
        val trampler = CardDefinition.creature("AI Test Trampler", ManaCost.parse("{2}"), setOf(Subtype("Beast")), 5, 5, keywords = setOf(Keyword.TRAMPLE))
        val shared = CardDefinition.creature(
            name = "AI Test Shared Wall", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Wall")), power = 0, toughness = 3,
            script = CardScript.permanent(staticAbilities = listOf(CanBlockAnyNumber())),
        )
        val bander = CardDefinition.creature("AI Test Band Wall", ManaCost.parse("{2}"), setOf(Subtype("Wall")), 2, 5, keywords = setOf(Keyword.BANDING))
        val d = driver()
        d.registerCards(listOf(trampler, shared, bander, creature("AI Test Beside", 3, 3)))
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val (over, beside) = listOf(trampler.name, "AI Test Beside").map { d.putCreatureOnBattlefield(me, it) }
        val (wall, band) = listOf(shared.name, bander.name).map { d.putCreatureOnBattlefield(opponent, it) }
        listOf(over, beside).forEach(d::removeSummoningSickness)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(over, beside), opponent)
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(opponent, mapOf(wall to listOf(over, beside), band to listOf(beside)))
        var decision: CombatResolutionDecision? = d.advanceToCombatResolution()
        var asked = 0
        while (decision != null) {
            asked++
            d.submitDecision(decision.playerId, d.aiAnswer(decision)).error shouldBe null
            decision = d.state.pendingDecision as? CombatResolutionDecision
        }
        asked shouldBe 2
        d.getLifeTotal(opponent) shouldBe 18
    }

    test("a trampler sends everything past a blocker that a deathtouch attacker beside it takes care of") {
        fun trampledFor(besideKeywords: Set<Keyword>, tramplerKeywords: Set<Keyword> = emptySet()): Int {
            val trampler = CardDefinition.creature(
                "AI Test Trampler", ManaCost.parse("{2}"), setOf(Subtype("Beast")), 5, 5, keywords = tramplerKeywords + Keyword.TRAMPLE)
            val beside = CardDefinition.creature("AI Test Snake", ManaCost.parse("{2}"), setOf(Subtype("Snake")), 1, 1, keywords = besideKeywords)
            val shared = CardDefinition.creature(
                name = "AI Test Shared Wall", manaCost = ManaCost.parse("{2}"), subtypes = setOf(Subtype("Wall")), power = 0, toughness = 3,
                script = CardScript.permanent(staticAbilities = listOf(CanBlockAnyNumber())),
            )
            val d = driver()
            d.registerCards(listOf(trampler, beside, shared))
            val me = d.activePlayer!!
            val opponent = d.getOpponent(me)
            // The trampler comes first on the board, so the snake's damage must be counted ahead of it.
            val attackers = listOf(trampler, beside).map { d.putCreatureOnBattlefield(me, it.name) }
            val wall = d.putCreatureOnBattlefield(opponent, shared.name)
            attackers.forEach(d::removeSummoningSickness)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, attackers, opponent)
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            d.declareBlockers(opponent, mapOf(wall to attackers))
            val decision = d.advanceToCombatResolution()
            d.submitDecision(me, d.aiAnswer(decision)).error shouldBe null
            d.findPermanent(opponent, shared.name) shouldBe null
            return 20 - d.getLifeTotal(opponent)
        }
        withClue("deathtouch beside it") { trampledFor(setOf(Keyword.DEATHTOUCH)) shouldBe 5 }
        withClue("one ordinary damage beside it") { trampledFor(emptySet()) shouldBe 3 }
        withClue("ordinary damage beside a deathtouch trampler") { trampledFor(emptySet(), setOf(Keyword.DEATHTOUCH)) shouldBe 4 }
    }

    test("trampling over a planeswalker takes its loyalty and sends the rest to its controller") {
        val trampler = CardDefinition.creature(
            "AI Test Walker Trampler", ManaCost.parse("{2}"), setOf(Subtype("Dinosaur")), 7, 7,
            keywords = setOf(Keyword.TRAMPLE, Keyword.TRAMPLE_OVER_PLANESWALKERS))
        val jace = CardDefinition.planeswalker("AI Test Jace", ManaCost.parse("{3}"), setOf(Subtype("Jace")), startingLoyalty = 3)
        val d = driver()
        d.registerCards(listOf(trampler, jace))
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val attacker = d.putCreatureOnBattlefield(me, trampler.name)
        val walker = d.putPermanentOnBattlefield(opponent, jace.name)
        d.addComponent(walker, CountersComponent().withAdded(CounterType.LOYALTY, 3))
        val blocker = d.putCreatureOnBattlefield(opponent, knight.name)
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, mapOf(attacker to walker)).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(opponent, mapOf(blocker to listOf(attacker)))
        val decision = d.advanceToCombatResolution()
        val answer = d.aiAnswer(decision)
        listOf(blocker, walker, opponent).map { answer.amountTo(decision, attacker, it) } shouldBe listOf(2, 3, 2)
        d.submitDecision(me, answer).error shouldBe null
        d.getLifeTotal(opponent) shouldBe 18
    }

    test("a plan the engine would refuse gives way to the board's own amounts") {
        // One source split between two choosers: no board has it, and the planner's budget for it is short.
        val (me, other) = EntityId("me") to EntityId("other")
        val (source, first, second) = Triple(EntityId("source"), EntityId("first"), EntityId("second"))
        fun edge(target: EntityId, amount: Int, by: EntityId) = DamageEdge(
            id = "$source->$target", sourceId = source, targetId = target, direction = DamageEdgeDirection.ATTACKER_TO_BLOCKER,
            amount = amount, maximum = 5, lethal = 3, orderConstrained = true, isTrampleDrain = false, editableBy = by,
        )
        val decision = CombatResolutionDecision(
            id = "board", playerId = me, prompt = "", context = DecisionContext(phase = DecisionPhase.COMBAT), firstStrike = false,
            attackers = emptyList(), blockers = emptyList(), defenders = emptyList(),
            edges = listOf(edge(first, 5, me), edge(second, 2, other)),
        )
        val plan = CombatDamagePlanner.plan(decision, me, controllerOf = { me }, value = { 1.0 })
        DecisionValidators.validate(decision, plan) shouldBe null
        plan.edges.map { it.amount } shouldBe listOf(5, 2)
    }
})
