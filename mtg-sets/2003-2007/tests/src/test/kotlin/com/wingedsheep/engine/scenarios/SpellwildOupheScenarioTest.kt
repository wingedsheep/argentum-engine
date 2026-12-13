package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.SpellwildOuphe
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Spellwild Ouphe (FUT #151) — "Spells that target this creature cost {2} less to cast."
 *
 * Rulings: any player's spells are discounted; a spell targeting the same Ouphe more than once is
 * discounted once; each different Ouphe targeted takes off another {2}.
 */
class SpellwildOupheScenarioTest : FunSpec({

    val bigZap = card("Big Zap") {
        manaCost = "{4}{R}"
        typeLine = "Instant"
        oracleText = "Big Zap deals 1 damage to target creature."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, t)
        }
    }
    val forkedZap = card("Forked Zap") {
        manaCost = "{4}{R}"
        typeLine = "Instant"
        oracleText = "Forked Zap deals 1 damage to target creature and 1 damage to another target creature."
        spell {
            val a = target(TargetFilter.Creature)
            val b = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, a) then Effects.DealDamage(1, b)
        }
    }

    // Only the second mode can target a creature.
    val studyOrZap = card("Study or Zap") {
        manaCost = "{4}{R}"
        typeLine = "Instant"
        oracleText = "Choose one —\n• You gain 4 life.\n• Study or Zap deals 1 damage to target creature."
        spell {
            modal(chooseCount = 1) {
                mode("You gain 4 life", Effects.GainLife(4))
                mode("Study or Zap deals 1 damage to target creature") {
                    val t = target(TargetFilter.Creature)
                    effect = Effects.DealDamage(1, t)
                }
            }
        }
    }
    val bigStudy = card("Big Study") {
        manaCost = "{4}{R}"
        typeLine = "Instant"
        oracleText = "Draw a card."
        spell { effect = Effects.DrawCards(1) }
    }

    val stand = card("Spellbook Stand") {
        manaCost = "{1}"
        typeLine = "Artifact"
        oracleText = ""
    }
    val scatteredZap = card("Scattered Zap") {
        manaCost = "{4}{R}"
        typeLine = "Instant"
        oracleText = "Scattered Zap deals 1 damage to each of up to X target creatures, where X is the number of artifacts you control."
        spell {
            targets(
                TargetFilter.Creature,
                optional = true,
                dynamicMaxCount = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            )
            effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
        }
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(SpellwildOuphe, bigZap, forkedZap, studyOrZap, bigStudy, stand, scatteredZap))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        return Triple(d, me, d.getOpponent(me))
    }

    fun cost(d: GameTestDriver, name: String, caster: EntityId, targets: List<EntityId>): String =
        d.services.costCalculator.calculateEffectiveCost(
            d.state, d.cardRegistry.getCard(name)!!, caster, chosenTargets = targets,
        ).toString()

    fun mana(text: String) = ManaCost.parse(text).toString()

    test("any player's spell targeting it costs {2} less, others pay full price") {
        val (d, me, opponent) = setup()
        val ouphe = d.putCreatureOnBattlefield(me, "Spellwild Ouphe")
        val other = d.putCreatureOnBattlefield(me, "Centaur Courser")

        cost(d, "Big Zap", me, listOf(ouphe)) shouldBe mana("{2}{R}")
        cost(d, "Big Zap", opponent, listOf(ouphe)) shouldBe mana("{2}{R}")
        cost(d, "Big Zap", opponent, listOf(other)) shouldBe mana("{4}{R}")
        withClue("only generic mana is reduced") {
            cost(d, "Lightning Bolt", opponent, listOf(ouphe)) shouldBe mana("{R}")
        }
    }

    test("the same Ouphe targeted twice discounts once; two Ouphes discount {2} each") {
        val (d, me, _) = setup()
        val first = d.putCreatureOnBattlefield(me, "Spellwild Ouphe")
        val second = d.putCreatureOnBattlefield(me, "Spellwild Ouphe")

        cost(d, "Forked Zap", me, listOf(first, first)) shouldBe mana("{2}{R}")
        cost(d, "Forked Zap", me, listOf(first, second)) shouldBe mana("{R}")
    }

    test("a one-target spell is offered with one Ouphe's discount even when two are in play") {
        val (d, me, opponent) = setup()
        val ouphe = d.putCreatureOnBattlefield(opponent, "Spellwild Ouphe")
        d.putCreatureOnBattlefield(opponent, "Spellwild Ouphe")
        val zap = d.putCardInHand(me, "Big Zap")
        val forked = d.putCardInHand(me, "Forked Zap")
        fun offered(card: EntityId) = d.legalActions(me).any { it.affordable && (it.action as? CastSpell)?.cardId == card }

        d.putPermanentOnBattlefield(me, "Mountain")
        withClue("one Mountain: Forked Zap can target both Ouphes for {R}, Big Zap still costs {2}{R}") {
            offered(forked) shouldBe true
            offered(zap) shouldBe false
        }
        d.castSpell(me, zap, listOf(ouphe)).error shouldNotBe null

        repeat(2) { d.putPermanentOnBattlefield(me, "Mountain") }
        offered(zap) shouldBe true
        d.castSpell(me, zap, listOf(ouphe)).error shouldBe null
    }

    test("a spell whose target count is read off the game can earn both discounts") {
        val (d, me, opponent) = setup()
        repeat(2) { d.putCreatureOnBattlefield(opponent, "Spellwild Ouphe") }
        val scatter = d.putCardInHand(me, "Scattered Zap")
        fun minCost() = d.services.costCalculator
            .calculateMinPossibleCost(d.state, d.cardRegistry.getCard("Scattered Zap")!!, me, scatter).toString()

        d.putPermanentOnBattlefield(me, "Spellbook Stand")
        withClue("one artifact: one target") { minCost() shouldBe mana("{2}{R}") }
        d.putPermanentOnBattlefield(me, "Spellbook Stand")
        withClue("two artifacts: two targets") { minCost() shouldBe mana("{R}") }
    }

    test("only a cast that can target it is offered at the discount") {
        val (d, me, opponent) = setup()
        d.putCreatureOnBattlefield(opponent, "Spellwild Ouphe")
        val study = d.putCardInHand(me, "Big Study")
        val modal = d.putCardInHand(me, "Study or Zap")
        repeat(3) { d.putPermanentOnBattlefield(me, "Mountain") }
        fun minCost(name: String, card: EntityId) = d.services.costCalculator
            .calculateMinPossibleCost(d.state, d.cardRegistry.getCard(name)!!, me, card).toString()

        minCost("Big Study", study) shouldBe mana("{4}{R}")
        d.legalActions(me).any { it.affordable && (it.action as? CastSpell)?.cardId == study } shouldBe false
        minCost("Study or Zap", modal) shouldBe mana("{2}{R}")
        fun affordableModes() = d.legalActions(me)
            .filter { it.affordable && (it.action as? CastSpell)?.cardId == modal }
            .flatMap { (it.action as CastSpell).chosenModes }
        withClue("the life mode targets nothing, so it still costs {4}{R}") { affordableModes() shouldBe listOf(1) }
        repeat(2) { d.putPermanentOnBattlefield(me, "Mountain") }
        affordableModes() shouldBe listOf(0, 1)
    }
})
