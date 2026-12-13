package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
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

    fun teamGame(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply { registerCards(TestCards.all + listOf(grow, slippery, greenproof, veil)) }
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
