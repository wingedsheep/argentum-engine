package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.exo.cards.HighGround
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ForiysianTotem
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Foriysian Totem (TSP #254) — "{T}: Add {R}. {4}{R}: This artifact becomes a 4/4 red Giant
 * artifact creature with trample until end of turn. As long as this artifact is a creature, it can
 * block an additional creature each combat."
 *
 * The extra block rides `GroupFilter.source()`, which matches any permanent, so the
 * `SourceMatches(Creature)` condition is the only thing keeping it off the plain artifact — the
 * first test pins that. The second animates it mid-combat and blocks two attackers; the third is
 * the 2006-09-25 ruling that another extra-block grant (High Ground) is cumulative.
 */
class ForiysianTotemScenarioTest : FunSpec({

    val animate = ForiysianTotem.activatedAbilities[1].id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ForiysianTotem, HighGround))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.attackers(count: Int): List<EntityId> =
        (1..count).map {
            putCreatureOnBattlefield(player1, "Grizzly Bears").also { id -> removeSummoningSickness(id) }
        }

    /** Player 1 attacks with [bears]; player 2 animates [totem] in the declare-attackers step. */
    fun GameTestDriver.attackAndAnimate(bears: List<EntityId>, totem: EntityId) {
        val p2 = getOpponent(player1)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, bears, p2).outcome shouldBe Outcome.Done
        passPriority(player1)

        giveColorlessMana(p2, 4)
        giveMana(p2, Color.RED, 1)
        submit(ActivateAbility(playerId = p2, sourceId = totem, abilityId = animate)).outcome shouldBe Outcome.Done
        bothPass() // resolve the animation
        bothPass() // advance to declare blockers
    }

    test("as a plain artifact it is no creature and gets no extra block") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val bears = d.attackers(1)
        val totem = d.putPermanentOnBattlefield(p2, "Foriysian Totem")

        d.state.projectedState.isCreature(totem) shouldBe false
        withClue("the extra-block grant is conditional on the Totem being a creature") {
            d.state.projectedState.getAdditionalBlockCount(totem) shouldBe 0
        }

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, bears, p2).outcome shouldBe Outcome.Done
        d.bothPass()
        withClue("a noncreature artifact can't block") {
            d.declareBlockers(p2, mapOf(totem to bears)).error shouldNotBe null
        }
    }

    test("{4}{R} makes it a 4/4 red Giant artifact creature with trample that blocks two attackers") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val bears = d.attackers(2)
        val totem = d.putPermanentOnBattlefield(p2, "Foriysian Totem")

        d.attackAndAnimate(bears, totem)

        val projected = d.state.projectedState
        projected.isCreature(totem) shouldBe true
        projected.hasType(totem, "ARTIFACT") shouldBe true
        projected.hasSubtype(totem, "Giant") shouldBe true
        projected.hasColor(totem, Color.RED) shouldBe true
        projected.hasKeyword(totem, Keyword.TRAMPLE) shouldBe true
        projected.getPower(totem) shouldBe 4
        projected.getToughness(totem) shouldBe 4
        projected.getAdditionalBlockCount(totem) shouldBe 1

        withClue("as a creature it can block an additional creature") {
            d.declareBlockers(p2, mapOf(totem to bears)).error shouldBe null
        }
    }

    test("another extra-block effect is cumulative") {
        val d = driver()
        val p2 = d.getOpponent(d.player1)
        val bears = d.attackers(3)
        val totem = d.putPermanentOnBattlefield(p2, "Foriysian Totem")
        d.putPermanentOnBattlefield(p2, "High Ground")

        d.attackAndAnimate(bears, totem)

        withClue("its own extra block plus High Ground's") {
            d.state.projectedState.getAdditionalBlockCount(totem) shouldBe 2
        }
        d.declareBlockers(p2, mapOf(totem to bears)).error shouldBe null
    }
})
