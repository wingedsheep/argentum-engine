package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.rules.support.Target as Aim
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** "Can't" beats "can" (CR 101.2) by whatever route something is attempted: every route is tried against each prohibition. */
class CantBeatsCanTest : RulesTest({

    val plusOne = CounterType.PLUS_ONE_PLUS_ONE
    val creatures = Filter.Creature
    val instants = Filter.Instant

    section("Counters on something that can't have them") {
        /** Each way to put counters on `it`, with another creature that has two +1/+1 counters to take them from. */
        val routes: Map<String, (EffectTarget, EffectTarget) -> Effect> = mapOf(
            "put" to { it, _ -> Effects.AddCounters(plusOne, 1, it) },
            "a counted number" to { it, _ -> Effects.AddDynamicCounters(plusOne, Amount.Fixed(2), it) },
            "up to a number" to { it, _ -> Effects.AddCountersUpTo(plusOne, 1, it) },
            "up to a total" to { it, _ -> Effects.AddCountersWithLimit(plusOne, Amount.Fixed(1), Amount.Fixed(4), it) },
            "adapt" to { it, _ -> Effects.Adapt(1, it) },
            "endure" to { it, _ -> Effects.Endure(1, it) },
            "explore" to { it, _ -> Effects.Explore(it) },
            "connive" to { it, _ -> Effects.Connive(it) },
            "moved" to { it, from -> Effects.MoveCounters(plusOne, Amount.Fixed(1), from, it) },
            "all moved" to { it, from -> Effects.MoveAllCounters(from, it) },
            "each kind it lacks" to { it, from -> Effects.MoveCountersEachKindMissing(from, it) },
            "a chosen number moved" to { it, from -> Effects.MoveChosenCountersToTarget(from, it) },
        )
        for ((way, effect) in routes) rule("101.2", way) {
            val pure = you.controls(creature(2, 2) { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            val giver = you.controls(creature(1, 1)).withCounters(plusOne, 2)
            you.holds(land())
            you.does(pure, giver, effect)
            repeat(4) {
                when (val asked = decision) {
                    is ChooseNumberDecision -> chooseNumber(asked.maxValue)
                    is YesNoDecision -> yes()
                    is SelectCardsDecision -> choose(obj(asked.options.first()))
                    is ChooseOptionDecision -> chooseOption(0)
                    else -> {}
                }
            }
            (pure.counters(plusOne) to giver.counters(plusOne)) shouldBe (0 to 2)
        }
    }

    section("Removing stun counters that can't be removed") {
        val stun = CounterType.STUN
        val routes: Map<String, (EffectTarget, EffectTarget) -> Effect> = mapOf(
            "a number" to { it, _ -> Effects.RemoveCounters(stun, 1, it) },
            "all of that kind" to { it, _ -> Effects.RemoveAllCountersOfType(stun, it) },
            "all" to { it, _ -> Effects.RemoveAllCounters(it) },
            "any number" to { it, _ -> Effects.RemoveAnyNumberOfCounters(it) },
            "moved" to { it, to -> Effects.MoveCounters(stun, Amount.Fixed(1), it, to) },
            "all moved" to { it, to -> Effects.MoveAllCounters(it, to) },
            "each kind another lacks" to { it, to -> Effects.MoveCountersEachKindMissing(it, to) },
            "a chosen number moved" to { it, to -> Effects.MoveChosenCountersToTarget(it, to) },
        )
        for ((way, effect) in routes) rule("101.2", way) {
            val stuck = you.controls(creature(2, 2) { flags(AbilityFlag.CANT_REMOVE_STUN_COUNTERS) }).withCounters(stun, 2)
            val other = you.controls(creature(1, 1))
            you.does(stuck, other, effect)
            repeat(3) { (decision as? ChooseNumberDecision)?.let { chooseNumber(it.maxValue) } }
            (stuck.counters(stun) to other.counters(stun)) shouldBe (2 to 0)
        }
    }

    section("Counters of one kind only") {
        rule("101.2", "leaves the other kinds alone") {
            val pure = you.controls(creature(2, 2) { staticAbility { ability = CantReceiveCounters(Group.source(), plusOne) } })
            for (kind in listOf(plusOne, CounterType.CHARGE)) you.does(pure) { Effects.AddCounters(kind, 1, it) }
            (pure.counters(plusOne) to pure.counters(CounterType.CHARGE)) shouldBe (0 to 1)
        }
    }

    section("Sacrificing something that can't be sacrificed") {
        val pawn = creature(1, 1) { staticAbility { ability = CantBeSacrificed(Group.source()) } }
        fun engine(cost: AbilityCost) = artifact { activatedAbility { this.cost = cost; effect = gainLife() } }

        rule("101.2", "to pay for an ability") {
            val fodder = you.controls(pawn)
            for (cost in listOf(Costs.Sacrifice(creatures), Costs.Composite(Costs.PayLife(1), Costs.Sacrifice(creatures)))) {
                illegal { you.activates(you.controls(engine(cost))) { copy(costPayment = costs(sacrificing = listOf(fodder))) } }
            }
        }
        rule("101.2", "to pay for its own ability") {
            for (cost in listOf(Costs.SacrificeSelf, Costs.Composite(Costs.Tap, Costs.SacrificeSelf))) for (mana in listOf(false, true)) {
                val rock = you.controls(artifact {
                    staticAbility { ability = CantBeSacrificed(Group.source()) }
                    activatedAbility { this.cost = cost; manaAbility = mana; effect = if (mana) Effects.AddColorlessMana(1) else gainLife() }
                })
                illegal { you.activates(rock) }
            }
        }
        rule("101.2", "to pay for a spell") {
            val fodder = you.controls(pawn)
            for (cost in listOf(Costs.additional.SacrificePermanent(creatures), Costs.additional.SacrificePermanents(creatures, minCount = 1))) {
                val feast = you.holds(instant(text = { additionalCost(cost) }) { effect = gainLife() })
                illegal { you.casts(feast) { copy(additionalCostPayment = costs(sacrificing = listOf(fodder), choosing = listOf(fodder))) } }
            }
        }
        rule("101.2", "to emerge") {
            val fodder = you.controls(pawn)
            val eldrazi = you.holds(creature(5, 5, cost = "{9}") { keywordAbility(KeywordAbility.emerge("{1}")) })
            illegal { you.casts(eldrazi, paying = "{1}", with = via(AlternativeCostType.EMERGE, costs(sacrificing = listOf(fodder)))) }
        }
        rule("101.2", "to forage") {
            you.controls(artifact { staticAbility { ability = CantBeSacrificed(Group.source()) } }.copy(typeLine = TypeLine.parse("Artifact — Food")))
            illegal { you.activates(you.controls(engine(Costs.Forage()))) }
        }
        rule("101.2", "by an effect") {
            val fodder = you.controls(pawn)
            you.does(fodder) { Effects.SacrificeTarget(it) }
            fodder.onBattlefield shouldBe true
        }
    }

    section("Countering a spell that can't be countered") {
        val ways = mapOf(
            "to the graveyard" to Effects.CounterSpell(),
            "to exile" to Effects.CounterSpellToExile(),
            "to hand" to Effects.CounterSpellToHand(),
            "to the library" to Effects.CounterSpellToLibrary(LibraryChoicePosition.Top),
            "to the battlefield" to Effects.CounterSpellToBattlefield(),
            "unless they pay" to Effects.CounterUnlessPays("{5}"),
            "with everything else" to Effects.CounterAllStackObjects(),
        )
        for ((way, effect) in ways) rule("101.2", way) {
            val sure = you.casts(instant(text = { cantBeCountered = true }) { this.effect = gainLife() })
            opponent.resolves(instant { target(TargetFilter.SpellOnStack); this.effect = effect }, sure)
            resolve()
            (you.life to sure.zone) shouldBe (21 to Zone.GRAVEYARD)
        }
    }

    section("Cards in graveyards that lost all abilities (CR 113.6)") {
        val gravekeeper = static(LoseAllAbilities.cardsInGraveyards())

        /** A card that could be cast from the graveyard [via] its own keyword, until it loses it. */
        fun Section.silenced(name: String, type: AlternativeCostType, card: CardDefinition, costs: (Game.() -> AdditionalCostPayment)? = null, bury: Game.(CardDefinition) -> Obj = { you.hasInGraveyard(it) }) =
            fact("$name is gone") {
                val spell = bury(card)
                val pay = costs?.invoke(this)
                legal { you.casts(spell, paying = "{1}", with = via(type, pay)) }
                opponent.controls(gravekeeper)
                illegal { you.casts(spell, paying = "{1}", with = via(type, pay)) }
            }
        fun keeping(text: CardBuilder.() -> Unit) = sorcery("{5}", text = text) { effect = gainLife() }

        silenced("flashback", AlternativeCostType.FLASHBACK, keeping { keywordAbility(KeywordAbility.flashback("{1}")) })
        silenced("harmonize", AlternativeCostType.HARMONIZE, keeping { keywordAbility(KeywordAbility.harmonize("{1}")) })
        silenced("mayhem", AlternativeCostType.MAYHEM, keeping { mayhem("{1}") }) { card -> you.holds(card).also { you.does(Effects.Discard(1)) } }
        silenced("disturb", AlternativeCostType.DISTURB, CardDefinition.doubleFacedCreature(creature(1, 1, cost = "{5}") { disturb("{1}") }, creature(3, 2, cost = "")))
        silenced("escape", AlternativeCostType.ESCAPE, creature(6, 6, cost = "{5}") { keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1))) },
            { costs(exiling = listOf(you.hasInGraveyard(land()))) })
        silenced("beam me up", AlternativeCostType.BEAM_ME_UP, keeping { beamMeUp("{1}") }, { costs(returning = listOf(you.controls(creature(1, 1)))) })

        fact("an ability activated there is gone, for mana or not") {
            val cards = listOf(false, true).map { mana ->
                you.hasInGraveyard(creature(1, 1) {
                    activatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; manaAbility = mana; effect = if (mana) Effects.AddColorlessMana(1) else gainLife() }
                })
            }
            cards.forEach { legal { you.activates(it) } }
            opponent.controls(gravekeeper)
            cards.forEach { illegal { you.activates(it) } }
        }
        fact("dredge and a discard trigger are gone") {
            opponent.controls(gravekeeper)
            val imp = you.hasInGraveyard(creature(1, 1) { keywordAbility(KeywordAbility.dredge(1)) })
            you.does(Effects.DrawCards(1))
            imp.inGraveyard shouldBe true
            you.does(Effects.Discard(1))
            you.holds(instant(text = { triggeredAbility { trigger = Triggers.self.isDiscarded(); effect = gainLife() } }) { effect = gainLife(5) })
            you.does(Effects.Discard(1))
            you.life shouldBe 20
        }
        rule("119.8", "a player who can't pay life can still pay a Phyrexian symbol with mana") {
            val card = you.holds(instant("{B/P}") { effect = gainLife(3) })
            val withLife: CastSpell.() -> CastSpell = { copy(paymentStrategy = PaymentStrategy.Explicit(emptyList(), phyrexianLifePayments = listOf(Color.BLACK))) }
            legal { you.casts(card, paying = "", with = withLife) }
            opponent.controls(static(PlayersCantPayLifeForCosts()))
            illegal { you.casts(card, paying = "", with = withLife) }
            you.casts(card, paying = "{B}")
        }
        fact("a keyword another permanent gives them, unless it was given later") {
            val giver = enchantment { staticAbility {
                ability = GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = gainLife() }, Group(Filter.Creature.ownedByYou()), recipientZone = Zone.GRAVEYARD)
            } }
            you.controls(giver)
            val card = you.hasInGraveyard(creature(1, 1))
            legal { you.activates(card) }
            opponent.controls(gravekeeper)
            illegal { you.activates(card) }
            you.controls(giver)
            you.activates(card)
        }
    }
})
