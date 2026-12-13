package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Hexproof stops spells and abilities "your opponents control" (CR 702.11b for a permanent, 702.11c
 * for a player, 702.11d for "hexproof from [quality]"), and a teammate is not an opponent
 * (CR 102.3): in a team game your teammate may target what an opponent can't.
 */
class HexproofTeammateTest : FunSpec({

    val grow = card("Grow Any Creature") {
        manaCost = "{G}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(1, 1, creature)
        }
    }
    val slippery = card("Slippery Bear") {
        manaCost = "{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywords(Keyword.HEXPROOF)
    }
    val greenproof = card("Greenproof Bear") {
        manaCost = "{W}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.Hexproof(ProtectionScope.Color(Color.GREEN)))
    }
    val veil = card("Player Veil") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantHexproofToController }
    }

    val drain = card("Drain Opponent") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val opponent = target(TargetOpponent())
            effect = Effects.LoseLife(1, opponent)
        }
    }
    /** Its triggers take the other target reader: `TargetFinder` rather than the cast-time enumerator. */
    val herald = card("Targeting Herald") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val creature = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(1, 1, creature)
        }
    }
    val envoy = card("Draining Envoy") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val opponent = target(TargetOpponent())
            effect = Effects.LoseLife(1, opponent)
        }
    }

    fun teamGame(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply { registerCards(TestCards.all + listOf(grow, slippery, greenproof, veil, drain, herald, envoy)) }
        val players = d.initMultiplayer(
            List(4) { Deck.of("Forest" to 40) },
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 2), listOf(1, 3)),
            startingPlayer = 0,
        )
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to players
    }

    fun GameTestDriver.passTo(player: EntityId) {
        var guard = 0
        while (state.priorityPlayerId != player && guard++ < 4) passPriority(state.priorityPlayerId!!)
        state.priorityPlayerId shouldBe player
    }

    /** The targets the server offers [caster] for the one castable card in their hand named [name]. */
    fun GameTestDriver.offered(caster: EntityId, name: String): List<EntityId> {
        putCardInHand(caster, name)
        return legalActions(caster).filter { name in it.description }
            .flatMap { it.validTargets.orEmpty() + it.targetRequirements.orEmpty().flatMap { r -> r.validTargets } }
            .distinct()
    }

    /** [caster] casts the creature [name]; the targets its enters trigger offers. */
    fun GameTestDriver.triggerOffers(caster: EntityId, name: String): List<EntityId> {
        castSpell(caster, putCardInHand(caster, name)).error shouldBe null
        while (state.pendingDecision == null && stackSize > 0) passPriority(state.priorityPlayerId!!)
        return (state.pendingDecision as ChooseTargetsDecision).legalTargets.getValue(0)
    }

    test("the server offers a teammate's hexproof creatures and withholds an opponent's") {
        val (d, p) = teamGame()
        val ours = listOf("Slippery Bear", "Greenproof Bear").map { d.putPermanentOnBattlefield(p[2], it) }
        val theirs = listOf("Slippery Bear", "Greenproof Bear").map { d.putPermanentOnBattlefield(p[1], it) }
        d.giveMana(p[0], Color.GREEN, 1)
        val cast = d.offered(p[0], "Grow Any Creature")
        cast shouldContainAll ours
        cast.filter { it in theirs }.shouldBeEmpty()

        val plain = d.triggerOffers(p[0], "Targeting Herald")
        // The Herald is colorless, so "hexproof from green" doesn't stop it.
        plain shouldContainAll ours
        plain shouldNotContain theirs[0]
        plain shouldContain theirs[1]
    }

    test("the server offers a hexproof teammate and withholds a hexproof opponent") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[2], "Player Veil")
        d.putPermanentOnBattlefield(p[1], "Player Veil")
        d.giveMana(p[0], Color.RED, 1)
        val bolt = d.offered(p[0], "Lightning Bolt")
        bolt shouldContainAll listOf(p[0], p[2], p[3])
        bolt shouldNotContain p[1]
    }

    for (hexproof in listOf(false, true)) {
        test("a teammate is never a target opponent, hexproof or not (hexproof = $hexproof)") {
            val (d, p) = teamGame()
            if (hexproof) d.putPermanentOnBattlefield(p[2], "Player Veil")
            d.offered(p[0], "Drain Opponent") shouldContainExactlyInAnyOrder listOf(p[1], p[3])
            d.castSpellWithTargets(p[0], d.putCardInHand(p[0], "Drain Opponent"), listOf(ChosenTarget.Player(p[2])))
                .error.shouldNotBeNull()
            d.triggerOffers(p[0], "Draining Envoy") shouldContainExactlyInAnyOrder listOf(p[1], p[3])
        }
    }

    for (name in listOf("Slippery Bear", "Greenproof Bear")) {
        test("$name: a teammate can target it and the spell resolves, an opponent can't") {
            val (d, p) = teamGame()
            val bear = d.putPermanentOnBattlefield(p[2], name)
            fun grow(caster: EntityId): String? {
                d.giveMana(caster, Color.GREEN, 1)
                return d.castSpell(caster, d.putCardInHand(caster, "Grow Any Creature"), listOf(bear)).error
            }
            grow(p[0]) shouldBe null
            while (d.stackSize > 0) d.passPriority(d.state.priorityPlayerId!!)
            // Resolution re-checks the target (CR 608.2b), so the teammate's spell must be legal there too.
            d.state.projectedState.getPower(bear) shouldBe 3

            d.passTo(p[1])
            grow(p[1]).shouldNotBeNull()
        }
    }

    test("a player with hexproof: a teammate can target them, an opponent can't") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[2], "Player Veil")
        fun bolt(caster: EntityId): String? {
            d.giveMana(caster, Color.RED, 1)
            return d.castSpellWithTargets(caster, d.putCardInHand(caster, "Lightning Bolt"), listOf(ChosenTarget.Player(p[2]))).error
        }
        bolt(p[0]) shouldBe null
        while (d.stackSize > 0) d.passPriority(d.state.priorityPlayerId!!)
        d.getLifeTotal(p[2]) shouldBe 17
        d.passTo(p[1])
        bolt(p[1]).shouldNotBeNull()
    }
})
