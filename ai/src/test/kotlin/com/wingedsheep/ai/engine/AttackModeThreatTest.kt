package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.evaluation.ThreatAssessment
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.AttackMode
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.maps.shouldNotBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Attack-left / attack-right (CR 803.1): only the seat that may attack us is a crack-back.
 *
 * Off a 4-player attack-left playtest (2026-12-30, game 01, turn 45): at 5 life the AI declared no
 * attack at the tapped-out seat on its left, scoring every attack as death to that seat's swing
 * back, though that seat may only attack the player on *its* left.
 */
class AttackModeThreatTest : FunSpec({

    fun vanilla(name: String, power: Int, toughness: Int, vararg keywords: Keyword) = card(name) {
        manaCost = "{3}"
        typeLine = "Creature — Shapeshifter"
        this.power = power
        this.toughness = toughness
        if (keywords.isNotEmpty()) keywords(*keywords)
    }

    val cards = TestCards.all + listOf(
        vanilla("Test Flier 2/1", 2, 1, Keyword.FLYING),
        vanilla("Test Flier 7/7", 7, 7, Keyword.FLYING),
        vanilla("Test Body 1/1", 1, 1),
        vanilla("Test Body 1/3", 1, 3),
        vanilla("Test Body 1/4", 1, 4),
        vanilla("Test Body 2/1", 2, 1),
        vanilla("Test Body 2/2", 2, 2),
        vanilla("Test Body 3/2", 3, 2),
        vanilla("Test Body 7/7", 7, 7),
    )
    val registry = CardRegistry().apply { register(cards) }

    fun pod(seats: Int, mode: AttackMode, startingPlayer: Int = 0): Pair<GameTestDriver, List<EntityId>> {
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

    fun GameState.without(player: EntityId): GameState =
        updateEntity(player) { it.with(PlayerLostComponent(LossReason.LIFE_ZERO)) }

    fun GameTestDriver.live(player: EntityId) =
        AIPlayer.create(registry, player, AiProfile.LIVE).chooseAction(state)

    val tappedOutTeam = arrayOf("Test Body 2/2", "Test Body 2/2", "Test Body 1/3", "Test Body 3/2")
    val lone = arrayOf("Test Body 1/1")

    /**
     * Who our 2/1 flier attacks, as a seat index, or null when nothing attacks. We are on 5 life and
     * have a 1/1 beside it. The seat after us holds [afterUs], all tapped, on 11 life; the seat before us [beforeUs].
     */
    fun swing(mode: AttackMode, afterUs: Array<String>, beforeUs: Array<String>): Int? {
        val (driver, seats) = pod(3, mode)
        val (me, next, previous) = seats
        val (flier, _) = driver.ready(me, "Test Flier 2/1", "Test Body 1/1")
        driver.ready(next, *afterUs, tapped = true)
        driver.ready(previous, *beforeUs)
        driver.replaceState(driver.state.withLifeTotal(me, 5).withLifeTotal(next, 11).withLifeTotal(previous, 9))
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        val attack = driver.live(me) as DeclareAttackers
        driver.submitSuccess(attack)
        if (attack.attackers.isEmpty()) return null
        return seats.indexOf(attack.attackers[flier])
    }

    test("attack left: a tapped-out seat that cannot attack us is attacked") {
        swing(AttackMode.LEFT, afterUs = tappedOutTeam, beforeUs = lone) shouldBe 1
    }

    test("control: when anyone may attack anyone, the same team keeps ours home") {
        swing(AttackMode.MULTIPLE, afterUs = tappedOutTeam, beforeUs = lone) shouldBe null
    }

    test("control, attack left: that team in the seat that does attack us still counts") {
        swing(AttackMode.LEFT, afterUs = lone, beforeUs = tappedOutTeam) shouldBe null
    }

    /**
     * The seat before us attacks with a 1/4 while we are on 8 life with one untapped 2/1. A 7/7 flier
     * waits across the table: if it may attack us, 7 life is dead to it and 8 is not, so the one life a
     * chump saves is worth the 2/1. If it may not, the chump throws a creature away for nothing.
     */
    fun blocksOneFour(mode: AttackMode): Map<EntityId, List<EntityId>> {
        val (driver, seats) = pod(4, mode, startingPlayer = 3)
        val (me, _, across, previous) = seats
        driver.ready(me, "Test Body 2/1")
        driver.ready(across, "Test Flier 7/7")
        val attacker = driver.ready(previous, "Test Body 1/4").single()
        driver.replaceState(driver.state.withLifeTotal(me, 8))
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.submitSuccess(DeclareAttackers(previous, mapOf(attacker to me)))
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        val blocks = driver.live(me) as DeclareBlockers
        driver.submitSuccess(blocks)
        return blocks.blockers
    }

    test("attack left: no chump block for fear of a flier across the table that cannot attack us") {
        blocksOneFour(AttackMode.LEFT).shouldBeEmpty()
    }

    test("control: when anyone may attack anyone, that flier makes the chump right") {
        blocksOneFour(AttackMode.MULTIPLE).shouldNotBeEmpty()
    }

    test("lethal on board is only claimed for a seat that may attack us, and follows the seats") {
        for ((mode, attackerSeat) in listOf(AttackMode.LEFT to 3, AttackMode.RIGHT to 1)) {
            for (seat in 1..3) {
                val (driver, seats) = pod(4, mode)
                driver.ready(seats[seat], "Test Body 7/7")
                val state = driver.state.withLifeTotal(seats[0], 5)
                withClue("$mode, seat $seat") {
                    ThreatAssessment.lethalOnBoardAgainst(state, state.projectedState, seats[0]) shouldBe (seat == attackerSeat)
                    PlaneswalkerThreat.expectedDamage(state, state.projectedState, seats[0]) shouldBe if (seat == attackerSeat) 7 else 0
                }
                // With the seat between us gone, the one across the table moves next to us.
                if (seat == 2) {
                    val closer = state.without(seats[attackerSeat])
                    withClue("$mode, seat $seat after an elimination") {
                        ThreatAssessment.lethalOnBoardAgainst(closer, closer.projectedState, seats[0]) shouldBe true
                    }
                }
            }
        }
    }

    test("in a team game only the neighbour on the other team is a combat threat under attack left") {
        val driver = GameTestDriver()
        driver.registerCards(cards)
        val (me, _, _, opponentBefore) = driver.initMultiplayer(
            decks = List(4) { Deck.of("Plains" to 40) },
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 1), listOf(2, 3)),
            attackMode = AttackMode.LEFT,
        )
        val sides = driver.state.sidesFor(me)!!
        // Seats: us, teammate, opponent, opponent. The last one attacks us; the third its own teammate's seat.
        driver.state.ableToAttack(sides.opponents.single(), listOf(me)) shouldBe listOf(opponentBefore)
        driver.state.attackableOpponents(me) shouldBe emptyList()
        driver.state.ableToAttack(sides.mine, sides.opponents.single()) shouldBe listOf(sides.mine[1])

        val everyone = driver.state.copy(attackMode = AttackMode.MULTIPLE)
        everyone.ableToAttack(sides.opponents.single(), listOf(me)) shouldBe sides.opponents.single()
        everyone.attackableOpponents(me) shouldBe everyone.getOpponents(me)
    }
})
