package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.dgm.cards.HaazdaSnareSquad
import com.wingedsheep.mtg.sets.definitions.wwk.cards.FeralContest
import com.wingedsheep.sdk.core.AttackMode
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * A forced block, or a tap on our own attack, is spent on a creature that could block it.
 *
 * Off a 4-player attack-left playtest (2026-12-30, game 01). Turn 23: Feral Contest named the Blight
 * Herder of a seat its caster could not attack, not the attacked seat's one untapped creature. Turn
 * 32: two Haazda Snare Squads attacking one seat tapped the creatures of another.
 */
class CombatTargetCanBlockAiTest : FunSpec({

    fun body(name: String, power: Int, toughness: Int, vararg keywords: Keyword) = card(name) {
        manaCost = "{3}"
        typeLine = "Creature — Shapeshifter"
        this.power = power
        this.toughness = toughness
        if (keywords.isNotEmpty()) keywords(*keywords)
    }

    val cards = TestCards.all + listOf(
        HaazdaSnareSquad,
        FeralContest,
        body("Test Body 1/1", 1, 1),
        body("Test Body 2/2", 2, 2),
        body("Test Body 2/4", 2, 4),
        body("Test Body 4/4", 4, 4),
        body("Test Body 4/5", 4, 5),
        body("Test Body 7/7", 7, 7),
        body("Test Flier 2/1", 2, 1, Keyword.FLYING),
        body("Test Flier 8/7", 8, 7, Keyword.FLYING),
        card("Test Nonblocker 7/7") {
            manaCost = "{3}"
            typeLine = "Creature — Shapeshifter"
            power = 7
            toughness = 7
            staticAbility { ability = CantBlock() }
        },
        card("Test Double Tapper") {
            manaCost = "{3}"
            typeLine = "Creature — Shapeshifter"
            power = 2
            toughness = 2
            triggeredAbility {
                trigger = Triggers.self.attacks()
                val (first, second) = targets(TargetObject(count = 2, filter = TargetFilter.CreatureOpponentControls))
                effect = Effects.Tap(first) then Effects.Tap(second)
            }
        },
        card("Test Upkeep Tapper") {
            manaCost = "{3}"
            typeLine = "Artifact"
            triggeredAbility {
                trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
                val creature = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.Tap(creature)
            }
        },
    )
    val registry = CardRegistry().apply { register(cards) }

    fun pod(seats: Int, mode: AttackMode = AttackMode.MULTIPLE, startingPlayer: Int = 0): Pair<GameTestDriver, List<EntityId>> {
        val driver = GameTestDriver()
        driver.registerCards(cards)
        val players = driver.initMultiplayer(
            decks = List(seats) { Deck.of("Plains" to 40) }, startingPlayer = startingPlayer, attackMode = mode,
        )
        return driver to players
    }

    fun GameTestDriver.ready(player: EntityId, vararg names: String, tapped: Boolean = false): List<EntityId> =
        names.map { name ->
            putCreatureOnBattlefield(player, name).also {
                removeSummoningSickness(it)
                if (tapped) tapPermanent(it)
            }
        }

    fun GameTestDriver.ai(player: EntityId) = AIPlayer.create(registry, player, AiProfile.LIVE)

    /** Answers every decision [player] is asked, and returns the creatures it targeted. */
    fun GameTestDriver.targetsNamed(player: EntityId): List<EntityId> {
        val named = mutableListOf<EntityId>()
        while (true) {
            val decision = pendingDecision?.takeIf { it.playerId == player } ?: return named
            val answer = ai(player).respondToDecision(state, decision)
            if (decision is ChooseTargetsDecision) named += (answer as TargetsResponse).selectedTargets.values.flatten()
            submitDecision(player, answer).error shouldBe null
        }
    }

    fun GameTestDriver.attack(player: EntityId, attackers: List<EntityId>, defender: EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        submit(DeclareAttackers(player, attackers.associateWith { defender })).error shouldBe null
    }

    test("two Snare Squads attacking one seat tap that seat's blockers, not another seat's fliers") {
        for (mode in listOf(AttackMode.LEFT, AttackMode.MULTIPLE)) withClue(mode) {
            val (driver, seats) = pod(4, mode)
            val (me, attacked, across, previous) = seats
            repeat(3) { driver.putLandOnBattlefield(me, "Plains") }
            val attackers = driver.ready(me, "Test Body 7/7", "Haazda Snare Squad", "Haazda Snare Squad", "Test Body 2/2")
            val (herder, skyspawner) = driver.ready(attacked, "Test Body 4/5", "Test Flier 2/1", "Test Body 1/1")
            driver.ready(across, "Test Body 2/2", "Test Body 2/2")
            driver.ready(previous, "Test Body 2/2", "Test Flier 8/7", "Test Body 1/1")
            driver.attack(me, attackers, attacked)
            driver.targetsNamed(me) shouldContainExactlyInAnyOrder listOf(herder, skyspawner)
        }
    }

    test("a creature that is tapped or cannot block is no blocker to tap") {
        val (driver, seats) = pod(2)
        val (me, opponent) = seats
        repeat(2) { driver.putLandOnBattlefield(me, "Plains") }
        val squad = driver.ready(me, "Haazda Snare Squad")
        driver.ready(opponent, "Test Nonblocker 7/7")
        driver.ready(opponent, "Test Flier 8/7", tapped = true)
        val blocker = driver.ready(opponent, "Test Body 2/2").single()
        driver.attack(me, squad, opponent)
        driver.targetsNamed(me) shouldBe listOf(blocker)
    }

    test("a slot that needs two targets is still filled when only one creature could block") {
        val (driver, seats) = pod(2)
        val (me, opponent) = seats
        val tapper = driver.ready(me, "Test Double Tapper")
        val both = driver.ready(opponent, "Test Nonblocker 7/7", "Test Body 2/2")
        driver.attack(me, tapper, opponent)
        driver.targetsNamed(me) shouldContainExactlyInAnyOrder both
    }

    test("control: among real blockers the best one is still tapped") {
        val (driver, seats) = pod(2)
        val (me, opponent) = seats
        repeat(2) { driver.putLandOnBattlefield(me, "Plains") }
        val squad = driver.ready(me, "Haazda Snare Squad")
        val (_, best) = driver.ready(opponent, "Test Body 2/2", "Test Body 4/5", "Test Body 1/1")
        driver.attack(me, squad, opponent)
        driver.targetsNamed(me) shouldBe listOf(best)
    }

    test("control: on an opponent's turn a tap still stops their best attacker, whether or not it can block") {
        val (driver, seats) = pod(2)
        val (me, opponent) = seats
        driver.putPermanentOnBattlefield(me, "Test Upkeep Tapper")
        val (nonblocker) = driver.ready(opponent, "Test Nonblocker 7/7", "Test Body 2/2")
        driver.passPriorityUntil(Step.UPKEEP, opponent)
        driver.targetsNamed(me) shouldBe listOf(nonblocker)
    }

    test("a teammate who blocks alongside the attacked player has blockers too, a non-attacked seat none") {
        val intents = IntentCatalog.of(registry)
        fun kept(format: Format, teams: List<List<Int>>?): List<Int> {
            val driver = GameTestDriver()
            driver.registerCards(cards)
            val seats = driver.initMultiplayer(List(4) { Deck.of("Plains" to 40) }, format = format, teams = teams)
            val attacker = driver.ready(seats[0], "Test Body 7/7")
            val bodies = listOf(2, 3).map { driver.ready(seats[it], "Test Body 2/2").single() }
            driver.attack(seats[0], attacker, seats[2])
            return TargetSelection.withoutNonBlockers(driver.state, bodies, 1, seats[0], intents).map(bodies::indexOf)
        }
        val pairs = listOf(listOf(0, 1), listOf(2, 3))
        kept(Format.TwoHeadedGiant(), pairs) shouldBe listOf(0, 1)
        kept(Format.TeamVsTeam(), pairs) shouldBe listOf(0)
        kept(Format.Standard, null) shouldBe listOf(0)
    }

    test("a tap that outlasts the combat, or a forced block that does more, is not only about blocking") {
        val creature = TargetFilter.CreatureOpponentControls.let { TargetObject(filter = it, id = "it") }
        val it = EffectTarget.BoundVariable("it")
        fun slots(effect: Effect) = TargetPolarityAnalyzer.blockerSlots(effect, listOf(creature))
        slots(Effects.Tap(it)) shouldBe setOf(0)
        slots(Effects.Tap(it) then Effects.AddCounters(CounterType.STUN, 1, it)) shouldBe emptySet()
        slots(Effects.ForceBlock(it, attacker = EffectTarget.Self)) shouldBe setOf(0)
        slots(Effects.Untap(it) then Effects.ForceBlock(it, attacker = EffectTarget.Self)) shouldBe emptySet()
        slots(Effects.Untap(it)) shouldBe emptySet()
    }

    /** The blocker the AI's own cast of Feral Contest names, with [attackedSeat]'s and [otherSeat]'s creatures as given. */
    fun contested(mode: AttackMode, seats: Int, attackedSeat: GameTestDriver.(EntityId) -> Unit, otherSeat: GameTestDriver.(EntityId) -> Unit): String {
        val (driver, players) = pod(seats, mode)
        val me = players[0]
        repeat(4) { driver.putLandOnBattlefield(me, "Forest") }
        driver.ready(me, "Test Body 4/4")
        driver.putCardInHand(me, "Feral Contest")
        driver.attackedSeat(players[1])
        if (seats > 2) driver.otherSeat(players.last())
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(4) {
            val action = driver.ai(me).chooseAction(driver.state)
            if (action is CastSpell) return driver.getCardName((action.targets[1] as ChosenTarget.Permanent).entityId)!!
            driver.submit(action).error shouldBe null
        }
        error("Feral Contest was not cast")
    }

    test("Feral Contest forces a block from the seat we may attack, not from a better creature elsewhere") {
        contested(
            AttackMode.LEFT, seats = 4,
            attackedSeat = {
                ready(it, "Test Body 2/2", tapped = true)
                ready(it, "Test Body 2/4")
            },
            otherSeat = { ready(it, "Test Body 4/5") },
        ) shouldBe "Test Body 2/4"
    }

    test("Feral Contest names an untapped creature over a better tapped one") {
        contested(
            AttackMode.MULTIPLE, seats = 2,
            attackedSeat = {
                ready(it, "Test Body 4/5", tapped = true)
                ready(it, "Test Body 2/4")
            },
            otherSeat = {},
        ) shouldBe "Test Body 2/4"
    }
})
