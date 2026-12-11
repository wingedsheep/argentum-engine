package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.arb.cards.KnotvinePaladin
import com.wingedsheep.mtg.sets.definitions.nem.cards.StrongholdDiscipline
import com.wingedsheep.mtg.sets.definitions.roe.cards.PennonBlade
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * An amount counting the creatures we control — Pennon Blade's "+1/+1 for each creature you
 * control" — grows with the wide board the deck's creatures and creature tokens build, so the card
 * pays off the creatures-enter axis: fed beside creatures, a dead Equipment in a creatureless pile.
 * A creature-token count pays off the token makers; a narrowed count (a creature type) or one on
 * the small side of a comparison ("if you control no creatures", "if an opponent controls more
 * creatures than you") pays off neither.
 */
class CreatureCountSynergyAxesTest : FunSpec({

    fun drawPer(amount: DynamicAmount, name: String) = card(name) {
        manaCost = "{2}{G}"
        typeLine = "Sorcery"
        spell { effect = Effects.DrawCards(amount) }
    }

    fun bear(name: String) = card(name) {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    fun shock(name: String) = card(name) {
        manaCost = "{R}"
        typeLine = "Instant"
        spell { effect = Effects.DrawCards(1) }
    }

    test("Pennon Blade's per-creature pump rewards the creatures-enter axis") {
        SynergyAxes.of(PennonBlade).rewards shouldContain SynergyAxis.CREATURES_ENTER
    }

    test("a plain count of creatures you control rewards it in any ability") {
        SynergyAxes.of(drawPer(DynamicAmounts.creaturesYouControl(), "Test Census")).rewards shouldContain
            SynergyAxis.CREATURES_ENTER
        SynergyAxes.of(
            drawPer(DynamicAmount.Count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Creature), "Test Roll Call")
        ).rewards shouldContain SynergyAxis.CREATURES_ENTER
    }

    test("an \"other creatures you control\" count still reads the wide board") {
        val other = drawPer(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature, excludeSelf = true).count(), "Test Others"
        )
        SynergyAxes.of(other).rewards shouldContain SynergyAxis.CREATURES_ENTER
    }

    test("an \"untapped creatures you control\" count (Knotvine Paladin) still reads the wide board") {
        SynergyAxes.of(KnotvinePaladin).rewards shouldContain SynergyAxis.CREATURES_ENTER
        val tapped = drawPer(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.tapped()).count(), "Test Tapped Count"
        )
        SynergyAxes.of(tapped).rewards shouldNotContain SynergyAxis.CREATURES_ENTER
    }

    test("a creature-token count rewards the token makers instead") {
        val profile = SynergyAxes.of(
            drawPer(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.token()).count(), "Test Muster")
        )
        profile.rewards shouldContain SynergyAxis.TOKENS
        profile.rewards shouldNotContain SynergyAxis.CREATURES_ENTER
    }

    test("narrowed, opponents' and downward counts are no payoff") {
        val tribal = drawPer(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withSubtype("Elf")).count(), "Test Elf Count"
        )
        val theirs = drawPer(
            DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).count(), "Test Their Board"
        )
        val lonely = card("Test Lonely Hermit") {
            manaCost = "{1}{U}"
            typeLine = "Sorcery"
            spell {
                effect = Effects.DrawCards(2)
                condition = Conditions.CompareAmounts(DynamicAmounts.creaturesYouControl(), ComparisonOperator.EQ, 0)
            }
        }
        val outnumbered = card("Test Outnumbered") {
            manaCost = "{4}{W}"
            typeLine = "Sorcery"
            spell {
                effect = Effects.DrawCards(2)
                condition = Conditions.OpponentControlsMoreCreatures
            }
        }
        listOf(tribal, theirs, lonely, outnumbered).forEach {
            SynergyAxes.of(it).rewards shouldNotContain SynergyAxis.CREATURES_ENTER
        }
    }

    test("a count inside a loop over every player (Stronghold Discipline) is each visited board's, no payoff") {
        SynergyAxes.of(StrongholdDiscipline).rewards shouldNotContain SynergyAxis.CREATURES_ENTER
    }

    test("the deck scorer counts Pennon Blade fed beside creatures, unfed beside spells") {
        val blade = SynergyAxes.of(PennonBlade)
        val creatures = listOf(blade) + (1..3).map { SynergyAxes.of(bear("Test Bear $it")) }
        val spells = listOf(blade) + (1..3).map { SynergyAxes.of(shock("Test Spell $it")) }
        DeckSynergy.fedPayoffs(creatures) shouldBeGreaterThan 0.0
        DeckSynergy.fedPayoffs(spells) shouldBe 0.0
    }
})
