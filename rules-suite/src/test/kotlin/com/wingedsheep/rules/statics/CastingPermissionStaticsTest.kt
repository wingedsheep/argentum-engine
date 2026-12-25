package com.wingedsheep.rules.statics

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
import com.wingedsheep.engine.core.*
import com.wingedsheep.sdk.scripting.AdditionalCost

/** Static abilities that open up other zones, other costs and other times to cast and play from. */
class CastingPermissionStaticsTest : RulesTest({

    val creatures = Filter.Creature
    val lands = Filter.Land
    val bear = creature(2, 2, cost = "{2}")
    val free: CastSpell.() -> CastSpell = { copy(useWithoutPayingManaCost = true) }

    section("From the top of the library") {
        fact("lands, and spells of a kind") {
            you.controls(static(PlayLandsAndCastFilteredFromTopOfLibrary(creatures)))
            val instant = you.hasOnTopOfLibrary(spell(gainLife()))
            illegal { you.casts(instant) }
            you.does(instant) { Effects.Exile(it) }
            you.resolves(you.hasOnTopOfLibrary(bear), paying = "{2}")
            you.plays(you.hasOnTopOfLibrary(land()))
        }
        fact("only so many spells each turn") {
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures, maxCastsPerTurn = 1)))
            you.resolves(you.hasOnTopOfLibrary(bear), paying = "{2}")
            illegal { you.casts(you.hasOnTopOfLibrary(bear), paying = "{2}") }
        }
        fact("for another cost") {
            you.controls(static(PlayFromTopWithAlternativeCost(withoutPayingManaCost = true)))
            you.casts(you.hasOnTopOfLibrary(bear), paying = "")
        }
        rule("702.170a", "plotted, for its mana cost") {
            you.controls(static(PlotFromTopOfLibrary()))
            val top = you.hasOnTopOfLibrary(bear)
            you.takes("{2}") { PlotCard(it, top.id, PaymentStrategy.FromPool) }
            top.zone shouldBe Zone.EXILE
        }
        fact("one land or spell each turn, and something happens when it's played that way") {
            you.controls(enchantment {
                staticAbility { ability = PlayLandsAndCastFilteredFromTopOfLibrary(Filter.Artifact, oncePerTurn = true) }
                triggeredAbility {
                    trigger = Triggers.or(Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.LIBRARY))), Triggers.you.playsLandFrom(Zone.LIBRARY))
                    triggerRestriction = Conditions.TriggeringCardPlayedWithSourcePermission
                    effect = gainLife()
                }
            })
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures)))
            you.resolves(you.hasOnTopOfLibrary(bear), paying = "{2}")
            you.life shouldBe 20
            you.plays(you.hasOnTopOfLibrary(land()))
            resolve()
            you.life shouldBe 21
            illegal { you.casts(you.hasOnTopOfLibrary(artifact())) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.resolves(you.hasOnTopOfLibrary(artifact()))
            you.life shouldBe 22
        }
    }

    section("From the graveyard") {
        fact("spells of a kind, and lands") {
            val lurrus = you.controls(static(MayCastFromGraveyard(creatures, oncePerTurn = true)))
            you.resolves(you.hasInGraveyard(bear), paying = "{2}")
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
            val land = you.hasInGraveyard(land())
            illegal { you.plays(land) }
            you.does(lurrus) { Effects.Destroy(it) }
            you.controls(static(MayPlayLandsFromGraveyard))
            you.plays(land)
        }
        fact("one permanent of each type") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.resolves(you.hasInGraveyard(bear), paying = "{2}")
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
            you.resolves(you.hasInGraveyard(artifact()))
            you.plays(you.hasInGraveyard(land()))
        }
        fact("itself") {
            val squee = you.hasInGraveyard(creature(2, 1, cost = "{1}") {
                staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD, Zone.EXILE)) }
            })
            you.resolves(squee, paying = "{1}")
            squee.onBattlefield shouldBe true
        }
        fact("itself, for a price of its own") {
            val monarch = you.hasInGraveyard(creature(2, 2, cost = "{5}") {
                staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD), alternativeManaCost = ManaCost.parse("{1}")) }
            })
            you.resolves(monarch, paying = "{1}", with = via(AlternativeCostType.SELF_ZONE))
        }
        fact("only the top card") {
            you.controls(static(MayCastFromGraveyard(creatures, topOnly = true)))
            val (bottom, top) = List(2) { you.hasInGraveyard(creature(1, 1)) }
            illegal { you.casts(bottom) }
            you.casts(top)
        }
    }

    section("Keywords for cards in the graveyard") {
        fun Section.lends(words: String, ability: StaticAbility, setUp: Game.(Obj) -> CastSpell.() -> CastSpell) = fact(words) {
            val granter = you.controls(static(ability))
            val spell = you.hasInGraveyard(instant("{1}") { effect = gainLife() })
            you.casts(spell, paying = "{1}", with = setUp(granter))
            resolve()
            you.life shouldBe 21
        }
        val instants = Filter.Instant
        lends("flashback", GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, instants)) { via(AlternativeCostType.FLASHBACK) }
        lends("beam me up", GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.BeamMeUp(), instants)) { granter ->
            val crew = you.controls(bear)
            val beam = via(AlternativeCostType.BEAM_ME_UP, costs(returning = listOf(crew)));
            { beam().copy(beamMeUpSource = granter.id) }
        }
        lends("escape", GraveyardCardsHaveEscape(instants, additionalCost = Costs.additional.ExileOtherCards(1))) {
            val fuel = you.hasInGraveyard(land())
            via(AlternativeCostType.ESCAPE, costs(exiling = listOf(fuel)))
        }
        rule("702.138a", "escape, exiling other cards but not itself") {
            you.controls(static(GraveyardCardsHaveEscape(instants, additionalCost = Costs.additional.ExileOtherCards(1))))
            val spell = you.hasInGraveyard(instant("{1}") { effect = gainLife() })
            illegal { you.casts(spell, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(spell)))) }
            driver.legalActions(you.id).none { (it.action as? CastSpell)?.cardId == spell.id && it.affordable } shouldBe true
        }
        fact("mayhem") {
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Mayhem, instants)))
            val spell = you.holds(instant("{1}") { effect = gainLife() })
            you.does(Effects.Discard(1))
            you.casts(spell, paying = "{1}", with = via(AlternativeCostType.MAYHEM))
        }
        fact("dredge") {
            you.controls(static(GraveyardCardsHaveDredge(lands, 2)))
            val land = you.hasInGraveyard(land())
            you.does(Effects.DrawCards(1))
            yes()
            land.zone shouldBe Zone.HAND
            you.graveyard.size shouldBe 3 // the two milled, and the spell
        }
        fact("sneak") {
            you.controls(static(GraveyardCreaturesHaveSneak(ManaCost.parse("{1}"))))
            val rat = you.hasInGraveyard(bear)
            val attacker = you.controls(creature(1, 1))
            attack(attacker)
            block()
            you.casts(rat, paying = "{1}", with = via(AlternativeCostType.SNEAK, costs(returning = listOf(attacker))))
            resolve()
            rat.onBattlefield shouldBe true
        }
    }

    section("From exile") {
        fact("cards in exile, or exiled with it") {
            you.controls(static(MayPlayCardsFromExile(creatures)))
            you.casts(you.hasInExile(bear), paying = "{2}")
            resolve()
            val vault = you.controls(enchantment {
                staticAbility { ability = GrantMayCastFromLinkedExile() }
                activatedAbility { cost = Costs.Free; val card = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(card) }
            })
            val (first, second) = List(2) { opponent.hasInGraveyard(spell(gainLife(), "{1}")) }
            listOf(first, second).forEach { you.activates(vault, it); resolve() }
            illegal { you.casts(you.hasInExile(spell(gainLife(), "{1}")), paying = "{1}") }
            you.casts(first, paying = "{1}")
            resolve()
            you.does(vault) { Effects.RemoveAllAbilities(it) }
            illegal { you.casts(second, paying = "{1}") }
        }
    }

    section("From another player's hand") {
        fact("their spells and lands") {
            val card = opponent.holds(bear)
            illegal { you.casts(card, paying = "{2}") }
            you.does(opponent) { Effects.GrantStaticAbility(PlayFromHandOf(it), EffectTarget.Controller) }
            you.casts(card, paying = "{2}")
            resolve()
            card.controller shouldBe you
        }
    }

    section("For another cost") {
        fact("nothing at all, once each turn") {
            you.controls(static(MayCastWithoutPayingManaCost(controllerOnly = true, spellFilter = creatures, oncePerTurn = true)))
            you.resolves(bear, paying = "", with = free)
            illegal { you.casts(bear, paying = "", with = free) }
        }
        fact("a fixed one") {
            you.controls(static(GrantAlternativeCastingCost("{W}", spellFilter = creatures)))
            you.casts(bear, paying = "{W}", with = via(AlternativeCostType.GRANTED))
        }
        rule("702.119a", "emerge") {
            opponent.controls(static(GrantEmergeToOwnSpells(creatures)))
            val fodder = you.controls(creature(1, 1, cost = "{1}"))
            illegal { you.casts(bear, paying = "{1}", with = via(AlternativeCostType.EMERGE, costs(sacrificing = listOf(fodder)))) }
            you.controls(static(GrantEmergeToOwnSpells(creatures)))
            you.casts(bear, paying = "{1}", with = via(AlternativeCostType.EMERGE, costs(sacrificing = listOf(fodder))))
        }
        rule("702.188a", "web-slinging") {
            you.controls(static(GrantWebSlingingToSpells(ManaCost.parse("{W}"), creatures)))
            val tapped = you.controls(creature(1, 1), tapped = true)
            you.casts(creature(5, 5, cost = "{5}"), paying = "{W}", with = via(AlternativeCostType.WEB_SLINGING, costs(returning = listOf(tapped))))
        }
        rule("702.185a", "warp") {
            you.controls(static(GrantWarpToCardsInHand(creatures, ManaCost.parse("{1}"))))
            val drone = you.resolves(creature(5, 5, cost = "{5}"), paying = "{1}", with = via(AlternativeCostType.WARP))
            advanceTo(Step.END)
            resolve()
            drone.zone shouldBe Zone.EXILE
        }
        rule("702.35a", "madness, for its mana cost") {
            you.controls(static(GrantMadnessToOwnedCards(Filter.Instant)))
            you.holds(instant("{1}") { effect = gainLife() })
            you.does(Effects.Discard(1))
            you.addMana("{1}")
            yes()
            resolve()
            you.life shouldBe 21
        }
        rule("702.94a", "miracle") {
            you.controls(static(GrantMiracleToCardsInHand(Filter.Instant, ManaCost.parse("{W}"))))
            you.hasOnTopOfLibrary(instant("{7}") { effect = gainLife() })
            you.does(Effects.DrawCards(1))
            yes()
            resolve()
            you.addMana("{W}")
            yes()
            resolve()
            you.life shouldBe 21
        }
        rule("702.29a", "cycling") {
            val granter = you.controls(static(GrantCyclingToCardsInHand(creatures, KeywordAbility.cycling("{1}") as KeywordAbility.Cycling)))
            val card = you.holds(bear)
            you.takes("{1}") { CycleCard(it, card.id, PaymentStrategy.FromPool, grantedBy = granter.id) }
            you.controls(static(FreeCyclingCosts))
            val other = you.holds(bear)
            you.takes { CycleCard(it, other.id, PaymentStrategy.FromPool, grantedBy = granter.id) }
            resolve()
            you.hand.size shouldBe 2
        }
        rule("702.143a", "foretell, even on another player's turn, for less") {
            you.controls(static(GrantForetellToCardsInHand(creatures, costReduction = 2)))
            you.controls(static(MayForetellOnAnyTurn))
            you.controls(static(ModifySpecialActionCost(SpecialActionKind.FORETELL, CostModification.ReduceGeneric(1))))
            val card = you.holds(creature(4, 4, cost = "{4}"))
            advanceTo(Step.UPKEEP, opponent)
            givePriorityTo(you)
            you.takes("{1}") { ForetellCard(it, card.id, PaymentStrategy.FromPool) }
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(card, paying = "{2}")
        }
        rule("118.9", "life equal to the spell's mana value, once each turn") {
            you.controls(static(GrantAlternativeCastingCost("{0}", additionalCosts = listOf(Costs.additional.PayLifeEqualToManaValueOfSpell), spellFilter = Filter.Enchantment, oncePerTurn = true, duringYourTurnOnly = true)))
            val (first, second) = List(2) { you.holds(enchantment("{4}")) }
            val granted = via(AlternativeCostType.GRANTED)
            you.resolves(first, paying = "", with = granted)
            you.life shouldBe 16
            illegal { you.casts(second, paying = "", with = granted) }
            advanceToNextTurn(); advanceToNextTurn()
            you.casts(second, paying = "", with = granted)
            you.life shouldBe 12
        }
        rule("702.143a", "foretell, and later cast as either face for that face's cost, less {2}") {
            you.controls(static(GrantForetellToCardsInHand(Filter.Nonland, costReduction = 2)))
            val god = you.holds(CardDefinition.modalDoubleFacedPermanent(creature(2, 4, cost = "{4}"), artifact("{3}")))
            you.takes("{2}") { ForetellCard(it, god.id, PaymentStrategy.FromPool) }
            advanceToNextTurn(); advanceToNextTurn()
            val back = via(AlternativeCostType.MODAL_BACK_FACE)
            illegal { you.casts(god, paying = "", with = back) }
            legal { you.casts(god, paying = "{2}") }
            you.resolves(god, paying = "{1}", with = back)
            (god.onBattlefield to god.isCreature) shouldBe (true to false)
        }
    }

    section("With something extra") {
        rule("702.175a", "offspring") {
            you.controls(static(GrantOffspringToOwnSpells(ManaCost.parse("{2}"), creatures)))
            you.resolves(creature(3, 3, cost = "{1}"), paying = "{3}", with = paying(ChoiceSlot.OFFSPRING))
            you.tokens.single().stats shouldBe (1 to 1)
        }
        rule("702.51a", "convoke") {
            you.controls(static(GrantKeywordToOwnSpells(Keyword.CONVOKE)))
            val helper = you.controls(creature(1, 1))
            you.casts(bear, paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment())))
            }
            helper.isTapped shouldBe true
        }
        fact("mana for counters") {
            you.controls(static(AdditionalManaForEntryCounters(creatures)))
            you.resolves(bear, paying = "{5}", with = { copy(additionalManaForCounters = 3) }).counters() shouldBe 3
        }
        fact("a sacrifice for each symbol of a color") {
            you.controls(static(SacrificePerManaSymbol(Color.BLACK, lands)))
            val fodder = List(2) { you.controls(land()) }
            val spell = spell(gainLife(), "{B}{B}")
            illegal { you.casts(spell, paying = "{B}{B}", with = { copy(additionalCostPayment = costs(sacrificing = fodder.take(1))) }) }
            you.casts(spell, paying = "{B}{B}", with = { copy(additionalCostPayment = costs(sacrificing = fodder)) })
        }
        rule("702.51a", "convoke, for only the first spell each turn") {
            you.controls(static(GrantKeywordToOwnSpells(Keyword.CONVOKE, firstEachTurn = true)))
            fun convoke() = you.controls(creature(1, 1)).let { helper ->
                you.resolves(bear, paying = "{1}", with = { copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment()))) })
            }
            convoke()
            illegal { convoke() }
            advanceToNextTurn()
            advanceToNextTurn()
            convoke()
        }
        rule("702.126a", "convoke and improvise together, but no permanent for both, no plain creature for improvise and nothing tapped") {
            val blueprint = you.holds(instant("{2}", text = { keywords(Keyword.CONVOKE, Keyword.IMPROVISE) }) { effect = gainLife() })
            val (bear, golem) = you.controls(creature(1, 1)) to you.controls(creature(1, 1, type = "Artifact Creature — Golem"))
            val spent = you.controls(creature(1, 1), tapped = true)
            fun with(convoke: Obj, improvise: Obj): CastSpell.() -> CastSpell =
                { copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(convoke.id to ConvokePayment()), tapForGenericPermanents = setOf(improvise.id))) }
            for ((one, other) in listOf(golem to golem, golem to bear, spent to golem)) illegal { you.casts(blueprint, paying = "", with = with(one, other)) }
            you.casts(blueprint, paying = "", with = with(bear, golem))
            (bear.isTapped to golem.isTapped) shouldBe (true to true)
        }
    }

    section("At another time") {
        rule("702.8a", "as though they had flash") {
            you.controls(static(GrantFlashToSpellType(creatures, controllerOnly = true)))
            illegal { opponent.casts(bear, paying = "{2}") }
            opponent.controls(static(GrantFlashToSpellType(creatures, controllerOnly = true)))
            opponent.casts(bear, paying = "{2}")
            you.controls(static(GrantFlashToSpellType(creatures)))
            opponent.controls(static(GrantFlashToSpellType(Filter.Artifact)))
            illegal { opponent.casts(enchantment()) }
            opponent.casts(artifact())
        }
        fact("only the first one each turn") {
            you.controls(static(GrantFlashToSpellType(creatures, controllerOnly = true, nthOfTypePerTurn = 1)))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.casts(creature(1, 1))
            illegal { you.casts(creature(1, 1)) }
        }
        fact("only Auras that enchant creatures") {
            you.controls(static(GrantFlashToSpellType(Filter.Enchantment.withSubtype("Aura"), controllerOnly = true, enchantFilter = creatures)))
            val host = you.controls(bear)
            val forest = you.controls(land())
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            illegal { you.casts(aura(enchants = TargetFilter.Land), forest) }
            you.casts(aura(), host)
        }
        fact("creature cards you own have flash, but creatures don't") {
            you.controls(static(GrantKeyword(Keyword.FLASH, Group(creatures), reach = KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD)))
            val bear = you.controls(creature(1, 1))
            (bear has Keyword.FLASH) shouldBe false
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.casts(creature(1, 1))
        }
        fact("the top card of your library, as though it had flash") {
            you.controls(static(CastSpellTypesFromTopOfLibrary(creatures, asThoughFlash = true)))
            val bear = you.hasOnTopOfLibrary(creature(1, 1))
            advanceTo(Step.BEGIN_COMBAT)
            you.casts(bear)
        }
    }

    section("On cascade") {
        rule("702.85b", "a land among the exiled cards enters tapped") {
            you.controls(static(CascadeMayPutOntoBattlefield()))
            you.hasOnTopOfLibrary(instant("{1}") { effect = gainLife() })
            val land = you.hasOnTopOfLibrary(land())
            you.casts(creature(3, 3, Keyword.CASCADE, cost = "{3}") {
                triggeredAbility { trigger = Triggers.self.isCast(); effect = Effects.Cascade }
            }, paying = "{3}")
            resolveTop()
            choose(land)
            listOf(land.onBattlefield, land.isTapped) shouldBe listOf(true, true)
            yes()
            resolve()
            you.life shouldBe 21
        }
    }

    section("Searching") {
        fact("control of a search follows each pick from the remainder of that search") {
            you.controls(static(ControlOpponentsLibrarySearches))
            val forest = opponent.hasOnTopOfLibrary(land("Land — Forest"))
            val dual = opponent.hasOnTopOfLibrary(land("Land — Forest Plains"))
            val left = opponent.hasOnTopOfLibrary(land("Land — Plains"))
            opponent.does(Effects.Pipeline {
                val cards = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
                val first = chooseUpToSplit(1, cards, filter = Filters.ForestCard, showAllCards = true)
                val second = chooseUpToSplit(1, first.remainder, filter = Filters.PlainsCard, showAllCards = true)
                move(exclude(cards, second.remainder), CardDestination.ToZone(Zone.BATTLEFIELD))
            })
            decision!!.playerId shouldBe you.id
            choose(forest)
            decision!!.playerId shouldBe you.id
            choose(dual)
            forest.zone shouldBe Zone.EXILE
            dual.zone shouldBe Zone.EXILE
            left.zone shouldBe Zone.LIBRARY
        }
        fact("your opponents' searches are yours") {
            you.controls(static(ControlOpponentsLibrarySearches))
            val prize = opponent.hasOnTopOfLibrary(creature(9, 9))
            opponent.does(Patterns.Library.searchLibrary(creatures))
            decision!!.playerId shouldBe you.id
            choose(prize)
            prize.zone shouldBe Zone.EXILE
            you.casts(prize)
        }
    }
})
