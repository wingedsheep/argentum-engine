package com.wingedsheep.rules.stack

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/** Ripple, printed on a spell and given to every spell you cast. */
class RippleTest : RulesTest({

    fun rippling(n: Int = 4, cost: String = "{2}") = instant(cost, text = { ripple(n) }) { effect = gainLife() }
    fun stone(n: Int = 4) = static(GrantKeywordToOwnSpells(Keyword.RIPPLE, Filter.Any, keywordParameter = n))
    fun Seat.hasOnTop(vararg cards: CardDefinition) = cards.reversed().map { hasOnTopOfLibrary(it) }.reversed()
    fun Seat.bottom(count: Int) = library.takeLast(count)

    keyword(Keyword.RIPPLE) {
        rule("702.60a", "casts a revealed card with the same name free, before the spell resolves; the rest go to the bottom in any order") {
            val surge = rippling()
            val (a, match, b, c) = you.hasOnTop(land(), surge, land(), land())
            val spell = you.casts(surge)
            resolveTop()
            yes()
            pending<SelectCardsDecision>().options shouldBe listOf(match.id)
            choose(match)
            choose(c, a, b)
            you.bottom(3) shouldContainExactly listOf(c, a, b)
            match.zone shouldBe Zone.STACK
            you.life shouldBe 20
            // The cast card ripples in turn.
            resolveTop()
            no()
            resolveTop()
            you.life shouldBe 21
            spell.zone shouldBe Zone.STACK
            resolve()
            you.life shouldBe 22
        }
        rule("702.60a", "a card cast with ripple ripples again") {
            val surge = rippling(n = 2)
            val cards = you.hasOnTop(surge, land(), surge, land())
            you.casts(surge)
            repeat(2) { round ->
                resolveTop()
                yes()
                choose(cards[2 * round])
            }
            cards.map { it.zone } shouldBe listOf(Zone.STACK, Zone.LIBRARY, Zone.STACK, Zone.LIBRARY)
            you.bottom(2) shouldBe listOf(cards[1], cards[3])
            resolve()
            no()
            resolve()
            you.life shouldBe 23
        }
        rule("702.60a", "revealing is optional: declining leaves the library as it was") {
            val surge = rippling()
            you.hasOnTop(surge, land())
            val before = you.library
            you.casts(surge)
            resolveTop()
            no()
            decision shouldBe null
            you.library shouldBe before
            before.take(4).none { opponent.sees(it) } shouldBe true
            resolve()
            you.life shouldBe 21
        }
        rule("702.60a", "reveals the whole library when it has fewer cards") {
            val surge = rippling()
            you.library.forEach { it.putInto(Zone.EXILE) }
            val (match, other) = you.hasOnTop(surge, land())
            you.casts(surge)
            resolveTop()
            yes()
            choose(match)
            decision shouldBe null
            match.zone shouldBe Zone.STACK
            you.library shouldBe listOf(other)
        }
        rule("702.60a", "looks no deeper than N cards") {
            val surge = rippling(n = 1)
            val (first, deeper) = you.hasOnTop(land(), surge)
            you.casts(surge)
            resolveTop()
            yes()
            decision shouldBe null
            deeper.zone shouldBe Zone.LIBRARY
            you.library.first() shouldBe deeper
            you.bottom(1) shouldBe listOf(first)
        }
        rule("702.60a", "a match on top of the library is cast free, not through a permission that asks for life") {
            val surge = rippling()
            val (match) = you.hasOnTop(surge, land())
            you.casts(surge)
            you.controls(static(PlayFromTopWithAlternativeCost(
                withoutPayingManaCost = true,
                additionalCost = Costs.additional.PayLifeEqualToManaValueOfSpell,
            )))
            resolveTop()
            yes()
            choose(match)
            (match.zone to you.life) shouldBe (Zone.STACK to 20)
        }
        rule("702.60a", "casts any of several matches; those not cast go to the bottom too") {
            val surge = rippling()
            val (one, two, three, other) = you.hasOnTop(surge, surge, surge, land())
            you.casts(surge)
            resolveTop()
            yes()
            choose(three)
            choose(one)
            choose()
            choose(two, other)
            you.bottom(2) shouldBe listOf(two, other)
            listOf(one, three).map { it.zone } shouldBe listOf(Zone.STACK, Zone.STACK)
            // The spells were cast in the order chosen, so the last one's ripple is on top.
            stackSize shouldBe 5
        }
        rule("608.2h", "still knows the name when the spell was countered first") {
            val surge = rippling()
            val (match) = you.hasOnTop(surge)
            val spell = you.casts(surge)
            opponent.casts(counterSpell, spell)
            resolveTop()
            spell.inGraveyard shouldBe true
            resolveTop()
            yes()
            choose(match)
            match.zone shouldBe Zone.STACK
        }
        rule("608.2h", "a granted ripple does too") {
            you.controls(stone())
            val plain = instant("{2}") { effect = gainLife() }
            val (match) = you.hasOnTop(plain)
            val spell = you.casts(plain)
            opponent.casts(counterSpell, spell)
            resolveTop()
            spell.inGraveyard shouldBe true
            resolveTop()
            yes()
            choose(match)
            match.zone shouldBe Zone.STACK
        }
        rule("601.2c", "each card cast chooses its own targets") {
            val bolt = instant("{2}", text = { ripple(4) }) {
                val any = target(Targets.Any)
                effect = Effects.DealDamage(2, any)
            }
            val (one, two) = you.hasOnTop(bolt, bolt)
            you.casts(bolt, opponent)
            resolveTop()
            yes()
            choose(one)
            chooseTargets(you)
            choose(two)
            chooseTargets(opponent)
            choose(*you.library.take(2).toTypedArray())
            repeat(2) {
                resolve()
                no()
            }
            resolve()
            (you.life to opponent.life) shouldBe (18 to 16)
        }
        rule("601.2c", "an Aura spell chooses what to enchant") {
            val ribbon = aura(cost = "{2}") { ripple(4); staticAbility { ability = ModifyStats(1, 1) } }
            val (bear, bull) = List(2) { you.controls(creature(2, 2)) }
            val (match) = you.hasOnTop(ribbon)
            you.casts(ribbon, bear)
            resolveTop()
            yes()
            choose(match)
            chooseTargets(bull)
            choose(*you.library.take(3).toTypedArray())
            resolveTop()
            no()
            resolve()
            listOf(bear, bull).map { it.stats } shouldBe listOf(3 to 3, 3 to 3)
        }
        rule("601.2c", "a match with nothing legal to target can't be cast, and goes to the bottom") {
            val doom = instant("{2}", text = { ripple(1) }) {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Destroy(creature)
            }
            val bear = opponent.controls(creature(2, 2))
            val (match) = you.hasOnTop(doom)
            you.casts(doom, bear)
            opponent.casts(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, bear)
            resolveTop()
            resolveTop()
            yes()
            choose(match)
            decision shouldBe null
            match.zone shouldBe Zone.LIBRARY
            you.bottom(1) shouldBe listOf(match)
            you.canCast(match) shouldBe false
        }
        rule("709.4a", "a split card has both names, and either half may be cast") {
            val split = card("Hither // Yon") {
                layout = CardLayout.SPLIT
                face("Hither") { manaCost = "{1}"; typeLine = "Instant"; spell { effect = gainLife() } }
                face("Yon") { manaCost = "{2}"; typeLine = "Instant"; spell { effect = gainLife(10) } }
            }
            you.controls(stone(n = 1))
            val (match) = you.hasOnTop(split)
            you.casts(split, paying = "{1}") { copy(faceIndex = 0) }
            resolveTop()
            yes()
            choose(match)
            chooseOption(1)
            match.zone shouldBe Zone.STACK
            resolveTop()
            no()
            resolve()
            you.life shouldBe 31
        }
        rule("712.6a", "a double-faced card in the library has only its front face's name") {
            val twoFaced = creature(1, 1, cost = "{1}") {
                modalBack("Undertow") { manaCost = "{2}"; typeLine = "Instant"; spell { effect = gainLife() } }
            }
            you.controls(stone(n = 1))
            val (match) = you.hasOnTop(twoFaced)
            you.casts(twoFaced, paying = "{2}") { copy(faceIndex = 0) }
            resolveTop()
            yes()
            decision shouldBe null
            you.bottom(1) shouldBe listOf(match)
        }
        rule("702.60a", "granted by a permanent, to its controller's spells only") {
            you.controls(stone())
            val bear = creature(2, 2, cost = "{2}")
            val (match) = you.hasOnTop(bear)
            opponent.casts(instant("{1}") { effect = gainLife() })
            stackSize shouldBe 1
            resolve()
            you.casts(bear)
            stackSize shouldBe 2
            resolveTop()
            yes()
            choose(match)
            choose(*you.library.take(3).toTypedArray())
            resolveTop()
            no()
            resolve()
            you.creatures.size shouldBe 2
        }
        rule("702.60b", "printed and granted ripple trigger separately, each with its own number") {
            you.controls(stone(n = 1))
            val surge = rippling(n = 3)
            you.casts(surge)
            stackSize shouldBe 3
            val revealed = List(2) {
                resolveTop()
                val before = you.library
                yes()
                if (decision != null) choose(*before.take(3).toTypedArray())
                before.indexOf(you.library.first())
            }
            revealed.sorted() shouldBe listOf(1, 3)
        }
        rule("702.60b", "two permanents granting it give two triggers") {
            repeat(2) { you.controls(stone()) }
            you.casts(instant("{1}") { effect = gainLife() })
            stackSize shouldBe 3
        }
        rule("708.4", "a face-down spell has no name to share") {
            you.controls(stone(n = 1))
            val morph = creature(2, 2, cost = "{4}") { morph = "{1}" }
            val (match) = you.hasOnTop(morph)
            you.casts(morph, paying = "{3}") { copy(castFaceDown = true) }
            stackSize shouldBe 2
            resolveTop()
            yes()
            decision shouldBe null
            you.bottom(1) shouldBe listOf(match)
        }
        fact("other free casts from a pool still pass over a card that is in the library") {
            val card = you.hasOnTopOfLibrary(instant("{2}") { effect = gainLife() })
            you.does(Effects.Pipeline { castSpellsForFree(gather(CardSource.TopOfLibrary(Amount.Fixed(1)))) })
            decision shouldBe null
            card.zone shouldBe Zone.LIBRARY
        }
    }
})
