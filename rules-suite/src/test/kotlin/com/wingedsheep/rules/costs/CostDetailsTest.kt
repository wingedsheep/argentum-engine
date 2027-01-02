package com.wingedsheep.rules.costs

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** The small print on costs: what may pay for them, together, at random, or not at all. */
class CostDetailsTest : RulesTest({
    val bear = creature(2, 2)
    fun engine(cost: AbilityCost) = creature(1, 1) { activatedAbility { this.cost = cost; effect = gainLife() } }

    /** An ability with [cost] can be paid for with the first payment, but not with the second. */
    fun Section.paid(words: String, cost: AbilityCost, options: Game.(Obj) -> Pair<AdditionalCostPayment, AdditionalCostPayment>) = rule("118.3", words) {
        val source = you.controls(engine(cost))
        val (good, bad) = options(source)
        illegal { you.activates(source) { copy(costPayment = bad) } }
        you.activates(source) { copy(costPayment = good) }
        resolve()
        you.life shouldBe 21
    }

    section("Together") {
        paid("three discarded cards must have different names", Costs.Discard(count = 3, distinctNames = true)) {
            val (a, b, c, d) = listOf("Forest", "Forest", "Island", "Plains").map { you.holds(land(name = it)) }
            costs(discarding = listOf(b, c, d)) to costs(discarding = listOf(a, b, c))
        }
        paid("two cards with the same name discarded", Costs.Discard(count = 2, sameName = true)) {
            val (a, b, c) = listOf("Forest", "Forest", "Island").map { you.holds(land(name = it)) }
            costs(discarding = listOf(a, b)) to costs(discarding = listOf(a, c))
        }
        paid("two cards revealed that share a color", Costs.RevealFromHand(2, sharedColor = true)) {
            val (a, b, c) = listOf("{R}", "{R}{G}", "{U}").map { you.holds(artifact(it)) }
            costs(revealing = listOf(a, b)) to costs(revealing = listOf(a, c))
        }
        paid("two creatures tapped that share a creature type", Costs.TapPermanents(2, sharedCreatureType = true)) {
            val (a, b, c) = listOf("Elf", "Elf Druid", "Goblin").map { you.controls(creature(1, 1, type = "Creature — $it")) }
            costs(tapping = listOf(a, b)) to costs(tapping = listOf(a, c))
        }
        paid("artifacts with different names sacrificed", Costs.SacrificeMultiple(2, Filter.Artifact, distinctNames = true)) {
            val (a, b, c) = listOf("Clue", "Clue", "Food").map { you.controls(permanent("Artifact", name = it)) }
            costs(sacrificing = listOf(a, c)) to costs(sacrificing = listOf(a, b))
        }
        paid("artifacts with different names exiled", Costs.ExilePermanentsFixed(2, Filter.Artifact.youControl(), distinctNames = true)) {
            val (a, b, c) = listOf("Clue", "Clue", "Food").map { you.controls(permanent("Artifact", name = it)) }
            costs(exiling = listOf(a, c)) to costs(exiling = listOf(a, b))
        }
        rule("118.3", "a Swamp and a Forest sacrificed take two lands, wherever the ability is") {
            fun ability(from: Zone): CardBuilder.() -> Unit = {
                activatedAbility {
                    cost = Costs.Composite(Costs.Sacrifice(Filter.Land.withSubtype("Swamp")), Costs.Sacrifice(Filter.Land.withSubtype("Forest")))
                    activateFromZone = from
                    effect = gainLife()
                }
            }
            val sources = listOf(you.controls(artifact(text = ability(Zone.BATTLEFIELD))), you.hasInGraveyard(artifact(text = ability(Zone.GRAVEYARD))))
            val both = you.controls(land("Land — Swamp Forest"))
            sources.forEach { illegal { you.activates(it) } }
            val swamps = List(2) { you.controls(land("Land — Swamp")) }
            sources.forEach {
                illegal { you.activates(it) { copy(costPayment = costs(sacrificing = swamps)) } }
                legal { you.activates(it) { copy(costPayment = costs(sacrificing = listOf(swamps[0], both))) } }
            }
        }
        rule("118.3", "two lands discarded are offered as two, wherever the ability is") {
            fun ability(from: Zone) = artifact { activatedAbility { cost = Costs.Discard(Filter.Land, 2); activateFromZone = from; effect = gainLife() } }
            val sources = listOf(you.controls(ability(Zone.BATTLEFIELD)), you.hasInGraveyard(ability(Zone.GRAVEYARD)), you.hasInExile(ability(Zone.EXILE)))
            fun offers() = sources.map { source -> driver.legalActions(you.id).filter { (it.action as? ActivateAbility)?.sourceId == source.id && it.affordable } }
            you.holds(bear)
            val lands = mutableListOf(you.holds(land()))
            offers().flatten() shouldBe emptyList()
            lands += List(2) { you.holds(land()) }
            offers().forEach {
                val cost = it.single().additionalCostInfo!!
                (cost.discardCount to cost.validDiscardTargets.toSet()) shouldBe (2 to lands.map { land -> land.id }.toSet())
            }
            sources.forEach { illegal { you.activates(it) { copy(costPayment = costs(discarding = lands.take(1))) } } }
        }
        fact("three lands sacrificed, never letting go of the only Forest too soon") {
            val source = you.controls(engine(Costs.Composite(Costs.SacrificeMultiple(2, Filter.Land), Costs.Sacrifice(Filter.Land.withSubtype("Forest")))))
            val forest = you.controls(land("Land — Forest"))
            val swamps = List(3) { you.controls(land("Land — Swamp")) }
            you.activates(source)
            while (decision != null) {
                val options = pending<SelectCardsDecision>().options
                if (forest.id in options) options shouldBe listOf(forest.id)
                choose(obj(options.first()))
            }
            resolve()
            (you.life to swamps.count { it.onBattlefield }) shouldBe (21 to 1)
            forest.inGraveyard shouldBe true
        }
        paid("two cards exiled from one graveyard, whoever's", Costs.ExileFromSingleGraveyard(2)) {
            val (a, b) = List(2) { opponent.hasInGraveyard(land()) }
            costs(exiling = listOf(a, b)) to costs(exiling = listOf(a, you.hasInGraveyard(land())))
        }
    }

    section("Other than this") {
        paid("another creature sacrificed", Costs.SacrificeAnother(Filter.Creature)) { source ->
            costs(sacrificing = listOf(you.controls(bear))) to costs(sacrificing = listOf(source))
        }
        paid("any number of other creatures sacrificed", Costs.SacrificePermanents(Filter.Creature, excludeSelf = true)) { source ->
            costs(choosing = listOf(you.controls(bear))) to costs(choosing = listOf(source))
        }
        paid("another creature exiled", Costs.ExilePermanentsFixed(1, Filter.Creature.youControl(), excludeSelf = true)) { source ->
            costs(exiling = listOf(you.controls(bear))) to costs(exiling = listOf(source))
        }
        paid("another creature tapped", Costs.TapPermanents(1, excludeSelf = true)) { source ->
            costs(tapping = listOf(you.controls(bear))) to costs(tapping = listOf(source))
        }
    }

    section("From elsewhere") {
        fact("any number of permanents exiled") {
            val source = you.controls(engine(Costs.ExilePermanents(Filter.Artifact)))
            val rocks = List(2) { you.controls(artifact()) }
            you.activates(source) { copy(costPayment = costs(choosing = rocks)) }
            rocks.map { it.zone } shouldBe List(2) { Zone.EXILE }
        }
        rule("608.2h", "a creature exiled is remembered as it was, and leaves its counters and Auras behind") {
            val gauge = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.ExilePermanentsFixed(1, Filter.Creature.youControl())
                    effect = Effects.GainLife(DynamicAmounts.propertyOf(EffectTarget.ExiledAsCost(), EntityNumericProperty.Power))
                }
            })
            val victim = you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val aura = you.resolves(aura { staticAbility { ability = ModifyStats(1, 1) } }, victim)
            you.activates(gauge) { copy(costPayment = costs(exiling = listOf(victim))) }
            resolve()
            you.life shouldBe 24
            Triple(victim.zone, victim.counters(), aura.zone) shouldBe Triple(Zone.EXILE, 0, Zone.GRAVEYARD)
        }
        fact("a counter from another creature") {
            val source = you.controls(engine(Costs.RemoveCounters(1, CounterType.PLUS_ONE_PLUS_ONE, Filter.Creature)))
            illegal { you.activates(source) }
            val other = you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.activates(source) { copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(DistributedCounterRemoval(other.id, CounterType.PLUS_ONE_PLUS_ONE.name, 1)))) }
            resolve()
            (you.life to other.counters()) shouldBe (21 to 0)
        }
        rule("118.3", "two counters from among creatures, one from each of two or both from one, but not fewer") {
            val source = you.controls(engine(Costs.RemoveCounters(2, CounterType.PLUS_ONE_PLUS_ONE, Filter.Creature)))
            val creatures = List(2) { you.controls(bear).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2) }
            fun pay(vararg each: Int) = you.activates(source) {
                copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = creatures.zip(each.toList()).filter { it.second > 0 }
                    .map { (it, n) -> DistributedCounterRemoval(it.id, CounterType.PLUS_ONE_PLUS_ONE.name, n) }))
            }
            illegal { pay(1, 0) }
            pay(1, 1)
            creatures.map { it.counters() } shouldBe listOf(1, 1)
            illegal { pay(2, 0) }
            creatures[0].withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            pay(2, 0)
            resolve()
            (creatures.map { it.counters() } to you.life) shouldBe (listOf(0, 1) to 22)
        }
        for ((whose, cost) in mapOf(
            "its own" to Costs.RemoveCounterFromSelf(CounterType.STUN), "its own, of any kind" to Costs.RemoveCounterFromSelf(null),
            "from a creature" to Costs.RemoveCounters(1, CounterType.STUN, Filter.Creature), "of any kind, from a creature" to Costs.RemoveCounters(1, null, Filter.Creature),
        )) rule("118.3", "a stun counter, $whose, but not one that can't be removed") {
            for (stuck in listOf(true, false)) {
                val source = you.controls(creature(1, 1) { if (stuck) flags(AbilityFlag.CANT_REMOVE_STUN_COUNTERS); activatedAbility { this.cost = cost; effect = gainLife() } }).withCounters(CounterType.STUN, 1)
                fun pay(count: Int) = you.activates(source) { copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(DistributedCounterRemoval(source.id, CounterType.STUN.name, count)))) }
                if (stuck) illegal { pay(1) } else {
                    pay(1)
                    resolve()
                }
                source.counters(CounterType.STUN) shouldBe if (stuck) 1 else 0
            }
            you.life shouldBe 21
        }
        fact("a counter of any kind from itself, and exactly one") {
            val source = you.controls(engine(Costs.RemoveCounterFromSelf(null))).withCounters(CounterType.CHARGE, 2).withCounters(CounterType.STUN, 1)
            fun pay(vararg counters: Pair<CounterType, Int>) = you.activates(source) { copy(costPayment = AdditionalCostPayment(distributedCounterRemovals = counters.map { (kind, n) -> DistributedCounterRemoval(source.id, kind.name, n) })) }
            illegal { pay() }
            illegal { pay(CounterType.CHARGE to 2) }
            illegal { pay(CounterType.AGE to 1) }
            pay(CounterType.CHARGE to 1)
            listOf(CounterType.CHARGE, CounterType.STUN).map { source.counters(it) } shouldBe listOf(1, 1)
            pay(CounterType.STUN to 1)
            pay() // there's only one kind left
            source.counters(CounterType.CHARGE) shouldBe 0
            illegal { pay() }
        }
        rule("701.9b", "a card discarded at random") {
            val source = you.controls(engine(Costs.DiscardAtRandom(1)))
            repeat(3) { you.holds(land()) }
            you.activates(source)
            decision shouldBe null
            (you.hand.size to you.graveyard.size) shouldBe (2 to 1)
            driver.events.filterIsInstance<CardsChosenAtRandomEvent>().single().candidateIds.size shouldBe 3
        }
        rule("608.2h", "a card discarded at random is the one the ability asks about") {
            for ((cost, gained) in listOf("{R}{G}" to 2, "{R}" to 1)) {
                val source = you.controls(creature(1, 1) {
                    activatedAbility {
                        this.cost = Costs.DiscardAtRandom(1)
                        effect = Effects.If(Conditions.DiscardedCardMatches(Filter.Multicolored), then = gainLife(2), otherwise = gainLife())
                    }
                })
                val before = you.life
                val cards = List(2) { you.holds(creature(1, 1, cost = cost)) }
                you.activates(source)
                resolve()
                you.life - before shouldBe gained
                cards.single { it.zone == Zone.HAND }.putInto(Zone.LIBRARY)
            }
        }
        fact("an enchantment returned to its owner's hand, even another player's") {
            val drake = you.casts(creature(2, 1) {
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.PayOrSuffer(Costs.pay.ReturnToHand(Filter.Enchantment, youControl = false), SacrificeSelfEffect) }
            })
            val theirs = opponent.controls(enchantment())
            resolveTop()
            resolveTop()
            if (decision is YesNoDecision) yes()
            if (decision != null) choose(theirs)
            (theirs.zone to drake.onBattlefield) shouldBe (Zone.HAND to true)
        }
        rule("701.59a", "evidence and creature cards, remembered by what exiled them") {
            for (cost in listOf(Costs.CollectEvidence(2, linkToSource = true), Costs.ExileXFromGraveyard(linkToSource = true))) {
                val source = you.controls(creature(1, 1) {
                    activatedAbility { this.cost = cost; effect = gainLife() }
                    activatedAbility { this.cost = Costs.Free; effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) } }
                })
                val card = you.hasInGraveyard(artifact("{2}"))
                you.activates(source, x = 1) { copy(costPayment = costs(exiling = listOf(card))) }
                resolve()
                you.activates(source, index = 1)
                resolve()
                card.zone shouldBe Zone.HAND
                you.does(Effects.Discard(1))
                you.does(card) { Effects.Exile(it) }
            }
        }
        paid("counters of any kinds, but all from one permanent", Costs.RemoveXCounters(count = Amount.Fixed(2), filter = Filter.Artifact, singleObject = true)) {
            val (both, one) = List(2) { you.controls(artifact()).withCounters(CounterType.CHARGE, 1) }
            both.withCounters(CounterType.SHIELD, 1)
            fun removing(vararg from: Pair<Obj, CounterType>) =
                AdditionalCostPayment(distributedCounterRemovals = from.map { (it, type) -> DistributedCounterRemoval(it.id, type.name, 1) })
            removing(both to CounterType.CHARGE, both to CounterType.SHIELD) to removing(both to CounterType.CHARGE, one to CounterType.CHARGE)
        }
        rule("607.2a", "a card exiled to cast it is remembered by the permanent it becomes") {
            val (food, other) = List(2) { you.hasInGraveyard(land()) }
            you.does(other) { Effects.Exile(it) }
            val eater = you.resolves(creature(1, 1) {
                additionalCost(Costs.additional.ExileCards(1, linkToSource = true))
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) } }
            }, with = { copy(additionalCostPayment = costs(exiling = listOf(food))) })
            food.zone shouldBe Zone.EXILE
            you.activates(eater)
            resolve()
            (food.zone to other.zone) shouldBe (Zone.HAND to Zone.EXILE)
        }
        rule("702.167a", "materials for craft, where one that fits two of the kinds asked for counts as either") {
            fun kind(type: String) = creature(1, 1, type = "Creature — $type")
            val throne = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(listOf("Merfolk", "Pirate").map { Filter.Any.withSubtype(it) }, "{4}") }, artifact("")))
            val (both, pirate) = you.controls(kind("Merfolk Pirate")) to you.controls(kind("Pirate"))
            val second = you.controls(kind("Pirate"))
            illegal { you.activates(throne, paying = "{4}") { copy(costPayment = costs(exiling = listOf(pirate, second))) } }
            you.activates(throne, paying = "{4}") { copy(costPayment = costs(exiling = listOf(both, pirate))) }
            listOf(both, pirate).map { it.zone }.toSet() shouldBe setOf(Zone.EXILE)
        }
    }

    section("By the Equipment that lends the ability") {
        fun lending(cost: AbilityCost, effect: Effect) = equipment {
            staticAbility { ability = GrantActivatedAbility(ability = grantedActivatedAbility { this.cost = cost; this.effect = effect }) }
        }
        fun Game.wielding(vararg gear: CardDefinition): Pair<Obj, List<Obj>> {
            val hero = you.controls(bear)
            return hero to gear.map { you.controls(it).also { g -> you.activates(g, hero); resolve() } }
        }
        fact("unattached") {
            val (hero, _) = wielding(lending(Costs.UnattachGrantingPermanent, gainLife()))
            you.activates(hero)
            resolve()
            you.life shouldBe 21
            illegal { you.activates(hero) }
        }
        fact("all its counters removed") {
            val (hero, gear) = wielding(lending(Costs.RemoveAllCountersFromGrantingPermanent(CounterType.AIM), Effects.GainLife(DynamicAmounts.countersRemovedAsCost())))
            gear.single().withCounters(CounterType.AIM, 3)
            you.activates(hero)
            resolve()
            (you.life to gear.single().counters(CounterType.AIM)) shouldBe (23 to 0)
        }
    }

    section("With an activated ability's own keywords") {
        rule("702.67a", "fortify attaches it to a land") {
            val garrison = you.controls(permanent("Artifact — Fortification") {
                staticAbility { ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Group.attachedCreature()) }
                fortifyAbility("{1}")
            })
            illegal { you.activates(garrison, you.controls(bear), paying = "{1}") }
            val soil = you.controls(land())
            you.activates(garrison, soil, paying = "{1}")
            resolve()
            (soil has Keyword.INDESTRUCTIBLE) shouldBe true
        }
        rule("701.67a", "waterbend is paid for with artifacts and creatures too") {
            val leaper = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana("{2}"); hasWaterbend = true; effect = gainLife() } })
            val helper = you.controls(artifact())
            you.activates(leaper, paying = "{1}") { copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = setOf(helper.id))) }
            helper.isTapped shouldBe true
        }
        rule("702.122a", "crew, only once each turn") {
            val truck = you.controls(creature(3, 3, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(1, onceEachTurn = true)) })
            repeat(2) { round ->
                val driver = you.controls(bear)
                val crew = { you.takes { CrewVehicle(it, truck.id, listOf(driver.id)) } }
                if (round == 0) { crew(); resolve() } else illegal { crew() }
            }
        }
    }

    section("In place of a spell's mana cost") {
        fact("each other player gains life") {
            val silence = you.holds(instant("{5}", text = { selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.ZERO, additionalCosts = listOf(Costs.additional.OthersGainLife(6, eachOtherPlayer = true))) }) { effect = gainLife() })
            you.casts(silence, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE))
            opponent.life shouldBe 26
        }
        rule("702.8a", "or flash, for a price") {
            val card = you.holds(creature(1, 1, cost = "{1}") { keywordAbility(KeywordAbility.flashKicker("{2}")) })
            advanceTo(Step.BEGIN_COMBAT)
            illegal { you.casts(card, paying = "{1}") }
            you.casts(card, paying = "{3}", with = paying(ChoiceSlot.KICKED))
        }
        rule("702.185a", "warp from the graveyard") {
            val culler = you.hasInGraveyard(creature(2, 2, cost = "{4}") { keywordAbility(KeywordAbility.Warp(ManaCost.parse("{1}"), additionalCost = Costs.additional.PayLife(2), fromGraveyard = true)) })
            you.casts(culler, paying = "{1}", with = via(AlternativeCostType.WARP))
            you.life shouldBe 18
        }
        fact("exiling the top black cards of your graveyard, not deeper ones") {
            val dark = instant("{5}", text = { selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.parse("{0}"),
                additionalCosts = listOf(Costs.additional.ExileCards(count = 1, filter = Filter.Any.withColor(Color.BLACK), topOnly = true))) }) { effect = gainLife() }
            val (deep, top) = List(2) { you.hasInGraveyard(creature(1, 1, cost = "{B}")) }
            val white = you.hasInGraveyard(creature(1, 1, cost = "{W}"))
            for (wrong in listOf(deep, white)) illegal { you.casts(dark, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(wrong)))) }
            you.resolves(dark, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE, costs(exiling = listOf(top))))
            you.life shouldBe 21
        }
    }
})
