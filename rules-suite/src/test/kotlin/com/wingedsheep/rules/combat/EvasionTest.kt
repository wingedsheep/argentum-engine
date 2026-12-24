package com.wingedsheep.rules.combat

import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import io.kotest.matchers.shouldBe

/** Keywords that restrict which creatures, or how many, may block. Each names the blocker it stops and one it allows. */
class EvasionTest : RulesTest({

    /** An attacker with [keyword] can't be blocked by [stopped], but can be by [allowed]. */
    fun evasion(keyword: Keyword, cr: String, stopped: CardSpec, allowed: CardSpec) = keyword(keyword) {
        rule(cr, "can't be blocked by ${stopped.first}, but can be by ${allowed.first}") {
            val attacker = you.controls(creature(2, 2, keyword, cost = "{B}"))
            val cant = opponent.controls(stopped.second)
            val can = opponent.controls(allowed.second)
            attack(attacker)
            illegal { block(cant to attacker) }
            block(can to attacker)
        }
    }

    evasion(Keyword.FLYING, "702.9b", "a ground creature" to creature(2, 2), "a flyer" to creature(2, 2, Keyword.FLYING))

    keyword(Keyword.REACH) {
        rule("702.17b", "can block a creature with flying") {
            val flyer = you.controls(creature(2, 2, Keyword.FLYING))
            val spider = opponent.controls(creature(2, 2, Keyword.REACH))
            attack(flyer)
            block(spider to flyer)
        }
    }

    keyword(Keyword.MENACE) {
        rule("702.111b", "can't be blocked except by two or more creatures") {
            val brute = you.controls(creature(2, 2, Keyword.MENACE))
            val one = opponent.controls(creature(2, 2))
            val two = opponent.controls(creature(2, 2))
            attack(brute)
            illegal { block(one to brute) }
            block(one to brute, two to brute)
        }
    }

    evasion(
        Keyword.FEAR, "702.36b",
        "a white creature" to creature(2, 2, cost = "{W}"),
        "a black creature" to creature(2, 2, cost = "{B}"),
    )
    evasion(
        Keyword.INTIMIDATE, "702.13b",
        "a creature sharing no color" to creature(2, 2, cost = "{W}"),
        "an artifact creature" to creature(2, 2, type = "Artifact Creature — Golem"),
    )
    evasion(
        Keyword.HORSEMANSHIP, "702.31b",
        "a creature on foot" to creature(2, 2),
        "a creature with horsemanship" to creature(2, 2, Keyword.HORSEMANSHIP),
    )
    evasion(
        Keyword.SKULK, "702.118b",
        "a creature with greater power" to creature(3, 3),
        "a creature with equal power" to creature(2, 2),
    )

    keyword(Keyword.SHADOW) {
        rule("702.28b", "blocks and is blocked by creatures with shadow only") {
            val shade = you.controls(creature(2, 2, Keyword.SHADOW))
            val bear = you.controls(creature(2, 2))
            val theirShade = opponent.controls(creature(2, 2, Keyword.SHADOW))
            val theirBear = opponent.controls(creature(2, 2))
            attack(shade, bear)
            illegal { block(theirBear to shade) }
            illegal { block(theirShade to bear) }
            block(theirShade to shade, theirBear to bear)
        }
    }

    /** Landwalk: unblockable exactly while the defending player controls a land matching the keyword. */
    fun landwalk(keyword: Keyword, matching: String, other: String) = keyword(keyword) {
        rule("702.14c", "can't be blocked while the defending player controls a $matching") {
            val walker = you.controls(creature(2, 2, keyword))
            val bear = opponent.controls(creature(2, 2))
            you.controls(land(matching))
            opponent.controls(land(other))
            attack(walker)
            block(bear to walker)
        }
        rule("702.14c", "stops blocks once the $matching is there") {
            val walker = you.controls(creature(2, 2, keyword))
            val bear = opponent.controls(creature(2, 2))
            opponent.controls(land(matching))
            attack(walker)
            illegal { block(bear to walker) }
        }
    }

    landwalk(Keyword.PLAINSWALK, "Basic Land — Plains", "Basic Land — Island")
    landwalk(Keyword.ISLANDWALK, "Basic Land — Island", "Basic Land — Swamp")
    landwalk(Keyword.SWAMPWALK, "Basic Land — Swamp", "Basic Land — Mountain")
    landwalk(Keyword.MOUNTAINWALK, "Basic Land — Mountain", "Basic Land — Forest")
    landwalk(Keyword.FORESTWALK, "Basic Land — Forest", "Basic Land — Plains")
    landwalk(Keyword.DESERTWALK, "Land — Desert", "Land")
    landwalk(Keyword.NONBASIC_LANDWALK, "Land", "Basic Land — Plains")
    landwalk(Keyword.LEGENDARY_LANDWALK, "Legendary Land", "Land")
    landwalk(Keyword.SNOW_PLAINSWALK, "Basic Snow Land — Plains", "Basic Land — Plains")
    landwalk(Keyword.SNOW_ISLANDWALK, "Basic Snow Land — Island", "Basic Land — Island")
    landwalk(Keyword.SNOW_SWAMPWALK, "Basic Snow Land — Swamp", "Basic Land — Swamp")
    landwalk(Keyword.SNOW_MOUNTAINWALK, "Basic Snow Land — Mountain", "Basic Land — Mountain")
    landwalk(Keyword.SNOW_FORESTWALK, "Basic Snow Land — Forest", "Basic Land — Forest")
})

private typealias CardSpec = Pair<String, com.wingedsheep.sdk.model.CardDefinition>
