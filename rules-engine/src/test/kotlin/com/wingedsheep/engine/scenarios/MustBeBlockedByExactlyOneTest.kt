package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

/**
 * `MustBeBlocked(quota = BlockerQuota.EXACTLY_ONE)`: "must be blocked by exactly one creature if
 * able". It is a requirement (CR 509.1c), so a second blocker breaks it, but it yields where one
 * blocker is impossible or where obeying it would cost more requirements than it adds.
 */
class MustBeBlockedByExactlyOneTest : FunSpec({

    fun warrior(name: String, vararg keywords: Keyword, quotas: List<BlockerQuota>, blockers: GameObjectFilter? = null) =
        card(name) {
            typeLine = "Creature — Cat Warrior"
            power = 3
            toughness = 3
            keywords(*keywords)
            quotas.forEach { q -> staticAbility { ability = MustBeBlocked(quota = q, blockers = blockers) } }
        }

    val duelist = warrior("Test Duelist", quotas = listOf(BlockerQuota.EXACTLY_ONE))
    val menacing = warrior("Test Menacing Duelist", Keyword.MENACE, quotas = listOf(BlockerQuota.EXACTLY_ONE))
    val flying = warrior("Test Flying Duelist", Keyword.FLYING, quotas = listOf(BlockerQuota.EXACTLY_ONE))
    val lured = warrior("Test Lured Duelist", quotas = listOf(BlockerQuota.EXACTLY_ONE, BlockerQuota.EVERY))
    val wallDuelist = warrior(
        "Test Wall Duelist", quotas = listOf(BlockerQuota.EXACTLY_ONE),
        blockers = GameObjectFilter.Creature.withSubtype("Wall"),
    )
    val wall = card("Test Plain Wall") {
        typeLine = "Creature — Wall"
        power = 0
        toughness = 4
    }
    val melee = card("Test Melee") {
        typeLine = "Enchantment"
        staticAbility { ability = MustBlock(GroupFilter.AllCreatures) }
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(duelist, menacing, flying, lured, wallDuelist, wall, melee))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 60)
        val p1 = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(d, p1, d.getOpponent(p1))
    }

    fun attackWith(d: GameTestDriver, p1: EntityId, p2: EntityId, attackers: List<EntityId>) {
        attackers.forEach { d.removeSummoningSickness(it) }
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(p1, attackers, p2).outcome shouldBe Outcome.Done
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    fun suggestion(d: GameTestDriver, p2: EntityId) =
        d.legalActions(p2).firstNotNullOfOrNull { it.mandatoryBlockerAssignments }.orEmpty()

    test("no blocker and two blockers are both illegal, one is legal") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, duelist.name)
        val a = d.putCreatureOnBattlefield(p2, "Grizzly Bears")
        val b = d.putCreatureOnBattlefield(p2, "Grizzly Bears")
        attackWith(d, p1, p2, listOf(attacker))

        d.declareBlockers(p2, emptyMap()).outcome shouldNotBe Outcome.Done
        val double = d.declareBlockers(p2, mapOf(a to listOf(attacker), b to listOf(attacker)))
        double.outcome shouldNotBe Outcome.Done
        double.error!! shouldContain "Test Duelist must be blocked by exactly one creature if able"
        suggestion(d, p2).values.toList() shouldBe listOf(listOf(attacker))
        d.declareBlockers(p2, mapOf(b to listOf(attacker))).outcome shouldBe Outcome.Done
    }

    test("the other creatures are free to block something else") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, duelist.name)
        val other = d.putCreatureOnBattlefield(p1, "Grizzly Bears")
        val blockers = List(3) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
        attackWith(d, p1, p2, listOf(attacker, other))

        d.declareBlockers(
            p2, mapOf(blockers[0] to listOf(attacker), blockers[1] to listOf(other), blockers[2] to listOf(other))
        ).outcome shouldBe Outcome.Done
    }

    test("with menace one blocker is impossible, so it may go unblocked") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, menacing.name)
        repeat(2) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
        attackWith(d, p1, p2, listOf(attacker))
        suggestion(d, p2) shouldBe emptyMap()
        d.declareBlockers(p2, emptyMap()).outcome shouldBe Outcome.Done
    }

    test("with menace it may be blocked by two creatures") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, menacing.name)
        val blockers = List(2) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
        attackWith(d, p1, p2, listOf(attacker))
        d.declareBlockers(p2, blockers.associateWith { listOf(attacker) }).outcome shouldBe Outcome.Done
    }

    test("nothing is forced when no creature can block it") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, flying.name)
        d.putCreatureOnBattlefield(p2, "Grizzly Bears")
        attackWith(d, p1, p2, listOf(attacker))
        d.declareBlockers(p2, emptyMap()).outcome shouldBe Outcome.Done
    }

    test("a Lure on it outweighs it: every able creature blocks") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, lured.name)
        val blockers = List(3) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
        attackWith(d, p1, p2, listOf(attacker))

        // One blocker obeys two requirements, all three obey three.
        d.declareBlockers(p2, mapOf(blockers[0] to listOf(attacker))).outcome shouldNotBe Outcome.Done
        d.declareBlockers(p2, blockers.associateWith { listOf(attacker) }).outcome shouldBe Outcome.Done
    }

    test("with a blocker filter, the one blocker has to match and has to be alone") {
        val (d, p1, p2) = setup()
        val attacker = d.putCreatureOnBattlefield(p1, wallDuelist.name)
        val wallId = d.putCreatureOnBattlefield(p2, wall.name)
        val bears = d.putCreatureOnBattlefield(p2, "Grizzly Bears")
        attackWith(d, p1, p2, listOf(attacker))

        d.declareBlockers(p2, mapOf(bears to listOf(attacker))).outcome shouldNotBe Outcome.Done
        d.declareBlockers(p2, mapOf(wallId to listOf(attacker), bears to listOf(attacker))).outcome shouldNotBe Outcome.Done
        d.declareBlockers(p2, mapOf(wallId to listOf(attacker))).outcome shouldBe Outcome.Done
    }

    test("more such attackers than blockers: each blocker takes its own, quickly on a wide board") {
        for (withMelee in listOf(false, true)) for (blockerCount in listOf(3, 14)) {
            val (d, p1, p2) = setup()
            if (withMelee) d.putPermanentOnBattlefield(p1, melee.name)
            val attackers = List(blockerCount + 1) { d.putCreatureOnBattlefield(p1, duelist.name) }
            val blockers = List(blockerCount) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
            attackWith(d, p1, p2, attackers)

            val started = System.nanoTime()
            d.declareBlockers(p2, emptyMap()).outcome shouldNotBe Outcome.Done
            d.declareBlockers(
                p2, blockers.mapIndexed { i, b -> b to listOf(attackers[if (i == 1) 0 else i]) }.toMap()
            ).outcome shouldNotBe Outcome.Done
            val suggested = suggestion(d, p2)
            withClue("melee $withMelee, $blockerCount blockers: $suggested") {
                suggested.keys shouldHaveSize blockerCount
                suggested.values.flatten().distinct() shouldHaveSize blockerCount
                ((System.nanoTime() - started) / 1_000_000) shouldBeLessThan 20_000L
            }
            d.declareBlockers(p2, suggested).outcome shouldBe Outcome.Done
        }
    }

    test("more creatures that must block than such attackers: one attacker takes the surplus") {
        for ((attackerCount, blockerCount) in listOf(3 to 5, 10 to 14)) {
            val (d, p1, p2) = setup()
            d.putPermanentOnBattlefield(p1, melee.name)
            val attackers = List(attackerCount) { d.putCreatureOnBattlefield(p1, duelist.name) }
            val blockers = List(blockerCount) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
            attackWith(d, p1, p2, attackers)

            // Doubling up on two attackers gives up two requirements where one is enough.
            val spread = blockers.mapIndexed { i, b -> b to listOf(attackers[minOf(i, attackerCount - 1)]) }.toMap()
            d.declareBlockers(p2, spread + (blockers[1] to listOf(attackers[0]))).outcome shouldNotBe Outcome.Done
            d.declareBlockers(p2, spread - blockers.last()).outcome shouldNotBe Outcome.Done
            suggestion(d, p2).keys shouldHaveSize blockerCount
            d.declareBlockers(p2, spread).outcome shouldBe Outcome.Done
        }
    }

    test("a lured one among many: one creature on it and the rest spread out obeys the most") {
        val (d, p1, p2) = setup()
        val luredId = d.putCreatureOnBattlefield(p1, lured.name)
        val others = List(10) { d.putCreatureOnBattlefield(p1, duelist.name) }
        val blockers = List(10) { d.putCreatureOnBattlefield(p2, "Grizzly Bears") }
        attackWith(d, p1, p2, others + luredId)

        // All on the lured one obeys 10; one on it and nine alone elsewhere obeys 11.
        d.declareBlockers(p2, blockers.associateWith { listOf(luredId) }).outcome shouldNotBe Outcome.Done
        d.declareBlockers(
            p2, blockers.mapIndexed { i, b -> b to listOf(if (i == 0) luredId else others[i]) }.toMap()
        ).outcome shouldBe Outcome.Done
    }

    test("the description says exactly one") {
        MustBeBlocked(quota = BlockerQuota.EXACTLY_ONE).description shouldBe
            "This creature must be blocked by exactly one creature if able"
    }
})
