package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.view.LegalActionEnricher
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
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

/** What a spell's own text can say about X, its modes, and where it goes. */
class SpellTextTest : RulesTest({

    section("Random discard as an additional cost") {
        val spell = sorcery(text = { additionalCost(Costs.additional.DiscardCards(random = true)) }) {
            effect = gainLife()
        }
        rule("601.2h", "the engine discards a card without asking for a selection") {
            val card = you.holds(land())
            you.casts(spell)
            card.zone shouldBe Zone.GRAVEYARD
        }
        rule("601.2a", "the spell itself cannot pay its own discard cost") {
            illegal { you.casts(spell) }
        }
    }

    val creatures = TargetFilter.Creature
    val bear = creature(2, 2)

    section("X") {
        rule("601.2b", "has the bounds the card gives it") {
            val bounded = sorcery("{X}") { xMinimum = 1; xMaximum = Amount.Fixed(3); effect = Effects.GainLife(DynamicAmounts.xValue()) }
            illegal { you.casts(bounded, x = 0) }
            illegal { you.casts(bounded, x = 4) }
            you.resolves(bounded, x = 3)
            you.life shouldBe 23
        }
        fact("a bounded choice without a mana symbol costs no extra mana and is copied") {
            val card = you.holds(sorcery("{R}") {
                xMaximum = Amount.Fixed(5)
                effect = Effects.GainLife(DynamicAmounts.xValue())
            })
            you.addMana("{R}")
            val offer = driver.legalActions(you.id).single { (it.action as? CastSpell)?.cardId == card.id }
            offer.hasXCost shouldBe true
            offer.maxAffordableX shouldBe 5
            illegal { you.casts(card, x = 6, paying = "") }
            you.casts(card, x = 4, paying = "")
            com.wingedsheep.engine.mechanics.ManaValues.of(state, card.id) shouldBe 1
            you.resolves(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }, card)
            you.life shouldBe 28
        }
        fact("a missing bounded number is asked for while casting, even with no mana to pay") {
            you.casts(sorcery { xMaximum = Amount.Fixed(5); effect = Effects.GainLife(DynamicAmounts.xValue()) })
            (decision as ChooseNumberDecision).maxValue shouldBe 5
            chooseNumber(3)
            resolve()
            you.life shouldBe 23
        }
        rule("107.3b", "is 0 when it is cast free, unless it can't be 0") {
            you.controls(static(MayCastWithoutPayingManaCost()))
            illegal { you.casts(sorcery("{X}") { xMinimum = 1; effect = gainLife() }, paying = "") { copy(useWithoutPayingManaCost = true) } }
            you.casts(sorcery("{X}") { effect = gainLife() }) { copy(useWithoutPayingManaCost = true) }
        }
        rule("107.3c", "is a value the text defines, not a choice") {
            repeat(2) { opponent.controls(bear) }
            you.resolves(sorcery("{X}") {
                xDefinedByOpponent = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, Filter.Creature)
                effect = Effects.GainLife(DynamicAmounts.xValue())
            }, x = 2)
            you.life shouldBe 22
        }
        rule("107.3a", "is how many targets there are") {
            val (first, second) = List(2) { opponent.controls(bear) }
            you.resolves(sorcery("{X}") {
                targets(creatures, exactly = DynamicAmounts.xValue())
                effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
            }, first, second, x = 2)
            opponent.creatures.shouldBeEmpty()
        }
        rule("107.3a", "is the number of permanents sacrificed for it") {
            val fodder = List(3) { you.controls(bear) }
            you.resolves(sorcery(text = { additionalCost(Costs.additional.SacrificeX(Filter.Creature)) }) {
                effect = Effects.GainLife(DynamicAmounts.xValue())
            }, x = 2, with = { copy(additionalCostPayment = costs(choosing = fodder.take(2))) })
            (you.life to you.creatures.size) shouldBe (22 to 1)
        }
        rule("107.3b", "at least 1 can't be cast for nothing, where X is 0") {
            you.controls(static(MayCastWithoutPayingManaCost()))
            val card = you.holds(instant("{X}") { xMinimum = 1; effect = Effects.GainLife(DynamicAmounts.xValue()) })
            illegal { you.casts(card, paying = "") { copy(useWithoutPayingManaCost = true, xValue = 0) } }
            you.casts(card, x = 2)
        }
        rule("107.3a", "at least 1 isn't offered with mana for only 0") {
            repeat(2) { you.controls(land("Basic Land — Forest")) }
            val card = you.holds(instant("{X}{G}{G}") { xMinimum = 1; effect = Effects.GainLife(DynamicAmounts.xValue()) })
            you.canCast(card) shouldBe false
            you.controls(land("Basic Land — Forest"))
            you.canCast(card) shouldBe true
        }
        rule("107.3a", "is how many lands were returned to hand, and no more than there are") {
            val swamps = List(2) { you.controls(land("Basic Land — Swamp")) }
            val forest = you.controls(land("Basic Land — Forest"))
            val harvest = sorcery(text = { additionalCost(Costs.additional.ReturnXToHand(Filter.Land.withSubtype("Swamp"))) }) { effect = Effects.GainLife(DynamicAmounts.xValue()) }
            illegal { you.casts(harvest, x = 1) { copy(additionalCostPayment = costs(returning = listOf(forest))) } }
            illegal { you.casts(harvest, x = 3) { copy(additionalCostPayment = costs(returning = swamps + forest)) } }
            you.resolves(harvest, x = 2) { copy(additionalCostPayment = costs(returning = swamps)) }
            (you.life to swamps.map { it.zone }.toSet()) shouldBe (22 to setOf(Zone.HAND))
        }
    }

    section("As it resolves") {
        fun after(words: String, zone: Zone, then: SpellBuilder.() -> Unit) = rule("608.2n", words) {
            you.resolves(sorcery { effect = gainLife(); then() }).zone shouldBe zone
        }
        after("it goes to its owner's graveyard", Zone.GRAVEYARD) {}
        after("unless it exiles itself", Zone.EXILE) { selfExile() }
        after("or shuffles itself away", Zone.LIBRARY) { selfShuffleIntoLibrary() }
        fact("or goes to the bottom of the library") {
            val spell = you.resolves(sorcery { effect = gainLife(); selfPutOnBottomOfLibrary() })
            you.library.last() shouldBe spell
        }
        rule("608.2n", "or, countered, stays out of the text that would have moved it") {
            val spell = you.casts(instant { effect = gainLife(); selfExile() })
            opponent.resolves(counterSpell, spell)
            spell.zone shouldBe Zone.GRAVEYARD
        }
        fact("the first spell of a name chosen before") {
            val prophecy = permanent("Enchantment — Saga") {
                sagaChapter(1) {
                    effect = Effects.ChooseCardName(storeAs = "chosenOption", recordOnSource = true) then Effects.CreateDelayedTrigger(
                        trigger = Triggers.you.castsNth(1, Filter.Any.namedFromChosenComponent()), effect = Effects.DrawCards(2), fireOnce = true, expiry = DelayedTriggerExpiry.EndOfTurn,
                    )
                }
                sagaChapter(2) { effect = gainLife() }
            }
            val named = instant { effect = gainLife() }
            register(named)
            you.resolves(prophecy)
            chooseOption(named.name)
            you.does(gainLife())
            you.hand.size shouldBe 0
            you.resolves(named)
            you.hand.size shouldBe 2
        }
        rule("601.2i", "what was true as it was cast is still remembered by the permanent it becomes") {
            val dragon = you.controls(creature(4, 4, type = "Creature — Dragon"))
            you.casts(creature(2, 4) {
                spell { captureAtCast("controlledDragon", Conditions.YouControl(Filter.Permanent.withSubtype("Dragon"))) }
                triggeredAbility { trigger = Triggers.self.enters(); interveningIf = Conditions.CapturedAtCast("controlledDragon"); effect = gainLife() }
            })
            opponent.does(dragon) { Effects.Destroy(it) }
            resolve()
            you.life shouldBe 21
        }
        fact("counting the mana value of the other spells of the turn") {
            you.resolves(spell(Effects.Nothing, "{3}"), paying = "{3}")
            you.resolves(spell(Effects.GainLife(DynamicAmounts.totalManaValueOfSpellsCastThisTurn(excludeSelf = true)), "{1}"), paying = "{1}")
            you.life shouldBe 23
        }
        rule("701.24a", "or shuffles itself away after a search, which is two shuffles") {
            you.controls(enchantment { countsEach(Triggers.you.shufflesLibrary()) })
            you.resolves(sorcery { effect = Patterns.Library.searchLibrary(Filter.Planeswalker); selfShuffleIntoLibrary() })
            if (decision != null) choose()
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
    }

    section("Instead, if another cost was paid") {
        rule("702.33g", "a kicked spell has other targets") {
            val wall = opponent.controls(creature(0, 4))
            val (weak, strong) = opponent.casts(spell(gainLife(), cost = "{1}")) to opponent.casts(spell(gainLife(), cost = "{5}"))
            wall.onBattlefield shouldBe true
            val card = instant("{1}", text = { keywordAbility(KeywordAbility.kicker("{2}")) }) {
                target(TargetFilter.SpellOnStack.manaValueAtMost(2)); effect = Effects.CounterSpell()
                kickerTarget(TargetFilter.SpellOnStack); kickerEffect = Effects.CounterSpell()
            }
            illegal { you.casts(card, strong) }
            you.resolves(card, strong, paying = "{3}", with = paying(ChoiceSlot.KICKED))
            (strong.zone to weak.zone) shouldBe (Zone.GRAVEYARD to Zone.GRAVEYARD)
            opponent.life shouldBe 21
        }
        rule("702.148a", "a cleaved one too") {
            val card = instant("{1}", text = { keywordAbility(KeywordAbility.cleave("{3}")) }) {
                target(TargetFilter.Creature.tapped()); effect = Effects.Destroy(EffectTarget.ContextTarget(0))
                cleaveTarget = TargetObject(filter = creatures); cleaveEffect = Effects.Destroy(EffectTarget.ContextTarget(0))
            }
            val target = opponent.controls(bear)
            illegal { you.casts(card, target) }
            you.resolves(card, target, paying = "{3}", with = via(AlternativeCostType.CLEAVE))
            target.inGraveyard shouldBe true
        }
        fact("a cost only this card offers, under its condition") {
            val card = you.holds(creature(4, 4, cost = "{5}") {
                selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.parse("{1}"), condition = Conditions.YouControl(Filter.Artifact))
            })
            illegal { you.casts(card, paying = "{1}", with = via(AlternativeCostType.SELF_ALTERNATIVE)) }
            you.controls(artifact())
            you.resolves(card, paying = "{1}", with = via(AlternativeCostType.SELF_ALTERNATIVE))
            card.onBattlefield shouldBe true
        }
    }

    section("Modes") {
        val either = sorcery("{1}") {
            modal(chooseCount = 2, minChooseCount = 1, additionalManaCostPerExtraMode = "{2}") {
                mode("Destroy") { effect = Effects.Destroy(target(creatures)) }
                mode("Gain", gainLife())
            }
        }
        rule("702.120a", "each one after the first may cost more") {
            val target = opponent.controls(bear)
            you.resolves(either, paying = "{1}", with = { copy(chosenModes = listOf(1)) })
            (you.life to target.onBattlefield) shouldBe (21 to true)
            you.resolves(either, target, paying = "{3}", with = {
                copy(chosenModes = listOf(0, 1), modeTargetsOrdered = listOf(targets, emptyList()))
            })
            (you.life to target.onBattlefield) shouldBe (22 to false)
        }
        rule("700.2d", "the same one more than once, only if it says so") {
            fun three(repeat: Boolean) = sorcery {
                modal(chooseCount = 3, allowRepeat = repeat) { listOf(1, 10, 100).forEach { mode("Gain $it", gainLife(it)) } }
            }
            illegal { you.casts(three(false), with = { copy(chosenModes = listOf(0, 0, 1)) }) }
            you.resolves(three(true), with = { copy(chosenModes = listOf(0, 0, 1)) })
            you.life shouldBe 32
        }
        fact("as many as the game says") {
            val all = sorcery {
                modal(chooseCount = 1, dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControl(Filter.Artifact), ifTrue = 2, ifFalse = 1)) {
                    mode("One", gainLife(1)); mode("Ten", gainLife(10))
                }
            }
            illegal { you.casts(all, with = { copy(chosenModes = listOf(0, 1)) }) }
            you.controls(artifact())
            you.resolves(all, with = { copy(chosenModes = listOf(0, 1)) })
            you.life shouldBe 31
        }
        rule("702.183a", "tiered: one, for its own price") {
            val magic = sorcery("{1}") {
                tiered {
                    tier("Small", "{0}", "You gain 1 life.") { effect = gainLife(1) }
                    tier("Large", "{3}", "You gain 9 life.") { effect = gainLife(9) }
                }
            }
            illegal { you.casts(magic, paying = "{1}", with = { copy(chosenModes = listOf(1)) }) }
            you.resolves(magic, paying = "{4}", with = { copy(chosenModes = listOf(1)) })
            you.life shouldBe 29
        }
        fact("asked for one at a time when the cast doesn't name them") {
            val target = opponent.controls(bear)
            you.addMana("{3}")
            you.takes { CastSpell(it, you.holds(either).id) }
            chooseOption("Destroy")
            chooseOption("Gain")
            if (decision is ChooseTargetsDecision) chooseTargets(target)
            resolve()
            (you.life to target.inGraveyard) shouldBe (21 to true)
        }
    }

    section("Its own exceptions") {
        fact("can't be copied") {
            val spell = you.casts(instant(text = { cantBeCopied = true }) { effect = gainLife() })
            you.resolves(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it) }, spell)
            you.life shouldBe 21
        }
        rule("101.2", "can't be countered, while its condition is met") {
            fun cast() = you.casts(instant(text = { cantBeCounteredIf = Conditions.YouControl(Filter.Artifact) }) { effect = gainLife() })
            opponent.resolves(counterSpell, cast())
            you.life shouldBe 20
            you.controls(artifact())
            opponent.resolves(counterSpell, cast())
            you.life shouldBe 21
        }
        rule("702.8a", "flash, while its condition is met") {
            val yeti = opponent.holds(creature(4, 4) { conditionalFlash = Conditions.YouControl(Filter.Artifact) })
            illegal { opponent.casts(yeti) }
            opponent.controls(artifact())
            opponent.resolves(yeti)
            yeti.onBattlefield shouldBe true
        }
        fact("flash, at the price of being sacrificed at the cleanup step") {
            val parapet = enchantment { flashSacrificeAtStep = Step.CLEANUP }
            advanceTo(Step.UPKEEP, whose = opponent)
            val card = you.resolves(parapet, with = { copy(useFlashSacrifice = true) })
            card.onBattlefield shouldBe true
            advanceTo(Step.UPKEEP, whose = you)
            card.inGraveyard shouldBe true
        }
        rule("303.4a", "an Aura spell may be choosier than the Aura") {
            val leash = permanent("Enchantment — Aura") {
                auraTarget = TargetObject(filter = TargetFilter.Permanent)
                auraCastTarget = TargetObject(filter = TargetFilter.Permanent.tapped())
            }
            val target = opponent.controls(bear)
            illegal { you.casts(leash, target) }
            you.does(target) { Effects.Tap(it) }
            val aura = you.resolves(leash, target)
            you.does(target) { Effects.Untap(it) }
            aura.onBattlefield shouldBe true
        }
        fact("only mana from creatures pays for it") {
            val card = you.holds(creature(5, 6, cost = "{1}") { castManaSources = Filter.Creature })
            illegal { you.casts(card) }
            val elf = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } })
            you.activates(elf)
            you.casts(card, paying = "")
            resolve()
            card.onBattlefield shouldBe true
        }
        fact("cast as though it had flash for its alternative cost") {
            val ambusher = creature(2, 3, cost = "{1}{G}", text = {
                selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.ZERO, condition = Conditions.YouControl(Filter.Artifact), asThoughFlash = true)
            })
            you.controls(artifact())
            advanceTo(Step.BEGIN_COMBAT)
            illegal { you.casts(ambusher) }
            you.resolves(ambusher, paying = "", with = via(AlternativeCostType.SELF_ALTERNATIVE)).onBattlefield shouldBe true
        }
        rule("601.3b", "flash for an Aura, if it targets the right thing") {
            val grip = permanent("Enchantment — Aura") {
                auraTarget = TargetObject(filter = TargetFilter.Creature)
                conditionalFlash = Conditions.TargetMatchesFilter(Filter.Creature.powerAtLeast(4))
            }
            val (small, big) = you.controls(creature(3, 3)) to you.controls(creature(4, 4))
            legal { you.resolves(grip, small).onBattlefield shouldBe true }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { you.casts(grip, small) }
            you.resolves(grip, big).onBattlefield shouldBe true
        }
        fact("a cast that names what the way it is cast doesn't have, or leaves out what it needs") {
            val bear = opponent.controls(creature(2, 2))
            val overloaded = you.holds(instant("{1}", text = { keywordAbility(KeywordAbility.overload("{2}")) }) {
                val it = target(TargetFilter.Creature); effect = Effects.Destroy(it); overloadEffect = Effects.DestroyAll(Filter.Creature)
            })
            illegal { you.casts(overloaded, bear, paying = "{2}", with = via(AlternativeCostType.OVERLOAD)) }
            legal { you.casts(overloaded, paying = "{2}", with = via(AlternativeCostType.OVERLOAD)) }
            val emerging = you.holds(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.emerge("{5}")) })
            illegal { you.casts(emerging, paying = "{5}", with = via(AlternativeCostType.EMERGE)) }
            val escaping = you.holds(creature(1, 1, cost = "{5}") { keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1))) })
            val fuel = you.hasInGraveyard(land())
            illegal { you.casts(escaping, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(fuel)))) }
        }
    }

    section("Two-faced cards") {
        val dragon = creature(4, 4, cost = "{4}") {
            omen("Strike") { manaCost = "{1}"; typeLine = "Instant — Omen"; spell { effect = gainLife() } }
        }
        rule("721.3d", "an Omen is shuffled into the library as it resolves") {
            val card = you.holds(dragon)
            you.resolves(card, paying = "{1}", with = { copy(faceIndex = 0) })
            (you.life to card.zone) shouldBe (21 to Zone.LIBRARY)
        }
        rule("712.8b", "a modal double-faced card is cast as either face") {
            val celebrant = creature(2, 1, cost = "{2}") {
                modalBack("Silence") { manaCost = "{1}"; typeLine = "Instant"; spell { effect = gainLife() } }
            }
            val (front, back) = you.holds(celebrant) to you.holds(celebrant)
            you.resolves(front)
            you.resolves(back, paying = "{1}", with = { copy(faceIndex = 0) })
            Triple(front.onBattlefield, back.zone, you.life) shouldBe Triple(true, Zone.GRAVEYARD, 21)
        }
        for ((kind, celebrant) in listOf(
            "spell" to creature(2, 1, cost = "{2}") { modalBack("Silence") { manaCost = "{1}"; typeLine = "Instant"; spell { effect = gainLife() } } },
            "permanent" to CardDefinition.modalDoubleFacedPermanent(creature(2, 1, cost = "{2}"), artifact("{1}")),
        )) rule("712.11b", "either face is offered, a $kind back marked as the back, and an unaffordable face still listed") {
            val card = you.holds(celebrant)
            you.addMana("{1}")
            val offers = LegalActionEnricher(driver.services.manaSolver, driver.cardRegistry)
                .enrich(driver.legalActions(you.id), state, you.id)
                .filter { (it.action as? CastSpell)?.cardId == card.id }
            offers.associate { it.castsTransformed to it.isAffordable } shouldBe mapOf(true to true, false to false)
        }
        rule("702.102d", "fused halves are done in order, so the second sees what the first did") {
            val card = you.holds(card("Turn // Burn") {
                layout = CardLayout.SPLIT
                keywords(Keyword.FUSE)
                face("Turn") { manaCost = "{1}"; typeLine = "Instant"; spell { val it = target(TargetFilter.Creature); effect = Effects.SetBasePowerAndToughness(0, 1, it, Duration.EndOfTurn) } }
                face("Burn") { manaCost = "{1}"; typeLine = "Instant"; spell { val it = target(Targets.Any); effect = Effects.DealDamage(1, it) } }
            })
            val giant = opponent.controls(creature(6, 6))
            you.resolves(card, giant, giant, paying = "{2}") { copy(castFused = true) }
            giant.inGraveyard shouldBe true
        }
        rule("712.9", "played as a land by its back face, which has its own way of entering") {
            val grace = you.holds(CardDefinition.modalDoubleFacedLand(creature(2, 2, cost = "{3}"), land(text = { replacementEffect(EntersTapped()) })))
            you.takes { PlayLand(it, grace.id, asBackFace = true) }
            (grace.isCreature to grace.isTapped) shouldBe (false to true)
        }
    }
})
