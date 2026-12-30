package com.wingedsheep.rules.replacement

import com.wingedsheep.engine.core.*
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
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Replacement effects that change how, or as what, a permanent enters the battlefield. */
class EntryReplacementTest : RulesTest({

    val creatures = Filter.Creature
    val bear = creature(2, 2)
    fun entering(filter: Filter) = EventPattern.ZoneChangeEvent(filter, to = Zone.BATTLEFIELD)

    section("Tapped, untapped or changed") {
        rule("701.18b", "played by an opponent excludes putting a creature directly onto the battlefield") {
            opponent.controls(replacing(PermanentsEnterTapped(entering(creatures), playedByOpponent = true)))
            you.resolves(bear).isTapped shouldBe true
            val returned = you.hasInGraveyard(bear)
            you.does(returned) { Effects.PutOntoBattlefield(it) }
            returned.isTapped shouldBe false
        }
        rule("614.1d", "others enter tapped, unless they enter untapped") {
            opponent.controls(replacing(PermanentsEnterTapped(entering(creatures))))
            you.resolves(bear).isTapped shouldBe true
            you.controls(replacing(EntersUntapped(entering(creatures))))
            val late = you.casts(bear)
            resolve()
            late.isTapped shouldBe false
        }
        rule("614.1d", "untapped only while something is true") {
            opponent.controls(replacing(PermanentsEnterTapped(entering(creatures))))
            you.controls(replacing(EntersUntapped(entering(creatures), condition = Conditions.YouControl(Filter.Artifact))))
            you.resolves(bear).isTapped shouldBe true
            you.controls(artifact())
            you.resolves(bear).isTapped shouldBe false
        }
        rule("614.1c", "with a keyword, or as something more") {
            you.controls(replacing(EntersWithAbilities(listOf(Keyword.HASTE))))
            you.controls(replacing(EntersAs(EntersWithCharacteristics(addedSubtypes = setOf(Subtype("Mutant")), addedColors = setOf(Color.BLUE)))))
            val bear = you.resolves(bear)
            bear has Keyword.HASTE shouldBe true
            listOf("Mutant" in bear.subtypes, "BLUE" in bear.colors) shouldBe listOf(true, true)
        }
        rule("611.2e", "as what the effect putting it there says it is, before what it says it becomes") {
            fun arriving(color: Color) = entering(creatures.withColor(color))
            you.controls(replacing(EntersWithCounters(count = 1, appliesTo = entering(creatures.withColor(Color.BLACK).withSubtype("Nightmare")))))
            you.controls(replacing(PermanentsEnterTapped(arriving(Color.GREEN))))
            val nightmare = EntersWithCharacteristics(overrideColors = setOf(Color.BLACK), addedSubtypes = setOf(Subtype("Nightmare")))
            val green = creature(2, 2, cost = "{G}")
            val (alone, together, turned) = List(3) { opponent.hasInGraveyard(green) }
            you.does(alone) { Effects.PutOntoBattlefieldFromGraveyard(it, underYourControl = true, entersWith = nightmare) }
            you.does(together) { Effects.Pipeline { move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD), entersWith = nightmare) } }
            you.does(turned) { Effects.Move(it, Zone.BATTLEFIELD) then Effects.ChangeColor(it, setOf(Color.BLACK), Duration.Permanent) then Effects.AddCreatureType("Nightmare", it) }
            for (it in listOf(alone, together, turned)) {
                (it.colors to it.subtypes) shouldBe (setOf("BLACK") to setOf("Bear", "Nightmare"))
            }
            listOf(alone, together, turned).map { it.counters() to it.isTapped } shouldBe listOf(1 to false, 1 to false, 0 to true)
        }
        rule("105.3", "with other colors in place of its own, or with none") {
            fun Game.returned(entersWith: EntersWithCharacteristics, faceDown: FaceDownMode? = null) = you.hasInGraveyard(creature(2, 2, cost = "{G}")).also {
                you.does(it) { Effects.Pipeline { move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = faceDown, entersWith = entersWith) } }
            }
            returned(EntersWithCharacteristics(overrideColors = emptySet())).colors shouldBe emptySet()
            val both = EntersWithCharacteristics(overrideColors = setOf(Color.RED), addedColors = setOf(Color.WHITE))
            returned(both).colors shouldBe setOf("RED", "WHITE")
            returned(both, FaceDownMode.HIDDEN).colors shouldBe setOf("RED", "WHITE")
        }
        rule("614.1c", "with counters for cards it exiles") {
            val fuel = List(3) { you.hasInGraveyard(bear) }
            val eater = you.casts(creature(0, 0) { replacementEffect(EntersWithExileCounters(creatures, maxCards = Amount.Fixed(2))) })
            resolve()
            choose(fuel[0], fuel[1])
            eater.counters() shouldBe 2
            fuel.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE, Zone.GRAVEYARD)
        }
        rule("508.4", "tapped and attacking, tokens included") {
            you.controls(replacing(PermanentsEnterTapped(entering(creatures.youControl()), attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES)))
            attack(you.controls(bear))
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            you.tokens.single().isTapped shouldBe true
            combatDamage()
            opponent.life shouldBe 17
        }
    }

    section("As it enters") {
        rule("614.12a", "something happens first") {
            you.resolves(artifact { replacementEffect(OnEnterRun(gainLife())) })
            you.life shouldBe 21
        }
        rule("614.12a", "it enters only if a cost is paid") {
            fun diamond() = artifact { replacementEffect(EntersOnlyIfPaid(Costs.pay.Discard(Filter.Land))) }
            you.resolves(diamond()).inGraveyard shouldBe true
            val fuel = you.holds(land())
            val paid = you.casts(diamond())
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(fuel)
            listOf(paid.onBattlefield, fuel.inGraveyard) shouldBe listOf(true, true)
        }
        rule("614.12a", "the cost is asked for as it returns because what exiled it left") {
            fun returned(pay: Boolean): Obj {
                val fuel = opponent.holds(land())
                val diamond = opponent.controls(artifact { replacementEffect(EntersOnlyIfPaid(Costs.pay.Discard(Filter.Land))) })
                val jail = you.resolves(enchantment {
                    triggeredAbility {
                        trigger = Triggers.self.enters()
                        val t = target(TargetFilter.Artifact)
                        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
                    }
                })
                chooseTargets(diamond)
                resolve()
                diamond.zone shouldBe Zone.EXILE
                you.does(jail) { Effects.Destroy(it) }
                pending<SelectCardsDecision>().playerId shouldBe opponent.id
                if (pay) choose(fuel) else choose()
                fuel.inGraveyard shouldBe pay
                return diamond
            }
            returned(pay = true).onBattlefield shouldBe true
            returned(pay = false).inGraveyard shouldBe true
        }
        rule("608.3e", "an entry copy of a kindred instant cannot enter, but a creature can") {
            val spell = you.hasInGraveyard(instant(type = "Kindred Instant — Shapeshifter",
                text = { keywords(Keyword.CHANGELING) }) { effect = gainLife() })
            val creatureCard = you.hasInGraveyard(creature(2, 2, Keyword.CHANGELING))
            val mimic = creature(3, 4) {
                replacementEffect(EntersAsCopy(copyFromZone = Zone.GRAVEYARD, copyFilter = Filter.Any.withSubtype("Doctor")))
            }
            val first = you.casts(mimic)
            resolveTop()
            choose(spell)
            resolve()
            first.inGraveyard shouldBe true
            val exiled = you.hasInExile(mimic)
            you.does(exiled) { Effects.Pipeline {
                move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
            } }
            choose(spell)
            resolve()
            exiled.zone shouldBe Zone.EXILE
            val second = you.casts(mimic)
            resolveTop()
            choose(creatureCard)
            resolve()
            second.stats shouldBe (2 to 2)
        }
        fact("a keyword granted on copying expires and is not copied again") {
            val bear = you.controls(creature(2, 2))
            val mimic = you.casts(creature(0, 1) {
                replacementEffect(EntersAsCopy(grantedUntilEndOfTurn = listOf(Keyword.HASTE)))
            })
            resolveTop()
            choose(bear)
            resolve()
            (mimic has Keyword.HASTE) shouldBe true
            val second = you.casts(creature(0, 1) { replacementEffect(EntersAsCopy()) })
            resolveTop()
            choose(mimic)
            resolve()
            second.stats shouldBe (2 to 2)
            (second has Keyword.HASTE) shouldBe false
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            (mimic has Keyword.HASTE) shouldBe false
            mimic.stats shouldBe (2 to 2)
        }
        fact("a keyword granted on copying also reaches a copy put onto the battlefield") {
            val bear = you.controls(creature(2, 2))
            val mimic = you.hasInExile(creature(0, 1) {
                replacementEffect(EntersAsCopy(grantedUntilEndOfTurn = listOf(Keyword.HASTE)))
            })
            you.does(mimic) { Effects.Pipeline {
                move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
            } }
            choose(bear)
            resolve()
            mimic.stats shouldBe (2 to 2)
            (mimic has Keyword.HASTE) shouldBe true
        }
        fact("a copy that could not enter keeps no granted keyword for a later entry") {
            val spell = you.hasInGraveyard(instant(type = "Kindred Instant — Shapeshifter",
                text = { keywords(Keyword.CHANGELING) }) { effect = gainLife() })
            val mimic = you.casts(creature(3, 4) {
                replacementEffect(EntersAsCopy(copyFromZone = Zone.GRAVEYARD, copyFilter = Filter.Any.withSubtype("Doctor"),
                    grantedUntilEndOfTurn = listOf(Keyword.HASTE)))
            })
            resolveTop()
            choose(spell)
            resolve()
            mimic.inGraveyard shouldBe true
            you.does(mimic) { Effects.Pipeline {
                move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
            } }
            choose()
            resolve()
            mimic.stats shouldBe (3 to 4)
            (mimic has Keyword.HASTE) shouldBe false
        }
        rule("707.5", "it may be a copy") {
            val giant = opponent.controls(creature(6, 6, Keyword.FLYING))
            val clone = you.casts(creature(0, 1) { replacementEffect(EntersAsCopy(additionalKeywords = listOf(Keyword.HASTE))) })
            resolve()
            if (decision is YesNoDecision) yes()
            choose(giant)
            clone.stats shouldBe (6 to 6)
            (clone has Keyword.FLYING && clone has Keyword.HASTE) shouldBe true
        }
        fact("under another player's control") {
            you.controls(replacing(RedirectEntryController(entering(creatures))))
            val taken = opponent.hasInGraveyard(bear)
            opponent.does(taken) { Effects.Move(it, Zone.BATTLEFIELD) }
            taken.controller shouldBe you
        }
        fact("under another player's control, a land they play included, which still uses up their land play") {
            you.controls(replacing(RedirectEntryController(entering(Filter.Land))))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            val (first, second) = List(2) { opponent.holds(land()) }
            opponent.plays(first)
            first.controller shouldBe you
            illegal { opponent.plays(second) }
        }
        fact("and then its putter does something") {
            you.controls(replacing(PutOntoBattlefieldThen(gainLife(), Player.You, appliesTo = entering(creatures))))
            you.resolves(bear)
            you.life shouldBe 21
        }
        rule("614.12", "taking the counters off other permanents") {
            val other = you.controls(creature(2, 2)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val relic = opponent.controls(artifact()).withCounters(CounterType.CHARGE, 1)
            val thief = you.resolves(creature(1, 1) {
                replacementEffect(EntersRemovingCounters(Filter.Permanent, CounterType.PLUS_ONE_PLUS_ONE))
            })
            listOf(other.stats, thief.stats) shouldBe listOf(2 to 2, 4 to 4)
            relic.counters(CounterType.CHARGE) shouldBe 0
        }
        rule("707.9a", "as a copy, with something that then happens to what it copied") {
            val copier = creature(0, 1) { replacementEffect(EntersAsCopy(whenCopied = Effects.Tap(EffectTarget.TriggeringEntity))) }
            val bear = you.controls(creature(2, 2))
            val clone = you.casts(copier)
            resolveTop()
            choose(bear)
            resolve()
            (clone.isTapped to bear.isTapped) shouldBe (false to true)
        }
        rule("702.63a", "as a copy that has vanishing 3, unless what it copied has its own") {
            val copier = creature(0, 1) { replacementEffect(EntersAsCopy(exceptions = CopyExceptions(numericKeywordsIfAbsent = listOf(KeywordAbility.Numeric(Keyword.VANISHING, 3))))) }
            for ((model, counters) in listOf(creature(2, 2) to 3, creature(2, 2) { keywordAbility(KeywordAbility.vanishing(5)) } to 5)) {
                val copied = you.controls(model)
                val clone = you.casts(copier)
                resolveTop()
                choose(copied)
                resolve()
                clone.counters(CounterType.TIME) shouldBe counters
            }
        }
        rule("614.12", "taking the counters off any number of permanents you choose, for twice as many") {
            val (taken, spared, plain) = List(3) { opponent.controls(creature(1, 1)) }
            listOf(taken, spared).forEach { it.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2) }
            val relic = opponent.controls(artifact()).withCounters(CounterType.CHARGE, 1)
            val sin = you.casts(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD, permanentFilter = Filter.Permanent, mayChooseNothing = true, anyNumber = true))
                replacementEffect(EntersRemovingCounters(Filter.Permanent, CounterType.PLUS_ONE_PLUS_ONE, chosenOnly = true, multiplier = 2))
            })
            resolveTop()
            choose(taken, plain, relic)
            listOf(taken, spared, sin).map { it.counters() } shouldBe listOf(0, 2, 6)
            relic.counters(CounterType.CHARGE) shouldBe 0
        }
        rule("707.5", "it may be a copy, only while something is true, and never of itself") {
            val giant = opponent.controls(creature(6, 6))
            val raider = you.hasInGraveyard(creature(2, 2) { replacementEffect(EntersAsCopy(optional = true, condition = Conditions.YouAttackedThisTurn)) })
            you.does(raider) { Effects.PutOntoBattlefield(it) }
            (decision to raider.stats) shouldBe (null to (2 to 2))
            you.does(raider) { Effects.Destroy(it) }
            attack(you.controls(bear))
            you.does(raider) { Effects.PutOntoBattlefield(it) }
            pending<SelectCardsDecision>().options shouldNotContain raider.id
            choose(giant)
            raider.stats shouldBe (6 to 6)
        }
    }

    section("As it transforms") {
        fun transforming(back: CardBuilder.() -> Unit) = CardDefinition.doubleFacedPermanent(
            frontFace = creature(1, 1, cost = "{0}"),
            backFace = permanent("Enchantment — Aura Curse", cost = "", text = back),
        )
        rule("701.27a", "it is attached to a player") {
            val curse = you.controls(transforming { auraTarget = Targets.Player; replacementEffect(AttachToPlayerAsTransforms()) })
            you.does(curse) { Effects.Transform(it) }
            chooseOption(1)
            curse.onBattlefield shouldBe true
        }
        rule("701.27a", "it becomes a copy") {
            val giant = you.hasInExile(creature(6, 6))
            val shifter = you.controls(CardDefinition.doubleFacedCreature(
                creature(1, 1),
                creature(4, 4, cost = "") { replacementEffect(BecomesCopyAsTransforms()) },
            ))
            you.does(shifter) { Effects.Transform(it) }
            if (decision != null) choose(giant)
            shifter.stats shouldBe (6 to 6)
        }
    }
})
