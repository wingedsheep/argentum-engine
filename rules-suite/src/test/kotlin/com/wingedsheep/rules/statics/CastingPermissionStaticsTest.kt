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

    section("Graveyard play rules") {
        val borrow = Effects.GrantStaticAbility(GraveyardPlayRule(GraveyardPlayRule.Mode.OTHERS_AS_OWN), EffectTarget.Controller)
        val prohibit = Effects.ForEachPlayer(
            Player.EachOtherPlayer,
            Effects.GrantStaticAbility(GraveyardPlayRule(GraveyardPlayRule.Mode.PROHIBIT_OWN), EffectTarget.Controller),
        )
        val flashback = instant("{3}", text = { keywordAbility(KeywordAbility.flashback("{1}")) }) { effect = gainLife() }

        fact("a player can use flashback in another graveyard only for its flashback cost") {
            val card = opponent.hasInGraveyard(flashback)
            illegal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
            you.does(prohibit then borrow)
            illegal { opponent.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
            illegal { you.casts(card, paying = "{3}") }
            illegal { you.casts(card, paying = "", with = via(AlternativeCostType.FLASHBACK)) }
            you.resolves(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            you.life shouldBe 21
            opponent.graveyard shouldNotContain card
            opponent.exile shouldContain card
        }

        fact("a separate permission can cast a card with flashback normally without exiling it") {
            val card = opponent.hasInGraveyard(flashback)
            you.controls(static(MayCastFromGraveyard(Filter.Instant)))
            you.does(borrow)
            you.resolves(card, paying = "{3}")
            opponent.graveyard shouldContain card
            you.resolves(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            opponent.exile shouldContain card
        }

        fact("a creature can reduce the harmonize cost, never an ordinary graveyard cast") {
            val singer = you.controls(bear)
            val tap = AlternativePaymentChoice(harmonizeCreature = singer.id)
            val song = instant("{2}{U}", text = { keywordAbility(KeywordAbility.harmonize("{4}{U}")) }) { effect = gainLife() }
            val card = opponent.hasInGraveyard(song)
            you.controls(static(MayCastFromGraveyard(Filter.Instant)))
            you.does(borrow)
            illegal { you.casts(card, paying = "{U}") { copy(alternativePayment = tap) } }
            you.resolves(card, paying = "{2}{U}")
            opponent.graveyard shouldContain card
            singer.isTapped shouldBe false
            you.resolves(card, paying = "{2}{U}") {
                via(AlternativeCostType.HARMONIZE)().copy(alternativePayment = tap)
            }
            singer.isTapped shouldBe true
            opponent.exile shouldContain card
        }

        fact("an unnamed flashback cast of a spell with overload still needs and affects only its target") {
            val card = opponent.hasInGraveyard(instant("{1}{U}", text = {
                keywordAbility(KeywordAbility.overload("{6}{U}"))
            }) {
                val victim = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.ReturnToHand(victim)
                overloadEffect = Patterns.Group.returnAllToHand(Group(Filter.Creature.opponentControls()))
            })
            opponent.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant)))
            val first = opponent.controls(bear)
            val second = opponent.controls(bear)
            you.does(borrow)
            you.addMana("{1}{U}")
            val legacy = CastSpell(you.id, card.id, useAlternativeCost = true, paymentStrategy = PaymentStrategy.FromPool)
            driver.submit(legacy).error shouldNotBe null
            driver.submit(legacy.copy(targets = listOf(chosenTarget(first)))).error shouldBe null
            resolve()
            opponent.hand shouldContain first
            second.onBattlefield shouldBe true
            opponent.exile shouldContain card
        }

        fact("an unnamed alternative cast can tap a creature only when it pays harmonize") {
            val singer = you.controls(bear)
            val tap = AlternativePaymentChoice(harmonizeCreature = singer.id)
            val card = opponent.hasInGraveyard(instant("{2}{U}", text = {
                keywordAbility(KeywordAbility.harmonize("{4}{U}"))
            }) { effect = gainLife() })
            you.does(borrow)
            val both = opponent.hasInGraveyard(instant("{2}{U}", text = {
                keywordAbility(KeywordAbility.flashback("{4}{U}"))
                keywordAbility(KeywordAbility.harmonize("{4}{U}"))
            }) { effect = gainLife() })
            you.addMana("{2}{U}")
            // The first applicable cost on the dual-keyword card is flashback.
            driver.submit(CastSpell(
                you.id, both.id, useAlternativeCost = true, paymentStrategy = PaymentStrategy.FromPool, alternativePayment = tap,
            )).error shouldNotBe null
            singer.isTapped shouldBe false
            // An older client can request an alternative cost without naming the keyword.
            driver.submit(CastSpell(
                you.id, card.id, useAlternativeCost = true, paymentStrategy = PaymentStrategy.FromPool, alternativePayment = tap,
            )).error shouldBe null
            singer.isTapped shouldBe true
            resolve()
            opponent.exile shouldContain card
        }

        fact("a graveyard permission's life payment is owed even if the request omits it") {
            val card = opponent.hasInGraveyard(instant("{1}") { effect = gainLife(2) })
            you.controls(static(MayCastFromGraveyard(Filter.Instant, lifeCost = 1)))
            you.does(borrow)
            illegal { you.casts(card, paying = "{1}") }
            illegal { you.casts(card, paying = "{1}") { copy(graveyardLifeCost = 2) } }
            you.casts(card, paying = "{1}") { copy(graveyardLifeCost = 1) }
            you.life shouldBe 19
            resolve()
            you.life shouldBe 21
        }

        fact("only a cast through the forage permission owes forage and gets a finality counter") {
            val self = creature(2, 1, cost = "{1}") {
                staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD)) }
            }
            val first = opponent.hasInGraveyard(self)
            val second = opponent.hasInGraveyard(self)
            you.does(borrow)
            you.does(Effects.GrantCastCreaturesFromGraveyardWithForage())
            val fuel = List(3) { you.hasInGraveyard(land()) }
            you.resolves(first, paying = "{1}")
            first.counters(CounterType.FINALITY) shouldBe 0
            you.graveyard shouldContainAll fuel
            val forage = driver.legalActions(you.id).mapNotNull { it.action as? CastSpell }
                .single { it.cardId == second.id && it.graveyardCastRider?.forage == true }
            you.resolves(second, paying = "{1}") {
                copy(graveyardCastRider = forage.graveyardCastRider, additionalCostPayment = costs(exiling = fuel))
            }
            second.counters(CounterType.FINALITY) shouldBe 1
            you.exile shouldContainAll fuel
        }

        fact("a self-cast and an escape cast leave the per-type creature permission unspent") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val self = opponent.hasInGraveyard(creature(2, 1, cost = "{1}") {
                staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD)) }
            })
            val escape = opponent.hasInGraveyard(creature(3, 3, cost = "{4}") {
                keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1)))
            })
            val fuel = you.hasInGraveyard(land())
            you.resolves(self, paying = "{1}")
            you.resolves(escape, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(fuel))))
            you.resolves(opponent.hasInGraveyard(bear), paying = "{2}")
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
        }

        fact("paying a self-cast tax leaves the per-type allowance for another creature") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val self = opponent.hasInGraveyard(creature(2, 1, cost = "{2}") {
                staticAbility {
                    ability = MayCastSelfFromZones(
                        listOf(Zone.GRAVEYARD), costModification = CostModification.IncreaseGeneric(1),
                    )
                }
            })
            you.resolves(self, paying = "{3}")
            you.resolves(opponent.hasInGraveyard(bear), paying = "{2}")
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
        }

        fact("playing cards milled with permission keeps the per-type creature and land allowances") {
            you.controls(static(GrantAdditionalLandDrop()))
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val first = you.hasOnTopOfLibrary(bear)
            val soil = you.hasOnTopOfLibrary(land())
            you.does(Effects.Pipeline {
                val milled = gather(CardSource.TopOfLibrary(2))
                toGraveyard(milled)
                run(Effects.GrantMayPlayFromExile(milled))
            })
            you.resolves(first, paying = "{2}")
            you.plays(soil)
            you.resolves(opponent.hasInGraveyard(bear), paying = "{2}")
            you.plays(opponent.hasInGraveyard(land()))
        }

        fact("a graveyard choice cannot be reused for a card in hand") {
            val source = you.controls(static(MayPlayCardsFromExile(Filter.Permanent, oncePerTurn = true, zones = setOf(Zone.GRAVEYARD))))
            you.controls(static(MayPlayPermanentsFromGraveyard))
            val card = you.holds(creature(1, 1))
            illegal { you.casts(card) { copy(graveyardCastRider = GraveyardCastRiderSelection(oncePerTurnPlaySource = source.id)) } }
            illegal { you.casts(card) { copy(graveyardCastRider = GraveyardCastRiderSelection(permanentType = CardType.CREATURE)) } }
            you.resolves(card)
        }

        fact("an unspecified graveyard cast saves a shared once-per-turn play for a second creature") {
            you.controls(static(MayPlayCardsFromExile(Filter.Permanent, oncePerTurn = true, zones = setOf(Zone.GRAVEYARD))))
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            you.resolves(opponent.hasInGraveyard(bear), paying = "{2}")
            val second = you.hasInGraveyard(creature(1, 1))
            val remaining = you.legalActions.filterIsInstance<CastSpell>().single { it.cardId == second.id }
            remaining.graveyardCastRider?.permanentType shouldBe null
            you.resolves(second)
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
        }

        fact("choosing the shared play preserves the type allowance and a spent choice cannot use it") {
            val source = you.controls(static(MayPlayCardsFromExile(Filter.Permanent, oncePerTurn = true, zones = setOf(Zone.GRAVEYARD))))
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val first = opponent.hasInGraveyard(creature(1, 1))
            val second = you.hasInGraveyard(creature(1, 1))
            val offers = you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == first.id }
            val play = GraveyardCastRiderSelection(oncePerTurnPlaySource = source.id)
            offers.map { it.graveyardCastRider } shouldContainExactlyInAnyOrder listOf(
                play, GraveyardCastRiderSelection(permanentType = CardType.CREATURE),
            )
            you.resolves(first) { copy(graveyardCastRider = play) }
            illegal { you.casts(second) { copy(graveyardCastRider = play) } }
            you.resolves(second)
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
        }

        fact("a per-type permission follows a change of control for both spells and lands") {
            val source = you.controls(static(MayPlayPermanentsFromGraveyard))
            val spell = opponent.hasInGraveyard(bear)
            val soil = opponent.hasInGraveyard(land())
            you.does(borrow)
            opponent.does(source) { Effects.GainControl(it) }
            illegal { you.casts(spell, paying = "{2}") }
            illegal { you.plays(soil) }
            val theirs = opponent.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(theirs) { Effects.GainControl(it) }
            you.resolves(spell, paying = "{2}")
            you.plays(soil)
            illegal { you.casts(you.hasInGraveyard(bear), paying = "{2}") }
        }

        fact("a temporary graveyard cast permission follows control of the permanent with the grant") {
            val source = you.controls(artifact())
            val spell = opponent.hasInGraveyard(bear)
            you.does(borrow)
            you.does(source) { Effects.GrantStaticAbility(MayCastFromGraveyard(creatures), it) }
            opponent.does(source) { Effects.GainControl(it) }
            illegal { you.casts(spell, paying = "{2}") }
            val theirs = opponent.controls(artifact())
            opponent.does(theirs) { Effects.GrantStaticAbility(MayCastFromGraveyard(creatures), it) }
            you.does(theirs) { Effects.GainControl(it) }
            you.resolves(spell, paying = "{2}")
        }

        fact("a per-type cast uses just the chosen type and checks that the card has it") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val card = opponent.hasInGraveyard(creature(2, 1, type = "Artifact Creature — Bear"))
            val types = you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == card.id }
                .mapNotNull { it.graveyardCastRider?.permanentType }
            types shouldContainExactlyInAnyOrder listOf(CardType.CREATURE, CardType.ARTIFACT)
            illegal {
                you.casts(card) { copy(graveyardCastRider = GraveyardCastRiderSelection(permanentType = CardType.ENCHANTMENT)) }
            }
            you.resolves(card) { copy(graveyardCastRider = GraveyardCastRiderSelection(permanentType = CardType.ARTIFACT)) }
            you.resolves(you.hasInGraveyard(bear), paying = "{2}")
            illegal { you.casts(you.hasInGraveyard(artifact())) }
        }

        fact("a kicked cast in another graveyard names the chosen type allowance or life payment") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.controls(static(MayCastFromGraveyard(creatures)))
            you.controls(static(MayCastFromGraveyard(creatures, lifeCost = 1)))
            you.does(borrow)
            val card = opponent.hasInGraveyard(creature(2, 1, type = "Artifact Creature — Bear", name = "Tin Bear") {
                keywordAbility(KeywordAbility.kicker("{1}"))
            })
            you.addMana("{1}")
            val choices = driver.legalActions(you.id).mapNotNull { offer ->
                val cast = offer.action as? CastSpell ?: return@mapNotNull null
                if (!offer.affordable || cast.cardId != card.id || cast.declaredCostSlot != ChoiceSlot.KICKED) return@mapNotNull null
                Triple(cast.graveyardCastRider?.permanentType, cast.graveyardLifeCost, offer.description)
            }
            choices shouldContainExactlyInAnyOrder listOf(
                Triple(CardType.ARTIFACT, 0, "Cast Tin Bear (use artifact allowance) (Kicked)"),
                Triple(CardType.CREATURE, 0, "Cast Tin Bear (use creature allowance) (Kicked)"),
                Triple(null, 0, "Cast Tin Bear (Kicked)"),
                Triple(null, 1, "Cast Tin Bear (pay 1 life) (Kicked)"),
            )
        }

        fact("ordinary and kicked graveyard offers distinguish the spell's exile conditions") {
            for (rider in CastThisWayExile.entries) {
                you.controls(static(MayCastFromGraveyard(Filter.Instant, oncePerTurn = true, exileCastThisWay = rider)))
            }
            you.does(borrow)
            val card = opponent.hasInGraveyard(instant("{R}", text = {
                keywordAbility(KeywordAbility.kicker("{4}"))
            }) { effect = gainLife() })
            you.addMana("{4}{R}")
            val offers = driver.legalActions(you.id).mapNotNull { offer ->
                val cast = offer.action as? CastSpell ?: return@mapNotNull null
                if (cast.cardId != card.id || !offer.affordable) return@mapNotNull null
                Triple(cast.graveyardCastRider?.exileCastThisWay, cast.declaredCostSlot, offer.description)
            }
            val plain = "Cast ${card.name}"
            offers shouldContainExactlyInAnyOrder listOf(
                CastThisWayExile.NONE to plain,
                CastThisWayExile.INSTEAD_OF_GRAVEYARD to "$plain (exile it instead of putting it into your graveyard)",
                CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD to "$plain (exile it instead of putting it into a graveyard)",
                CastThisWayExile.ON_ANY_STACK_EXIT to "$plain (exile it whenever it leaves the stack)",
            ).flatMap { (rider, label) ->
                listOf(Triple(rider, null, label), Triple(rider, ChoiceSlot.KICKED, "$label (Kicked)"))
            }
        }

        for ((chosen, destination) in listOf(
            CastThisWayExile.NONE to Zone.GRAVEYARD,
            CastThisWayExile.INSTEAD_OF_GRAVEYARD to Zone.GRAVEYARD,
            CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD to Zone.EXILE,
            CastThisWayExile.ON_ANY_STACK_EXIT to Zone.EXILE,
        )) {
            rule("609.4", "an opponent's spell goes to $destination and spends only the $chosen permission") {
                for (rider in CastThisWayExile.entries) {
                    you.controls(static(MayCastFromGraveyard(
                        Filter.Instant, oncePerTurn = true, exileCastThisWay = rider,
                        topOnly = rider == CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD,
                    )))
                }
                you.does(borrow)
                val card = opponent.hasInGraveyard(spell(gainLife()))
                you.resolves(card) { copy(graveyardCastRider = GraveyardCastRiderSelection(exileCastThisWay = chosen)) }
                you.life shouldBe 21
                (if (destination == Zone.EXILE) opponent.exile else opponent.graveyard) shouldContain card

                val next = opponent.hasInGraveyard(spell(gainLife()))
                val remaining = you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == next.id }
                remaining.map { it.graveyardCastRider?.exileCastThisWay } shouldContainExactlyInAnyOrder
                    (CastThisWayExile.entries - chosen)
            }
        }

        rule("609.4", "a self-cast replacement naming your graveyard leaves another owner's graveyard alone") {
            val card = instant("{3}", text = {
                staticAbility {
                    ability = MayCastSelfFromZones(
                        listOf(Zone.GRAVEYARD), alternativeManaCost = ManaCost.parse("{U}"),
                        exileCastThisWay = CastThisWayExile.INSTEAD_OF_GRAVEYARD,
                    )
                }
            }) { effect = gainLife() }
            you.does(borrow)
            val theirs = opponent.hasInGraveyard(card)
            val own = you.hasInGraveyard(card)
            you.resolves(theirs, paying = "{U}", with = via(AlternativeCostType.SELF_ZONE))
            you.resolves(own, paying = "{U}", with = via(AlternativeCostType.SELF_ZONE))
            opponent.graveyard shouldContain theirs
            you.exile shouldContain own
        }

        fact("paying life for a surveilled spell leaves only its kicker to pay in mana") {
            you.controls(static(MayCastFromGraveyard(
                Filter.Any.surveilledThisTurn(), additionalCost = Costs.additional.PayLifeEqualToManaValueOfSpell,
            )))
            val card = you.hasOnTopOfLibrary(instant("{R}", text = {
                keywordAbility(KeywordAbility.kicker("{4}"))
            }) { effect = Effects.If(Conditions.WasKicked, gainLife(4), gainLife()) })
            you.does(Effects.Surveil(1))
            choose(card)
            if (decision != null) choose()
            you.addMana("{4}")
            val offer = driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell ?: return@single false
                cast.cardId == card.id && cast.declaredCostSlot == ChoiceSlot.KICKED && it.affordable
            }
            offer.manaCostString shouldBe "{4}"
            driver.submit((offer.action as CastSpell).copy(paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
            you.life shouldBe 19
            you.floatingMana shouldBe 0
            resolve()
            you.life shouldBe 23
        }

        fact("an unlimited graveyard land play leaves the per-type land permission unspent") {
            you.controls(static(GrantAdditionalLandDrop()))
            you.controls(static(MayPlayPermanentsFromGraveyard))
            val unlimited = you.controls(static(MayPlayLandsFromGraveyard))
            you.does(borrow)
            you.plays(opponent.hasInGraveyard(land()))
            you.does(unlimited) { Effects.Exile(it) }
            you.plays(you.hasInGraveyard(land()))
        }

        fact("a harmonized spell cast out of another graveyard is exiled even if countered") {
            val card = opponent.hasInGraveyard(instant("{3}", text = { keywordAbility(KeywordAbility.harmonize("{1}")) }) {
                effect = gainLife()
            })
            you.does(borrow)
            illegal { you.casts(card, paying = "{3}") }
            you.casts(card, paying = "{1}", with = via(AlternativeCostType.HARMONIZE))
            opponent.resolves(counterSpell, card)
            opponent.exile shouldContain card
        }

        fact("no general cast or activation permission and no loss of the owner's activated abilities") {
            val card = opponent.hasInGraveyard(artifact {
                activatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = gainLife() }
            })
            you.does(prohibit then borrow)
            illegal { you.casts(card) }
            illegal { you.activates(card) }
            opponent.activates(card)
            resolve()
            opponent.life shouldBe 21
            opponent.graveyard shouldContain card
        }

        fact("a keyword granted to the actual graveyard can be used by another caster") {
            val card = opponent.hasInGraveyard(spell(gainLife(), "{1}"))
            val grant = static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant))
            you.controls(grant)
            you.does(borrow)
            illegal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
            opponent.controls(grant)
            you.resolves(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            opponent.exile shouldContain card
        }

        fun choosing(ability: KeywordAbility.Flashback): CastSpell.() -> CastSpell = {
            copy(useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK, flashbackAbility = ability)
        }

        fact("printed and granted flashback costs in another graveyard are separate choices") {
            val card = opponent.hasInGraveyard(instant("{R}", text = {
                keywordAbility(KeywordAbility.flashback("{4}{R}"))
            }) { effect = gainLife() })
            val grant = opponent.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant)))
            you.does(borrow)
            val printed = KeywordAbility.Flashback(ManaCost.parse("{4}{R}"))
            val granted = KeywordAbility.Flashback(ManaCost.parse("{R}"))
            legal {
                you.addMana("{4}{R}")
                val offers = driver.legalActions(you.id).mapNotNull { it.action as? CastSpell }
                    .filter { it.cardId == card.id }.mapNotNull { it.flashbackAbility }
                offers shouldContainExactlyInAnyOrder listOf(printed, granted)
            }
            illegal { you.casts(card, paying = "{R}", with = choosing(printed)) }
            illegal { you.casts(card, paying = "", with = choosing(granted.copy(cost = ManaCost.parse("{0}")))) }
            legal { you.resolves(card, paying = "{4}{R}", with = choosing(printed)) }
            legal { you.resolves(card, paying = "{R}", with = choosing(granted)) }
            you.does(grant) { Effects.Destroy(it) }
            illegal { you.casts(card, paying = "{4}{R}", with = choosing(granted)) }
            you.resolves(card, paying = "{4}{R}", with = choosing(printed))
            opponent.exile shouldContain card
        }

        fact("the chosen flashback supplies its own additional cost and minimum X") {
            val printed = KeywordAbility.Flashback(ManaCost.parse("{X}{R}"), Costs.additional.PayLife(1), minimumXValue = 1)
            val granted = KeywordAbility.Flashback(printed.cost)
            val card = you.hasInGraveyard(instant("{X}{R}", text = { keywordAbility(printed) }) { effect = gainLife() })
            repeat(2) { you.does(card) { Effects.GrantFlashback(it) } }
            legal {
                you.addMana("{1}{R}")
                val offers = driver.legalActions(you.id).filter { (it.action as? CastSpell)?.cardId == card.id }
                offers.map { it.minX } shouldContainExactlyInAnyOrder listOf(0, 1)
            }
            illegal { you.casts(card, x = 0, paying = "{R}", with = choosing(printed)) }
            illegal { you.casts(card, x = 0, paying = "{R}", with = choosing(printed.copy(minimumXValue = 0))) }
            legal {
                you.resolves(card, x = 1, paying = "{1}{R}", with = choosing(printed))
                you.life shouldBe 20
            }
            you.resolves(card, x = 0, paying = "{R}", with = choosing(granted))
            you.life shouldBe 21
        }

        fact("printed and granted harmonize in another graveyard each have their own price") {
            val printed = KeywordAbility.Harmonize(ManaCost.parse("{4}{U}"))
            val granted = KeywordAbility.Harmonize(ManaCost.parse("{2}{U}"))
            val card = opponent.hasInGraveyard(sorcery("{2}{U}", text = { keywordAbility(printed) }) { effect = gainLife() })
            you.does(borrow)
            fun choosingSong(cost: KeywordAbility.Harmonize): CastSpell.() -> CastSpell = {
                via(AlternativeCostType.HARMONIZE)().copy(harmonizeAbility = cost)
            }
            illegal { you.casts(card, paying = "{4}{U}", with = choosingSong(granted)) }
            repeat(2) { opponent.does(card) { Effects.GrantHarmonize(it) } }
            legal {
                you.addMana("{4}{U}")
                val offers = driver.legalActions(you.id).filter { (it.action as? CastSpell)?.cardId == card.id }
                offers.map { (it.action as CastSpell).harmonizeAbility to it.manaCostString } shouldContainExactlyInAnyOrder
                    listOf(printed to "{4}{U}", granted to "{2}{U}")
            }
            illegal { you.casts(card, paying = "{2}{U}", with = choosingSong(printed)) }
            legal { you.resolves(card, paying = "{4}{U}", with = choosingSong(printed)) }
            val singer = you.controls(bear)
            you.resolves(card, paying = "{U}") {
                choosingSong(granted)().copy(alternativePayment = AlternativePaymentChoice(harmonizeCreature = singer.id))
            }
            singer.isTapped shouldBe true
            opponent.exile shouldContain card
        }

        fact("each flashback cost in another graveyard can be kicked and keeps its targets") {
            val card = opponent.hasInGraveyard(instant("{R}", text = {
                keywordAbility(KeywordAbility.flashback("{2}{R}"))
                keywordAbility(KeywordAbility.kicker("{4}"))
            }) {
                val aim = target(Targets.Any)
                effect = Effects.If(Conditions.WasKicked, Effects.DealDamage(4, aim), Effects.DealDamage(2, aim))
            })
            opponent.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant)))
            you.does(borrow)
            you.addMana("{6}{R}")
            val kicked = driver.legalActions(you.id).filter {
                val cast = it.action as? CastSpell ?: return@filter false
                cast.cardId == card.id && cast.declaredCostSlot == ChoiceSlot.KICKED && it.affordable
            }
            kicked.map { (it.action as CastSpell).flashbackAbility?.cost.toString() to it.manaCostString } shouldContainExactlyInAnyOrder
                listOf("{2}{R}" to "{6}{R}", "{R}" to "{4}{R}")
            val cheaper = kicked.single { it.manaCostString == "{4}{R}" }
            cheaper.validTargets.orEmpty() shouldContain opponent.id
            val cast = cheaper.action as CastSpell
            cast.alternativeCostType shouldBe AlternativeCostType.FLASHBACK
            val aim = com.wingedsheep.engine.state.components.stack.ChosenTarget.Player(opponent.id)
            driver.submit(cast.copy(targets = listOf(aim), paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
            you.floatingMana shouldBe 2
            resolve()
            opponent.life shouldBe 16
            opponent.exile shouldContain card
        }

        fact("a kicked harmonize offer can still tap one creature to pay the total cost") {
            val singer = you.controls(bear)
            val card = opponent.hasInGraveyard(instant("{5}{U}", text = {
                keywordAbility(KeywordAbility.harmonize("{1}{U}"))
                keywordAbility(KeywordAbility.kicker("{2}"))
            }) { effect = Effects.If(Conditions.WasKicked, gainLife(4), gainLife()) })
            you.does(borrow)
            you.addMana("{1}{U}")
            val offer = driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell ?: return@single false
                cast.cardId == card.id && cast.declaredCostSlot == ChoiceSlot.KICKED && it.affordable
            }
            offer.hasHarmonize shouldBe true
            offer.manaCostString shouldBe "{3}{U}"
            val tap = AlternativePaymentChoice(harmonizeCreature = singer.id)
            driver.submit((offer.action as CastSpell).copy(alternativePayment = tap, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
            resolve()
            singer.isTapped shouldBe true
            you.life shouldBe 24
            opponent.exile shouldContain card
        }

        fact("escape can use a card arriving later, but its cost still comes from the caster's graveyard") {
            you.does(borrow)
            val card = opponent.hasInGraveyard(creature(3, 3, cost = "{4}") {
                keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1)))
            })
            val theirs = opponent.hasInGraveyard(land())
            val ours = you.hasInGraveyard(land())
            illegal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(theirs)))) }
            you.resolves(card, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(ours))))
            you.exile shouldContain ours
            opponent.graveyard shouldContain theirs
            card.controller shouldBe you
            card.owner shouldBe opponent
        }

        fact("a land needs a land permission and still uses the normal land drop") {
            you.does(borrow)
            val card = opponent.hasInGraveyard(land())
            illegal { you.plays(card) }
            you.controls(static(MayPlayLandsFromGraveyard))
            you.plays(card)
            card.controller shouldBe you
            card.owner shouldBe opponent
            opponent.graveyard shouldNotContain card
            illegal { you.plays(you.holds(land())) }
        }

        fact("the top of each graveyard is distinct and the grant has one shared allowance") {
            you.controls(static(MayCastFromGraveyard(creatures, oncePerTurn = true, topOnly = true)))
            you.does(borrow)
            val own = you.hasInGraveyard(bear)
            val (bottom, top) = List(2) { opponent.hasInGraveyard(bear) }
            illegal { you.casts(bottom, paying = "{2}") }
            legal { you.casts(own, paying = "{2}") }
            you.resolves(top, paying = "{2}")
            top.controller shouldBe you
            illegal { you.casts(own, paying = "{2}") }
        }

        fact("a per-type cast cannot use another graveyard play permission's mana rider") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            you.does(borrow)
            val play = MayPlayCardsFromExile(creatures, oncePerTurn = true, zones = setOf(Zone.GRAVEYARD))
            val perType = GraveyardCastRiderSelection(permanentType = CardType.CREATURE)
            for (grant in listOf(
                play.copy(withAnyManaType = true),
                play.copy(spendAsAnyColor = ManaSpentAsAnyColor.COLORLESS),
            )) {
                val source = you.controls(static(grant))
                val card = opponent.hasInGraveyard(creature(1, 1, cost = "{G}"))
                illegal { you.casts(card, paying = "{C}") { copy(graveyardCastRider = perType) } }
                legal { you.casts(card, paying = "{G}") { copy(graveyardCastRider = perType) } }
                you.resolves(card, paying = "{C}") {
                    copy(graveyardCastRider = GraveyardCastRiderSelection(oncePerTurnPlaySource = source.id))
                }
            }
        }

        fact("only the chosen permission can pay green kicker with colorless mana") {
            you.controls(static(MayPlayPermanentsFromGraveyard))
            val source = you.controls(static(MayPlayCardsFromExile(
                creatures, oncePerTurn = true, zones = setOf(Zone.GRAVEYARD),
                spendAsAnyColor = ManaSpentAsAnyColor.COLORLESS,
            )))
            you.does(borrow)
            val card = opponent.hasInGraveyard(creature(1, 1) { keywordAbility(KeywordAbility.kicker("{G}")) })
            you.addMana("{C}")
            val offers = driver.legalActions(you.id).mapNotNull { offer ->
                val cast = offer.action as? CastSpell ?: return@mapNotNull null
                if (cast.cardId != card.id || cast.declaredCostSlot != ChoiceSlot.KICKED) return@mapNotNull null
                cast.graveyardCastRider to offer.affordable
            }
            offers shouldContainExactlyInAnyOrder listOf(
                GraveyardCastRiderSelection(oncePerTurnPlaySource = source.id) to true,
                GraveyardCastRiderSelection(permanentType = CardType.CREATURE) to false,
            )
        }

        fact("a prohibition beats separate permissions, spares other zones and expires at cleanup") {
            opponent.does(prohibit)
            you.controls(static(MayCastFromGraveyard(Filter.Nonland, fromAnyGraveyard = true)))
            you.controls(static(MayPlayLandsFromGraveyard))
            val land = you.hasInGraveyard(land())
            val card = you.hasInGraveyard(bear)
            illegal { you.casts(card, paying = "{2}") }
            illegal { you.plays(land) }
            you.resolves(you.holds(bear), paying = "{2}")
            you.resolves(opponent.hasInGraveyard(bear), paying = "{2}")
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.resolves(card, paying = "{2}")
            you.plays(land)
        }

        fact("a prohibition also overrides a direct play permission on the card") {
            val land = you.hasInGraveyard(land())
            val card = you.hasInGraveyard(bear)
            you.does(Effects.Pipeline {
                run(Effects.GrantMayPlayFromExile(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))))
            })
            legal { you.plays(land) }
            legal { you.casts(card, paying = "{2}") }
            opponent.does(prohibit)
            illegal { you.plays(land) }
            illegal { you.casts(card, paying = "{2}") }
        }

        fact("treating other graveyards as one's own ends at cleanup too") {
            val card = opponent.hasInGraveyard(flashback)
            you.does(borrow)
            legal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
            opponent.resolves(card, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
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
        fact("playing a linked card identifies both its owner and the player using the permission") {
            val vault = you.controls(enchantment {
                staticAbility {
                    ability = GrantMayCastFromLinkedExile(
                        onPlayRider = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity))
                    )
                }
                activatedAbility { cost = Costs.Free; val card = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(card) }
            })
            val card = opponent.hasInGraveyard(spell(gainLife(), "{1}"))
            you.activates(vault, card)
            resolve()
            you.casts(card, paying = "{1}")
            resolve()
            opponent.life shouldBe 17
        }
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
        fact("generic mana equal to the spell's mana value") {
            you.controls(static(GrantAlternativeCastingCost("{X}", spellFilter = creatures, payManaValue = true)))
            val white = creature(2, 2, cost = "{1}{W}")
            illegal { you.casts(white, paying = "{R}", with = via(AlternativeCostType.GRANTED)) }
            you.casts(white, paying = "{R}{R}", with = via(AlternativeCostType.GRANTED))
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
        rule("611.2c", "a paid exile grant reaches newly marked cards of either owner and shares its play across lands and spells") {
            val permission = Effects.GrantMayPlayFromExile(
                includeMatchingExiledCards = Filter.Any.withCounter(CounterType.DISCOVERY), maxPlays = 1,
            )
            val old = you.hasInExile(bear).withCounters(CounterType.DISCOVERY, 1)
            val unmarked = you.hasInExile(bear)
            you.does(permission)
            illegal { you.casts(unmarked) }
            val soil = opponent.hasInGraveyard(land())
            you.does(soil) { Effects.Exile(it, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.DISCOVERY) }
            soil.counters(CounterType.DISCOVERY) shouldBe 1
            you.plays(soil)
            soil.controller shouldBe you
            illegal { you.casts(old) }

            you.does(permission)
            val spell = opponent.hasInExile(creature(2, 2, cost = "{1}")).withCounters(CounterType.DISCOVERY, 1)
            illegal { you.casts(spell, paying = "") }
            you.resolves(spell, paying = "{1}").controller shouldBe you
            illegal { you.casts(old) }
        }
        fact("an unlimited creature grant cannot preserve a limited play used for an artifact") {
            val marked = Filter.Any.withCounter(CounterType.DISCOVERY)
            val first = you.hasInExile(artifact("{0}")).withCounters(CounterType.DISCOVERY, 1)
            val second = you.hasInExile(artifact("{0}")).withCounters(CounterType.DISCOVERY, 1)
            you.does(Effects.GrantMayPlayFromExile(includeMatchingExiledCards = marked, maxPlays = 1))
            you.does(Effects.GrantMayPlayFromExile(includeMatchingExiledCards = marked,
                nonLandOnly = true, castSpellTypes = setOf(CardType.CREATURE)))
            you.resolves(first)
            illegal { you.casts(second) }
        }
        fact("a limited grant over one card is spent before the live pool that also covers it") {
            val (first, second) = List(2) { you.hasInExile(artifact("{0}")).withCounters(CounterType.DISCOVERY, 1) }
            you.does(Effects.GrantMayPlayFromExile(
                includeMatchingExiledCards = Filter.Any.withCounter(CounterType.DISCOVERY), maxPlays = 1,
            ))
            you.does(first) {
                Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets), maxPlays = 1)) }
            }
            you.resolves(first)
            you.resolves(second).onBattlefield shouldBe true
        }
        rule("611.2c", "the exile permission rechecks counters and expires at cleanup") {
            val marked = you.hasInExile(bear).withCounters(CounterType.DISCOVERY, 1)
            val other = you.hasInExile(bear).withCounters(CounterType.DISCOVERY, 1)
            you.does(Effects.GrantMayPlayFromExile(
                includeMatchingExiledCards = Filter.Any.withCounter(CounterType.DISCOVERY), maxPlays = 1,
            ))
            you.does(marked) { Effects.RemoveCounters(CounterType.DISCOVERY, 1, it) }
            illegal { you.casts(marked) }
            advanceToNextTurn()
            advanceToNextTurn()
            illegal { you.casts(other) }
        }
        rule("611.2c", "a live exile permission includes later foretells and shares one cast across the whole pool") {
            you.controls(static(GrantForetellToCardsInHand(creatures, costReduction = 2)))
            you.does(Effects.Pipeline {
                val filter = Filter.Any.ownedByYou().foretold()
                run(Effects.GrantMayPlayFromExile(
                    gather(Zone.EXILE, filter = filter), includeMatchingExiledCards = filter,
                    nonLandOnly = true, maxPlays = 1, withoutPayingManaCost = true,
                ))
            })
            val ordinary = you.hasInExile(bear)
            val (first, second) = List(2) {
                val card = you.holds(creature(4, 4, cost = "{4}"))
                you.takes("{2}") { ForetellCard(it, card.id, PaymentStrategy.FromPool) }
                card
            }
            val free: CastSpell.() -> CastSpell = { copy(useWithoutPayingManaCost = true) }
            illegal { you.casts(ordinary, paying = "", with = free) }
            you.resolves(first, paying = "", with = free).onBattlefield shouldBe true
            illegal { you.casts(second, paying = "", with = free) }
            advanceToNextTurn()
            advanceToNextTurn()
            you.resolves(second, paying = "{2}").onBattlefield shouldBe true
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
        fact("a spell keyword granted to all players applies across the table") {
            opponent.controls(static(GrantKeywordToOwnSpells(Keyword.CONVOKE, player = Player.Each)))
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
        rule("202.3e", "a keyword for the first qualifying spell checks its announced X") {
            you.controls(static(GrantKeywordToOwnSpells(
                Keyword.CASCADE, spellFilter = Filter.Any.manaValueAtLeast(2), firstEachTurn = true,
            )))
            val spell = instant("{X}") { effect = gainLife() }
            you.resolves(spell, x = 1, paying = "{1}")
            you.casts(spell, x = 2, paying = "{2}")
            stackSize shouldBe 2
            you.casts(spell, x = 3, paying = "{3}")
            stackSize shouldBe 3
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
