package com.wingedsheep.rules.costs

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.CostReductionSource as Per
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
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty as Its
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** What makes a spell cost more or less, and by exactly how much. */
class CostModificationTest : RulesTest({

    val creatures = Filter.Creature
    val idle = Effects.Composite(emptyList())
    val plusOne = CounterType.PLUS_ONE_PLUS_ONE

    /** A creature spell costing {9}{R}, "This spell costs {1} less to cast for each [source]." */
    fun discounted(source: Per) = creature(1, 1, cost = "{9}{R}", type = "Creature — Bear", name = "Discounted") {
        staticAbility { ability = ModifySpellCost(SpellCostTarget.SelfCast, CostModification.ReduceGenericBy(source)) }
    }

    fun Section.lessFor(what: String, source: Per, less: Int, board: Game.() -> Unit) =
        fact("{$less} less for $what") {
            board()
            you.casts(discounted(source), paying = if (less == 9) "{R}" else "{${9 - less}}{R}")
        }

    section("A spell costs less for each…") {
        lessFor("a fixed amount", Per.Fixed(2), 2) {}
        lessFor("artifacts you control", Per.ArtifactsYouControl, 2) {
            repeat(2) { you.controls(artifact()) }; opponent.controls(artifact())
        }
        lessFor("artifacts you control, borrowed or animated into one", Per.ArtifactsYouControl, 2) {
            val (borrowed, lent) = opponent.controls(artifact()) to you.controls(artifact())
            you.does(borrowed) { Effects.GainControl(it) }
            opponent.does(lent) { Effects.GainControl(it) }
            you.does(you.controls(creature(1, 1))) { Effects.AddCardType("ARTIFACT", it) }
        }
        lessFor("creatures you control", Per.CreaturesYouControl, 2) {
            repeat(2) { you.controls(creature(1, 1)) }; opponent.controls(creature(1, 1))
        }
        lessFor("total power you control", Per.TotalPowerYouControl, 5) {
            you.controls(creature(2, 2)); you.controls(creature(3, 3))
        }
        lessFor("matching permanents you control", Per.PermanentsYouControlMatching(Filter.Land), 1) {
            you.controls(land()); opponent.controls(land()); you.controls(artifact())
        }
        lessFor("matching permanents anywhere", Per.PermanentsOnBattlefieldMatching(Filter.Land), 2) {
            you.controls(land()); opponent.controls(land())
        }
        lessFor("differently named permanents", Per.DifferentlyNamedPermanentsYouControl(Filter.Land), 2) {
            repeat(2) { you.controls(land(name = "Plot")) }; you.controls(land(name = "Field"))
        }
        lessFor("permanents with a counter", Per.PermanentsWithCounterYouControl(creatures, plusOne), 1) {
            you.controls(creature(1, 1)).withCounters(plusOne, 2); you.controls(creature(1, 1))
        }
        lessFor("the greatest power", Per.GreatestPropertyAmongPermanentsYouControl(Its.Power, creatures), 4) {
            you.controls(creature(4, 4)); you.controls(creature(2, 2)); opponent.controls(creature(7, 7))
        }
        fact("power of its source, raised or lowered") {
            you.controls(creature(2, 9) { staticAbility { ability = ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGenericBy(Per.Dynamic(DynamicAmounts.sourcePower()))) } })
            val rock = artifact("{5}")
            you.casts(rock, paying = "{3}")
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.casts(rock, paying = "{5}")
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.controls(static(ModifyStats(1, 1, Group(creatures))))
            you.casts(rock, paying = "{2}")
            resolve()
            you.controls(static(ModifyStats(-5, 0, Group(creatures))))
            you.casts(rock, paying = "{5}")
        }
        lessFor("the total mana value", Per.TotalPropertyAmongPermanentsYouControl(Its.ManaValue, creatures), 5) {
            you.controls(creature(1, 1, cost = "{3}")); you.controls(creature(1, 1, cost = "{G}{G}"))
        }
        lessFor("cards in your graveyard", Per.CardsInGraveyardMatchingFilter(creatures), 2) {
            repeat(2) { you.hasInGraveyard(creature(1, 1)) }; you.hasInGraveyard(artifact()); opponent.hasInGraveyard(creature(1, 1))
        }
        lessFor("cards in your graveyard and exile", Per.CardsInGraveyardAndExileMatchingFilter(creatures), 2) {
            you.hasInGraveyard(creature(1, 1)); you.hasInExile(creature(1, 1))
        }
        lessFor("cards with this spell's name", Per.CardsInGraveyardSharingNameWithSpell(), 1) {
            you.hasInGraveyard(discounted(Per.Fixed(0))); you.hasInGraveyard(creature(1, 1))
        }
        lessFor("card types in your graveyard", Per.CardTypesInYourGraveyard(), 2) {
            you.hasInGraveyard(permanent("Artifact Creature — Golem") { power = 1; toughness = 1 }); you.hasInGraveyard(artifact())
        }
        lessFor("creatures that attacked this turn", Per.CreaturesThatAttackedThisTurn(), 2) {
            attack(you.controls(creature(1, 1)), you.controls(creature(1, 1))); combatDamage()
        }
        lessFor("permanents sacrificed this turn", Per.PermanentsSacrificedThisTurn(), 1) {
            you.controls(creature(1, 1)); you.resolves(spell(Effects.SacrificeOwn(creatures)))
        }
        lessFor("a permanent you control", Per.FixedIfControlFilter(3, Filter.Land), 3) { you.controls(land()) }
        lessFor("a creature having died", Per.FixedIfCreatureDiedThisTurn(3), 3) {
            you.resolves(destroySpell, opponent.controls(creature(1, 1)))
        }
        lessFor("nothing, when no creature died", Per.FixedIfCreatureDiedThisTurn(3), 0) {}
        lessFor("void", Per.FixedIfVoid(2), 2) { you.resolves(destroySpell, you.controls(artifact())) }
        lessFor("your speed", Per.YourSpeed, 1) {
            you.controls(creature(1, 1) { startYourEngines() }); you.resolves(spell(idle))
        }
        lessFor("any amount", Per.Dynamic(DynamicAmounts.lifeTotal(Player.You)), 9) {} // never below the colored part
        fact("a creature attacking you, or a target it chose") {
            val giant = opponent.controls(creature(6, 6))
            val bear = opponent.controls(creature(2, 2))
            fun removal(source: Per) = instant("{5}", text = {
                staticAbility { ability = ModifySpellCost(SpellCostTarget.SelfCast, CostModification.ReduceGenericBy(source)) }
            }) { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) }
            you.resolves(removal(Per.FixedIfAnyTargetMatches(3, creatures.powerAtLeast(4))), giant, paying = "{2}")
            you.resolves(removal(Per.FixedIfAnyTargetMatches(3, creatures.powerAtLeast(4))), bear, paying = "{5}")
            you.resolves(removal(Per.ChosenTargets()), bear, paying = "{4}")
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            attack(opponent.controls(creature(1, 1)))
            you.resolves(removal(Per.FixedIfCreatureAttackingYou(2)), bear, paying = "{3}")
        }
        fact("the permanent it is attached to") {
            val host = you.controls(creature(3, 3))
            you.resolves(aura {
                staticAbility {
                    ability = ModifySpellCost(SpellCostTarget.YouCast(Filter.Artifact),
                        CostModification.ReduceGenericBy(Per.AttachedPermanentProperty(Its.Power)))
                }
            }, host)
            you.casts(artifact("{4}"), paying = "{1}")
        }
        rule("604.3", "power, even one that is counted") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Creature.powerAtLeast(4)), CostModification.ReduceGeneric(2))))
            fun mob() = creature(0, 0, cost = "{4}") { dynamicStats(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count(), powerOffset = 2) }
            you.resolves(mob(), paying = "{4}")
            repeat(2) { you.controls(artifact()) }
            you.resolves(mob(), paying = "{2}")
        }
        rule("118.7a", "ability that discounts one of its colors, down to its colored mana") {
            for (color in listOf(Color.WHITE, Color.BLUE)) {
                you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any.withColor(color)), CostModification.ReduceGeneric(1))))
            }
            you.resolves(spell(gainLife(), "{3}{W}{U}"), paying = "{1}{W}{U}")
            you.resolves(spell(gainLife(), "{1}{W}{U}"), paying = "{W}{U}")
            you.resolves(spell(gainLife(), "{3}{W}"), paying = "{2}{W}")
        }
        rule("607.2d", "chosen color it is") {
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR, colorCount = 2))
                staticAbility {
                    ability = ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGenericBy(Per.ChosenColorsOfSpell))
                }
            })
            resolveTop()
            chooseColors(Color.RED, Color.GREEN)
            you.resolves(spell(gainLife(), "{2}{R}{G}"), paying = "{R}{G}")
            you.resolves(spell(gainLife(), "{2}{R}{W}"), paying = "{1}{R}{W}")
        }
        rule("903.8", "time your commander was cast from the command zone", format = Format.Commander(),
            commander = creature(2, 2, cost = "{1}", type = "Legendary Creature — Bear", name = "Chief")) {
            val chief = obj(state.getZone(you.id, Zone.COMMAND).single())
            you.controls(static(ModifySpellCost(SpellCostTarget.AnyCaster(Filter.Any), CostModification.ReduceGenericBy(Per.CommanderSpellCasts))))
            you.resolves(chief, paying = "{1}")
            count(DynamicAmounts.commanderCastCount()) shouldBe 1
            you.does(chief) { Effects.ReturnToHand(it) }
            if (decision is YesNoDecision) yes()
            you.casts(chief, paying = "{2}")
        }
        fact("card type it shares with a card exiled with this") {
            you.hasInGraveyard(creature(1, 1, type = "Artifact Creature — Golem"))
            val prowler = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD), linkToSource = true) } }
                staticAbility { ability = ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGenericBy(Per.SharedCardTypesWithLinkedExile())) }
            })
            you.activates(prowler)
            resolve()
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{2}")
            you.resolves(creature(1, 1, cost = "{3}", type = "Artifact Creature — Golem"), paying = "{1}")
        }
        lessFor("creatures you attacked with", Per.CreaturesThatAttackedThisTurn(yoursOnly = true), 1) {
            attack(you.controls(creature(1, 1))); combatDamage()
        }
        rule("601.2f", "mode of a modal spell, only the one whose target makes it cheaper") {
            val lure = you.controls(creature(1, 3) {
                staticAbility { ability = ModifySpellCost(SpellCostTarget.AnyCaster(anything), CostModification.ReduceGenericBy(Per.FixedIfAnyTargetMatches(2, Filter.Any.sourceItself()))) }
            })
            val charm = instant("{3}") { modal(chooseCount = 1) {
                mode("Tap") { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) }
                mode("Gain") { effect = gainLife() }
            } }
            val card = you.holds(charm)
            illegal { you.casts(card, paying = "{1}") { copy(chosenModes = listOf(1)) } }
            you.casts(card, lure, paying = "{1}") { copy(chosenModes = listOf(0), modeTargetsOrdered = listOf(listOf(chosenTarget(lure)))) }
            resolve()
            lure.isTapped shouldBe true
        }
        rule("601.2f", "target, which a mode without any doesn't get") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(anything), CostModification.ReduceGenericBy(Per.ChosenTargets()))))
            val bear = you.controls(creature(1, 1))
            val card = you.holds(instant("{2}") { modal(chooseCount = 1) {
                mode("Tap") { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) }
                mode("Gain") { effect = gainLife() }
            } })
            illegal { you.casts(card, paying = "{1}") { copy(chosenModes = listOf(1)) } }
            you.casts(card, bear, paying = "{1}") { copy(chosenModes = listOf(0), modeTargetsOrdered = listOf(listOf(chosenTarget(bear)))) }
        }
    }

    section("The minimum mana in a spell's total cost") {
        fun minimum(amount: Int = 3) = artifact {
            staticAbility {
                ability = ModifySpellCost(
                    SpellCostTarget.AnyCaster(Filter.Any),
                    CostModification.MinimumMana(amount),
                    CostGating.OnlyIf(Conditions.SourceIsUntapped)
                )
            }
        }

        rule("601.2f", "the highest applicable minimum adds generic mana after taxes and discounts") {
            you.controls(minimum(2))
            opponent.controls(minimum())
            you.controls(minimum(5), tapped = true)
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.IncreaseGeneric(1))))
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGeneric(4))))
            illegal { you.casts(spell(idle, "{1}{B}"), paying = "{1}{B}") }
            illegal { you.casts(spell(idle, "{1}{B}"), paying = "{3}") }
            you.resolves(spell(idle, "{1}{B}"), paying = "{2}{B}")
            opponent.resolves(spell(idle), paying = "{3}")
            you.resolves(spell(idle, "{7}{B}"), paying = "{4}{B}")
        }

        rule("601.2f", "an alternative cost or a free cast still owes the minimum") {
            opponent.controls(minimum())
            val card = instant("{5}", text = { selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{U}")) }) {
                effect = gainLife()
            }
            you.resolves(card, paying = "{2}{U}", with = via(AlternativeCostType.SELF_ALTERNATIVE))
            you.controls(static(MayCastWithoutPayingManaCost()))
            you.resolves(card, paying = "{3}") { copy(useWithoutPayingManaCost = true) }
            you.life shouldBe 22
        }

        rule("601.2f", "the minimum is locked before the source is sacrificed as a cost") {
            val source = you.controls(minimum())
            val spell = instant("{G}", text = { additionalCost(Costs.additional.SacrificePermanent(Filter.Artifact)) }) {
                effect = gainLife()
            }
            you.resolves(spell, paying = "{2}{G}") {
                copy(additionalCostPayment = costs(sacrificing = listOf(source)))
            }
            source.inGraveyard shouldBe true
            you.casts(artifact("{1}"))
        }

        rule("601.2f", "each point of X counts toward the minimum without changing the announced value") {
            you.controls(minimum())
            val draw = instant("{X}{U}") { effect = Effects.DrawCards(DynamicAmounts.xValue()) }
            you.resolves(draw, x = 1, paying = "{2}{U}")
            you.hand.size shouldBe 1
            you.resolves(draw, x = 3, paying = "{3}{U}")
            you.hand.size shouldBe 4
            val held = you.holds(draw)
            you.addMana("{2}{U}")
            driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == held.id }.maxAffordableX shouldBe 2
        }

        rule("601.2b", "a Phyrexian symbol counts only when paid with mana") {
            opponent.controls(minimum())
            val spell = spell(idle, "{G/P}")
            you.resolves(spell, paying = "{2}{G}")
            you.life shouldBe 20
            you.resolves(spell, paying = "{3}") {
                copy(paymentStrategy = PaymentStrategy.Explicit(emptyList(), phyrexianLifePayments = listOf(Color.GREEN)))
            }
            you.life shouldBe 18
            illegal { you.casts(spell, paying = "{2}") { copy(paymentStrategy = PaymentStrategy.AutoPay) } }
            you.resolves(spell, paying = "{3}") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            you.life shouldBe 16
        }

        rule("601.2b", "automatic payment spends life on a Phyrexian symbol only when its lands can't pay the minimum otherwise") {
            opponent.controls(minimum())
            val spell = spell(idle, "{G/P}")
            repeat(2) { you.controls(land("Basic Land — Forest")) }
            illegal { you.casts(spell, paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) } }
            you.controls(land("Basic Land — Forest"))
            you.resolves(spell, paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            you.life shouldBe 20
        }

        rule("601.2b", "a monocolored hybrid symbol counts the half that is paid") {
            opponent.controls(minimum())
            repeat(3) { you.controls(land("Basic Land — Mountain")) }
            val islands = List(6) { you.controls(land("Basic Land — Island")) }
            fun fromIslands(count: Int): CastSpell.() -> CastSpell =
                { copy(paymentStrategy = PaymentStrategy.Explicit(islands.filter { !it.isTapped }.take(count).map { it.id })) }
            illegal { you.casts(spell(idle, "{2/R}{2/R}"), paying = "", with = fromIslands(3)) }
            you.resolves(spell(idle, "{2/R}{2/R}{2/R}"), paying = "", with = fromIslands(6))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.resolves(spell(idle, "{2/R}{2/R}"), paying = "", with = fromIslands(4))
            islands.count { it.isTapped } shouldBe 4
            you.resolves(spell(idle, "{2/R}{2/R}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
        }

        rule("601.2f", "mana for a mode, a kicker or waterbending counts toward the minimum") {
            opponent.controls(minimum())
            val card = you.holds(instant("{R}") {
                modal(chooseCount = 2, minChooseCount = 1) {
                    mode("Gain 1", gainLife(1))
                    mode("Gain 10") { effect = gainLife(10); additionalManaCost = "{2}" }
                }
            })
            you.addMana("{2}{R}")
            driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == card.id }
                .modalEnumeration!!.unavailableIndices shouldBe emptyList()
            submit(CastSpell(you.id, card.id, chosenModes = listOf(0, 1), paymentStrategy = PaymentStrategy.FromPool))
            resolve()
            you.life shouldBe 31
            val kicked = instant("{G}", text = { keywordAbility(KeywordAbility.kicker("{1}")) }) { effect = idle }
            you.resolves(kicked, paying = "{2}{G}")
            you.resolves(kicked, paying = "{2}{G}", with = paying(ChoiceSlot.KICKED))
            val bending = instant("{U}", text = { waterbendCost(amount = 2, optional = true) }) { effect = idle }
            you.resolves(bending, paying = "{2}{U}", with = { copy(wasWaterbendPaid = true) })
        }

        rule("601.2f", "no discount chosen while casting goes below the minimum") {
            opponent.controls(minimum())
            val food = List(2) { you.controls(creature(1, 1)) }
            val card = you.holds(creature(4, 4, cost = "{4}{B}") {
                additionalCost(Costs.additional.SacrificeAnyNumberForCostReduction(creatures, reductionPerUnit = 2))
            })
            you.addMana("{1}{B}")
            driver.legalActions(you.id).none { it.affordable && (it.action as? CastSpell)?.cardId == card.id } shouldBe true
            you.addMana("{1}")
            submit(CastSpell(you.id, card.id, additionalCostPayment = costs(sacrificing = food), paymentStrategy = PaymentStrategy.FromPool))
            resolve()
            card.onBattlefield shouldBe true
            val husk = you.controls(creature(1, 1, cost = "{5}"))
            you.resolves(creature(5, 5, cost = "{9}") { emerge("{5}{U}") }, paying = "{2}{U}",
                with = via(AlternativeCostType.EMERGE, costs(sacrificing = listOf(husk))))
            you.controls(static(ModifySpellCost(SpellCostTarget.FaceDownYouCast, CostModification.ReduceGeneric(1))))
            you.casts(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") {
                copy(castFaceDown = true)
            }
        }

        rule("601.2f", "an X only some mana may pay for still counts") {
            opponent.controls(minimum())
            repeat(4) { you.controls(land("Basic Land — Swamp")) }
            val drain = you.holds(instant("{X}{1}{B}") {
                xManaRestriction = setOf(Color.BLACK)
                effect = Effects.GainLife(DynamicAmounts.xValue())
            })
            driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == drain.id }.maxAffordableX shouldBe 2
            you.casts(drain, x = 2, paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            resolve()
            you.life shouldBe 22
        }

        rule("702.51a", "convoke can pay the added generic mana") {
            you.controls(minimum())
            val helpers = List(2) { you.controls(creature(1, 1)) }
            you.casts(creature(1, 1, Keyword.CONVOKE, cost = "{G}"), paying = "{G}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = helpers.associate { it.id to ConvokePayment() }))
            }
            helpers.all { it.isTapped } shouldBe true
        }

        rule("702.66a", "delve can pay the added generic mana") {
            opponent.controls(minimum())
            val cards = List(2) { you.hasInGraveyard(land()) }
            you.casts(creature(1, 1, Keyword.DELVE, cost = "{B}"), paying = "{B}") {
                copy(alternativePayment = AlternativePaymentChoice(delvedCards = cards.map { it.id }))
            }
            you.exile.size shouldBe 2
        }
    }

    section("Taxes and discounts on colored mana and life") {
        fun Section.changes(words: String, change: CostModification, cost: String, paying: String, board: Game.() -> Unit = {}) =
            fact(words) {
                board()
                you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(creatures), change)))
                you.casts(creature(1, 1, cost = cost), paying = paying)
            }
        changes("{W} more", CostModification.IncreaseColored("{W}"), "{1}{R}", "{1}{R}{W}")
        changes("{R} less", CostModification.ReduceColored("{R}"), "{1}{R}{R}", "{1}{R}")
        changes("{R} less doesn't touch generic mana", CostModification.ReduceColored("{R}"), "{2}{G}", "{2}{G}")
        changes("{R} less for each creature", CostModification.ReduceColoredPerUnit("{R}", Per.CreaturesYouControl), "{R}{R}{R}", "{R}") {
            repeat(2) { you.controls(creature(1, 1)) }
        }
        changes("{1} more for each creature", CostModification.IncreaseGenericBy(Per.CreaturesYouControl), "{R}", "{2}{R}") {
            repeat(2) { you.controls(creature(1, 1)) }
        }
        changes("{1}{U} more for each creature", CostModification.IncreaseManaPerUnit("{1}{U}", Per.CreaturesYouControl), "{R}", "{2}{U}{U}{R}") {
            repeat(2) { you.controls(creature(1, 1)) }
        }
        changes("{1} more for each other spell this turn", CostModification.IncreaseGenericPerOtherSpellThisTurn(1), "{R}", "{2}{R}") {
            repeat(2) { you.resolves(spell(idle)) }
        }
        fact("2 life more, for an opponent's spell that targets your creature") {
            you.controls(static(ModifySpellCost(
                SpellCostTarget.OpponentsCastTargeting(Group(creatures.youControl())), CostModification.IncreaseLife(2))))
            val bear = you.controls(creature(1, 1))
            opponent.casts(destroySpell, bear)
            opponent.life shouldBe 18
            you.casts(destroySpell, bear)
            you.life shouldBe 20
        }
        fact("depending on the target") {
            val dragon = opponent.controls(creature(4, 4, type = "Creature — Dragon"))
            val bear = opponent.controls(creature(1, 1))
            val dragons = Filter.Any.withSubtype("Dragon")
            fun removal(change: CostModification) = instant("{1}{B}", text = {
                staticAbility { ability = ModifySpellCost(SpellCostTarget.SelfCast, change) }
            }) { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) }
            you.resolves(removal(CostModification.IncreaseGenericIfAnyTargetMatches(2, dragons)), dragon, paying = "{3}{B}")
            you.resolves(removal(CostModification.IncreaseGenericIfAnyTargetMatches(2, dragons)), bear, paying = "{1}{B}")
            you.resolves(removal(CostModification.ReduceColoredIfAnyTargetMatches("{B}", dragons)), dragon, paying = "{1}")
        }
        rule("702.35a", "madness for mana and life, however the card is discarded") {
            val fiend = you.holds(creature(9, 4, cost = "{7}") { madness("{1}", payLife = 8) })
            you.does(Effects.Discard(1))
            resolve()
            you.addMana("{1}")
            yes()
            resolve()
            (fiend.onBattlefield to you.life) shouldBe (true to 12)
        }
        rule("118.7", "a colored symbol less for life, paid once and only for a spell it names") {
            val source = you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Creature.withColor(Color.BLUE)), CostModification.ReduceColored("{U}"), optionalLifePayment = 2)))
            fun paying(times: Int): CastSpell.() -> CastSpell = { copy(optionalCostPayments = List(times) { CostModifierPayment(source.id, 0) }) }
            val (blue, red) = you.holds(creature(2, 2, cost = "{1}{U}{U}")) to you.holds(creature(1, 1, cost = "{R}"))
            illegal { you.casts(blue, paying = "{1}", with = paying(2)) }
            illegal { you.casts(red, paying = "{R}", with = paying(1)) }
            you.casts(blue, paying = "{1}{U}", with = paying(1))
            you.life shouldBe 18
        }
    }

    section("Whose spells") {
        val tax = CostModification.IncreaseGeneric(1)
        fun Section.taxes(words: String, target: SpellCostTarget, yours: Int, theirs: Int) = fact(words) {
            you.controls(static(ModifySpellCost(target, tax)))
            you.resolves(spell(idle, "{1}"), paying = "{${1 + yours}}")
            opponent.resolves(spell(idle, "{1}"), paying = "{${1 + theirs}}")
        }
        taxes("any player's", SpellCostTarget.AnyCaster(anything), 1, 1)
        taxes("your opponents'", SpellCostTarget.OpponentsCast(anything), 0, 1)
        fact("enchanted player's") {
            you.resolves(permanent("Enchantment — Aura Curse") {
                auraTarget = Targets.Player
                staticAbility { ability = ModifySpellCost(SpellCostTarget.PlayerCasts(Player.EnchantedPlayer, anything), tax) }
            }, opponent)
            you.resolves(spell(idle, "{1}"), paying = "{1}")
            opponent.resolves(spell(idle, "{1}"), paying = "{2}")
        }
        fact("those cast from certain zones") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCastFromZones(setOf(Zone.GRAVEYARD)), CostModification.ReduceGeneric(1))))
            opponent.controls(static(ModifySpellCost(SpellCostTarget.OpponentsCastFromZones(setOf(Zone.GRAVEYARD)), CostModification.IncreaseGeneric(3))))
            val card = instant("{1}", text = { keywordAbility(KeywordAbility.flashback("{2}")) }) { effect = gainLife() }
            you.resolves(card, paying = "{1}")
            you.casts(you.graveyard.single(), paying = "{4}", with = via(AlternativeCostType.FLASHBACK))
        }
        fact("those targeting your permanents") {
            you.controls(static(ModifySpellCost(SpellCostTarget.OpponentsCastTargeting(Group(creatures.youControl())), tax)))
            opponent.resolves(destroySpell, you.controls(creature(1, 1)), paying = "{1}")
            opponent.resolves(destroySpell, opponent.controls(creature(1, 1)), paying = "{0}")
        }
        fact("face-down spells, and turning face up") {
            you.controls(static(ModifySpellCost(SpellCostTarget.FaceDownYouCast, CostModification.ReduceGeneric(1))))
            you.controls(static(ModifySpellCost(SpellCostTarget.MorphActivation, tax)))
            val spy = you.casts(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{2}") {
                copy(castFaceDown = true)
            }
            resolve()
            you.takes("{2}") { TurnFaceUp(it, spy.id, PaymentStrategy.FromPool) }
            spy.stats shouldBe (5 to 5)
        }
        val hidden = creature(5, 5, cost = "{6}{R}", type = "Creature — Bear") { morph = "{1}" }
        val faceDown: CastSpell.() -> CastSpell = { copy(castFaceDown = true) }
        rule("708.4", "a face-down spell as the colorless 2/2 creature spell it is") {
            opponent.controls(static(ModifySpellCost(SpellCostTarget.AnyCaster(anything), tax)))
            you.resolves(hidden, paying = "{4}", with = faceDown)
            opponent.controls(static(ModifySpellCost(SpellCostTarget.OpponentsCast(creatures), tax)))
            you.resolves(hidden, paying = "{5}", with = faceDown)
            for (faceUpOnly in listOf(creatures.withColor(Color.RED), creatures.withSubtype(Subtype.BEAR), Filter.Instant, creatures.faceUp())) {
                opponent.controls(static(ModifySpellCost(SpellCostTarget.AnyCaster(faceUpOnly), CostModification.IncreaseGeneric(4))))
            }
            you.resolves(hidden, paying = "{5}", with = faceDown)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(hidden, paying = "{4}", with = faceDown)
        }
        rule("708.4", "a face-down spell, by {1} for each of something, and never below nothing") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(creatures), CostModification.ReduceGenericBy(Per.ArtifactsYouControl))))
            you.resolves(hidden, paying = "{3}", with = faceDown)
            you.controls(artifact())
            you.resolves(hidden, paying = "{2}", with = faceDown)
            repeat(4) { you.controls(artifact()) }
            you.resolves(hidden, paying = "", with = faceDown)
        }
        rule("708.4", "face-down spells only, when that is what the discount names") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any.faceDown()), CostModification.ReduceGeneric(1))))
            you.resolves(hidden, paying = "{2}", with = faceDown)
            you.resolves(hidden, paying = "{6}{R}")
        }
        fact("those cast from exile, and not from hand") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any.cast(Zone.EXILE)), CostModification.ReduceGeneric(1))))
            you.resolves(artifact("{3}"), paying = "{3}")
            val exiled = you.hasInExile(artifact("{3}"))
            you.does(exiled) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            you.resolves(exiled, paying = "{2}")
        }
        fact("only the first each turn, or only while something is true") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(creatures), CostModification.ReduceGeneric(1), CostGating.NthOfTypePerTurn(1))))
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{2}")
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{3}")
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Artifact), CostModification.ReduceGeneric(2),
                CostGating.OnlyIf(Conditions.YouControl(Filter.Land)))))
            you.resolves(artifact("{3}"), paying = "{3}")
            you.controls(land())
            you.resolves(artifact("{3}"), paying = "{1}")
        }
        fact("only while the static ability's own condition holds") {
            you.controls(artifact {
                staticAbility {
                    ability = ModifySpellCost(SpellCostTarget.YouCast(creatures), CostModification.ReduceGeneric(2))
                    condition = Conditions.Not(Conditions.YouCastSpellsThisTurn(1, creatures))
                }
            })
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{1}")
            illegal { you.casts(creature(1, 1, cost = "{3}"), paying = "{1}") }
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{3}")
        }
        fact("only while both the modifier's gate and the static ability's condition hold") {
            you.controls(artifact {
                staticAbility {
                    ability = ModifySpellCost(SpellCostTarget.YouCast(creatures), CostModification.ReduceGeneric(2),
                        CostGating.OnlyIf(Conditions.IsYourTurn))
                    condition = Conditions.YouControl(Filter.Land)
                }
            })
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{3}")
            you.controls(land())
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{1}")
        }
        fact("a tax outside the caster's turn follows the caster across both turns") {
            opponent.controls(static(ModifySpellCost(
                SpellCostTarget.AnyCaster(Filter.Any), CostModification.IncreaseGeneric(3),
                CostGating.OnlyIf(Conditions.IsNotYourTurn, conditionFromCaster = true)
            )))
            you.resolves(spell(idle))
            illegal { opponent.casts(spell(idle)) }
            opponent.resolves(spell(idle), paying = "{3}")
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(spell(idle))
            illegal { you.casts(spell(idle)) }
            you.resolves(spell(idle), paying = "{3}")
        }
        fact("cast a certain way, and no other") {
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGeneric(2), castUsing = Keyword.DASH)))
            val goblin = creature(1, 1, cost = "{2}{R}") { dash = "{2}{R}" }
            illegal { you.casts(goblin, paying = "{R}") }
            you.casts(goblin, paying = "{R}", with = via(AlternativeCostType.DASH))
        }
    }
})
