package com.wingedsheep.rules.replacement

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
import com.wingedsheep.sdk.scripting.ModeOption
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** "As it enters, choose ...": what may be chosen, who chooses, and what the permanent then does with it. */
class EnteringChoicesTest : RulesTest({
    val bear = creature(2, 2, name = "Chosen Bear")
    val relic = artifact()

    section("A card name") {
        fun naming(pool: CardNamePool = CardNamePool.ANY, source: CardNameSource = CardNameSource.ANY_CARD) = enchantment {
            replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = pool, cardNameSource = source))
            staticAbility { ability = PlayersCantCastSpells(Player.Each, spellFilter = anything.namedFromChosenComponent()) }
        }
        val spell = instant { effect = Effects.Nothing }
        val gold = artifact(); val soil = land(); val waste = land("Basic Land", name = "Waste")
        val kinds = mapOf("creature" to bear, "artifact" to gold, "instant" to spell, "land" to soil, "basic" to waste)
        fun Section.pool(words: String, pool: CardNamePool, vararg allowed: String) = fact(words) {
            kinds.values.forEach { you.hasInGraveyard(it) }
            you.casts(naming(pool))
            resolveTop()
            val offered = pending<ChooseOptionDecision>().options
            kinds.filterValues { it.name in offered }.keys shouldBe allowed.toSet()
        }
        pool("of an artifact", CardNamePool.ARTIFACT, "artifact")
        pool("of a creature", CardNamePool.CREATURE, "creature")
        pool("of anything but a land", CardNamePool.NONLAND, "creature", "artifact", "instant")
        pool("of a noncreature, nonland card", CardNamePool.NONCREATURE_NONLAND, "artifact", "instant")
        pool("of a nonartifact, nonland card", CardNamePool.NONARTIFACT_NONLAND, "creature", "instant")
        pool("of a nonbasic land", CardNamePool.NONBASIC_LAND, "land")
        pool("of anything but a basic land", CardNamePool.EXCEPT_BASIC_LAND, "creature", "artifact", "instant", "land")
        fact("of a nonland card the opponents just revealed from their hands") {
            val shown = opponent.holds(bear)
            opponent.holds(soil); you.holds(gold)
            you.casts(naming(CardNamePool.NONLAND, CardNameSource.OPPONENTS_REVEALED_HANDS))
            resolveTop()
            pending<ChooseOptionDecision>().options shouldBe listOf(bear.name)
            chooseOption(0)
            you.sees(shown) shouldBe true
            illegal { opponent.casts(shown) }
        }
        fact("after looking at an opponent's hand") {
            val secret = opponent.holds(bear)
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.ANY, lookAtOpponentHand = true)) })
            you.sees(secret) shouldBe false
            resolveTop()
            you.sees(secret) shouldBe true
            chooseOption(bear.name)
        }
        for ((how, enters) in listOf<Pair<String, Game.(CardDefinition) -> Unit>>(
            "cast" to { you.casts(it); resolveTop() },
            "put onto the battlefield" to { card -> you.does(you.holds(card)) { Effects.PutOntoBattlefield(it) } },
        )) fact("after looking at the hand of an opponent you pick, $how", players = 3) {
            val (theirs, picked) = listOf(opponent, thirdPlayer).map { it.holds(bear) }
            enters(enchantment { replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.ANY, lookAtOpponentHand = true)) })
            chooseOption("$thirdPlayer")
            listOf(theirs, picked).map(you::sees) shouldBe listOf(false, true)
            seat(decision!!.playerId) shouldBe you
            chooseOption(bear.name)
        }
        fact("and a second one, chosen by an opponent") {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.EXCEPT_BASIC_LAND))
                replacementEffect(EntersWithChoice(ChoiceType.SECOND_CARD_NAME, chooser = Player.AnOpponent, cardNamePool = CardNamePool.EXCEPT_BASIC_LAND))
                staticAbility { ability = PlayersCantCastSpells(Player.Each, spellFilter = anything.namedFromChosenComponent() or anything.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME)) }
            })
            val cards = listOf(bear, relic, spell).map { you.holds(it) }
            resolveTop()
            for ((player, name) in listOf(you to bear.name, opponent to relic.name)) {
                seat(decision!!.playerId) shouldBe player
                chooseOption(name)
            }
            cards.map(you::canCast) shouldBe listOf(false, false, true)
        }
    }

    section("Something else") {
        fact("a land type") {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.LAND_TYPE))
                staticAbility { ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Group(Filter.Land, chosenSubtypeKey = "chosenLandType")) }
            })
            resolveTop()
            chooseOption("Desert")
            val lands = listOf("Land — Desert", "Land — Gate").map { you.controls(land(it, name = it)) }
            lands.map { it has Keyword.INDESTRUCTIBLE } shouldBe listOf(true, false)
        }
        fact("a planeswalker type") {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.PLANESWALKER_TYPE))
                staticAbility { ability = GrantKeyword(Keyword.HEXPROOF, Group(Filter.Planeswalker.youControl(), chosenSubtypeKey = "chosenPlaneswalkerType")) }
            })
            resolveTop()
            chooseOption("Jace")
            you.controls(planeswalker(2)) has Keyword.HEXPROOF shouldBe true
        }
        fact("an opponent", players = 3) {
            thirdPlayer.holds(bear)
            val rack = you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.OPPONENT)) })
            resolveTop()
            chooseOption("Player 3")
            count(DynamicAmounts.zone(Player.ChosenOpponent, Zone.HAND).count(), rack) shouldBe 1
        }
        rule("614.12a", "an opponent, who gets it", players = 3) {
            val curse = you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.OPPONENT, chosenOpponentControls = true)) })
            resolveTop()
            chooseOption("Player 3")
            curse.controller shouldBe thirdPlayer
        }
        fact("a number at random") {
            val haktos = you.resolves(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.NUMBER, minValue = 2, maxValue = 4, atRandom = true))
                for (number in 2..4) staticAbility { condition = Conditions.CastChoiceIs(ChoiceSlot.CHOSEN_NUMBER, "$number"); ability = ModifyStats(number, 0, Group.source()) }
            })
            (haktos.power in 3..5) shouldBe true
            val draw = driver.events.filterIsInstance<OptionDrawnAtRandomEvent>().single()
            (draw.options to draw.chosen) shouldBe (listOf("2", "3", "4") to "${haktos.power!! - 1}")
        }
        fact("a permanent or nothing, and then something is done with it") {
            val gem = you.controls(relic)
            val sphinx = creature(2, 2) {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD, permanentFilter = Filter.Artifact, mayChooseNothing = true,
                    then = Effects.ReturnToHand(EffectTarget.ChosenCreature)))
            }
            for ((picks, after) in listOf(emptyList<Obj>() to Zone.BATTLEFIELD, listOf(gem) to Zone.HAND)) {
                you.casts(sphinx)
                resolveTop()
                choose(*picks.toTypedArray())
                resolve()
                gem.zone shouldBe after
            }
        }
        rule("614.1e", "its size, again when turned face up") {
            val shifter = you.casts(creature(0, 0, cost = "{5}") {
                replacementEffect(EntersWithChoice(ChoiceType.MODE, alsoAsTurnedFaceUp = true, modeOptions = listOf(
                    ModeOption(id = "5/1", label = "5/1", becomes = EntryCharacteristics(5, 1)),
                    ModeOption(id = "1/5", label = "1/5", becomes = EntryCharacteristics(1, 5)),
                )))
                morph = "{1}"
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            shifter.stats shouldBe (2 to 2)
            you.takes("{1}") { TurnFaceUp(it, shifter.id, PaymentStrategy.FromPool) }
            chooseOption("1/5")
            shifter.stats shouldBe (1 to 5)
        }
        fact("a card type, after a look at an opponent's hand") {
            val held = opponent.holds(artifact())
            you.casts(creature(3, 3) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.ChooseCardTypeForSource(allowedCardTypes = listOf("Artifact", "Instant"), lookAtOpponentHand = true)
                }
                staticAbility { ability = ModifySpellCost(SpellCostTarget.AnyCaster(Filter.Any.ofChosenCardTypeComponent()), CostModification.IncreaseGeneric(1)) }
            })
            advanceToDecision()
            you.sees(held) shouldBe true
            chooseOption("Artifact")
            illegal { you.casts(artifact()) }
            you.casts(artifact(), paying = "{1}")
        }
        fact("a card type, after a look at the hand of the opponent you chose", players = 3) {
            val (theirs, picked) = listOf(opponent, thirdPlayer).map { it.holds(artifact()) }
            you.does(Effects.ChooseOpponent() then
                Effects.ChooseCardTypeForSource(allowedCardTypes = listOf("Artifact", "Instant"), lookAtOpponentHand = true))
            chooseOption("$thirdPlayer")
            listOf(theirs, picked).map(you::sees) shouldBe listOf(false, true)
            chooseOption("Artifact")
        }
        fact("a color, for as long as an opponent has the most of it") {
            val herald = you.controls(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                val leads = ColorIsMostCommon(player = Player.EachOpponent, filter = Filter.Permanent, color = Color.RED, includeTies = false)
                staticAbility { ability = ModifyStats(1, 1, Group(Filter.Creature)); condition = leads }
            })
            val red = opponent.controls(creature(1, 1, cost = "{R}"))
            red.power shouldBe 2
            opponent.controls(creature(1, 1, cost = "{G}"))
            red.power shouldBe 1
            herald.onBattlefield shouldBe true
        }
        rule("702.136a", "riot: a counter or haste, printed or given, however it enters, and haste if it can't have the counter") {
            you.controls(static(GrantKeyword(Keyword.RIOT, Group(Filter.Creature.youControl()))))
            val bear = you.hasInGraveyard(creature(2, 2))
            you.does(bear) { Effects.PutOntoBattlefield(it) }
            decision shouldNotBe null
            chooseOption(0)
            (bear.counters() to (bear has Keyword.HASTE)) shouldBe (1 to false)
            fun riots(text: CardBuilder.() -> Unit = {}) = you.casts(creature(2, 2) { riot(); text() }).also { resolveTop() }
            val twice = riots()
            chooseOption(0)
            chooseOption(1)
            (twice.counters() to (twice has Keyword.HASTE)) shouldBe (1 to true)
            you.does(Effects.DestroyAll(Filter.Enchantment))
            val sealed = riots { flags(AbilityFlag.CANT_RECEIVE_COUNTERS) }
            if (decision != null) chooseOption(0)
            (sealed.counters() to (sealed has Keyword.HASTE)) shouldBe (0 to true)
        }
    }

    section("Asked of a player who leaves the game") {
        val ways = listOf<Pair<String, Game.(CardDefinition) -> Obj>>(
            "cast" to { card -> you.casts(card).also { resolveTop() } },
            "put onto the battlefield" to { card -> you.holds(card).also { held -> you.does(held) { Effects.PutOntoBattlefield(it) } } },
        )
        val typed = creature(2, 2) {
            replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE, chooser = Player.AnOpponent))
            staticAbility { ability = GrantKeyword(Keyword.FLYING, Group.ChosenSubtypeCreatures()) }
        }
        for ((how, enters) in ways) {
            rule("800.4g", "$how: the other opponent chooses instead", players = 3) {
                val (elf, bird) = listOf("Elf", "Bird").map { you.controls(creature(1, 1, type = "Creature — $it", name = "Some $it")) }
                val entering = enters(typed)
                chooseOption("$opponent")
                seat(decision!!.playerId) shouldBe opponent
                driver.submit(Concede(opponent.id)).error shouldBe null
                seat(decision!!.playerId) shouldBe thirdPlayer
                chooseOption("Elf")
                resolve()
                entering.onBattlefield shouldBe true
                ((elf has Keyword.FLYING) to (bird has Keyword.FLYING)) shouldBe (true to false)
            }
            rule("800.4g", "$how: you pick which of the others chooses", players = 4) {
                val entering = enters(typed)
                chooseOption("$opponent")
                driver.submit(Concede(opponent.id)).error shouldBe null
                seat(decision!!.playerId) shouldBe you
                pending<ChooseOptionDecision>().options.size shouldBe 2
                chooseOption("${seats[3]}")
                seat(decision!!.playerId) shouldBe seats[3]
                chooseOption("Elf")
                resolve()
                entering.onBattlefield shouldBe true
            }
            // Each player chooses in turn order; whoever leaves is passed over, whether or not it was theirs.
            for ((leaves, asked) in listOf(1 to 0, 1 to 1, 2 to 2)) {
                fact("$how: each player chooses but player ${leaves + 1}, who leaves while player ${asked + 1} does", players = 3) {
                    val body = you.controls(creature(1, 1))
                    val entering = enters(creature(2, 2) {
                        replacementEffect(EntersWithChoice(ChoiceType.MODE, chooser = Player.Each,
                            modeOptions = listOf(ModeOption("war", "War"), ModeOption("peace", "Peace"))))
                        staticAbility {
                            ability = GrantDynamicStats(Group(Filter.Creature),
                                powerBonus = DynamicAmounts.conditional(SourceChosenModeIs("war", Player.ControllerOfAffectedEntity), 3, 0),
                                toughnessBonus = Amount.Fixed(0))
                        }
                    })
                    repeat(asked) { chooseOption("War") }
                    seat(decision!!.playerId) shouldBe seats[asked]
                    driver.submit(Concede(seats[leaves].id)).error shouldBe null
                    while (decision != null) {
                        seat(decision!!.playerId) shouldNotBe seats[leaves]
                        chooseOption("War")
                    }
                    resolve()
                    (entering.onBattlefield to body.stats) shouldBe (true to (4 to 1))
                }
            }
        }
    }

    section("What it copies") {
        rule("707.5", "a card in a graveyard, exiled for it") {
            val body = you.hasInGraveyard(creature(4, 5))
            val mimic = you.casts(creature(0, 0) { replacementEffect(EntersAsCopy(copyFromZone = Zone.GRAVEYARD, exileCopiedCard = true)) })
            resolveTop()
            choose(body)
            resolve()
            (mimic.stats to body.zone) shouldBe ((4 to 5) to Zone.EXILE)
        }
        rule("303.4f", "an Aura, then attached to something it can enchant") {
            val (host, other) = you.controls(creature(2, 2)) to you.controls(creature(2, 2))
            val model = you.resolves(aura { staticAbility { ability = ModifyStats(1, 1) } }, host)
            val copier = you.casts(enchantment { replacementEffect(EntersAsCopy(copyFilter = Filter.Enchantment)) })
            resolveTop()
            choose(model)
            choose(other)
            resolve()
            copier.onBattlefield shouldBe true
            listOf(host, other).map { it.stats } shouldBe listOf(3 to 3, 3 to 3)
        }
        rule("707.5", "a creature no more expensive than the mana spent on it") {
            val (cheap, dear) = listOf("{1}", "{4}").map { you.controls(creature(3, 3, cost = it)) }
            val bird = you.casts(creature(1, 1, cost = "{X}") { replacementEffect(EntersAsCopy(filterByTotalManaSpent = true, additionalSubtypes = listOf("Bird"))) }, x = 2)
            resolveTop()
            illegal { choose(dear) }
            choose(cheap)
            resolve()
            bird.stats shouldBe (3 to 3)
        }
        rule("614.1c", "this, whether they like it or not") {
            you.controls(creature(6, 6) {
                replacementEffect(EntersAsCopy(optional = false, copyOf = EffectTarget.Self,
                    appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Creature.youControl(), to = Zone.BATTLEFIELD)))
            })
            you.resolves(bear).stats shouldBe (6 to 6)
        }
        rule("707.5", "a land, entering tapped if so") {
            val source = you.controls(land("Land — Desert", name = "Dune"))
            val vesuva = you.holds(land(name = "Vesuva") { replacementEffect(EntersAsCopy(copyFilter = Filter.Land, tappedIfCopied = true)) })
            you.plays(vesuva)
            choose(source)
            (vesuva.name to vesuva.isTapped) shouldBe ("Dune" to true)
        }
        rule("708.11", "a creature, as it's turned face up") {
            val giant = you.controls(creature(7, 7))
            val shifter = you.casts(creature(0, 1, cost = "{5}") {
                replacementEffect(EntersAsCopy(alsoAsTurnedFaceUp = true, duration = Duration.UntilTurnedFaceDown))
                morph = "{1}"
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            you.takes("{1}") { TurnFaceUp(it, shifter.id, PaymentStrategy.FromPool) }
            choose(giant)
            shifter.stats shouldBe (7 to 7)
        }
        rule("708.8", "as it is turned face up: another creature, and nothing enters") {
            val herald = opponent.controls(creature(1, 4) { triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife(5) } })
            val shifter = you.casts(creature(0, 1, cost = "{2}") {
                keywordAbility(KeywordAbility.morph("{2}"))
                replacementEffect(EntersAsCopy(optional = true, alsoAsTurnedFaceUp = true))
            }, paying = "{3}") { copy(castFaceDown = true) }
            resolveTop()
            you.takes("{2}") { TurnFaceUp(it, shifter.id) }
            choose(herald)
            resolve()
            (shifter.stats to you.life) shouldBe ((1 to 4) to 20)
        }
    }

    section("How others, or only itself, enter") {
        fun Section.others(words: String, effect: ReplacementEffect, outcome: (Obj) -> Boolean) = rule("614.12", words) {
            val lord = you.resolves(creature(2, 2) { replacementEffect(effect) })
            outcome(lord) shouldBe false
            outcome(you.resolves(bear)) shouldBe true
        }
        val yours = EventPattern.ZoneChangeEvent(filter = Filter.Creature.youControl(), to = Zone.BATTLEFIELD)
        others("others with a counter", EntersWithCounters(count = 1, otherOnly = true, appliesTo = yours)) { it.counters() == 1 }
        rule("614.12", "with the counters it is given, not more by its own effect on others") {
            you.controls(creature(1, 1) { replacementEffect(EntersWithCounters(count = 1, otherOnly = true, appliesTo = yours)) })
            you.resolves(creature(1, 1) { replacementEffect(ModifyCounterPlacement()) }).counters() shouldBe 1
            you.resolves(bear).counters() shouldBe 2
        }
        others("others with counters for an amount", EntersWithDynamicCounters(count = DynamicAmounts.fixed(1), otherOnly = true, appliesTo = yours)) { it.counters() == 1 }
        others("others with an added type", EntersAs(characteristics = EntersWithCharacteristics.adding(Subtype("Mutant")), otherOnly = true, appliesTo = yours)) { "Mutant" in it.subtypes }
        rule("614.12", "with counters for what was already there, not for what enters alongside it") {
            val counting = creature(1, 1) {
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.battlefield(Player.You, Filter.Creature).count()))
            }
            you.controls(bear)
            val entering = listOf(bear, counting, bear).map { you.hasInGraveyard(it) }
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) })
            entering.map { it.zone } shouldBe List(3) { Zone.BATTLEFIELD }
            entering[1].counters() shouldBe 1
        }
        rule("614.12", "only itself with a keyword, if kicked") {
            val titan = creature(2, 2) {
                keywordAbility(KeywordAbility.kicker("{2}"))
                replacementEffect(EntersWithAbilities(keywords = listOf(Keyword.TRAMPLE), selfOnly = true, condition = Conditions.WasKicked))
            }
            you.resolves(titan) has Keyword.TRAMPLE shouldBe false
            you.resolves(titan, paying = "{2}", with = paying(ChoiceSlot.KICKED)) has Keyword.TRAMPLE shouldBe true
            you.resolves(bear) has Keyword.TRAMPLE shouldBe false
        }
        rule("702.33f", "separate kickers grant an activation and a trigger as the permanent enters") {
            val body = creature(2, 2) {
                keywordAbility(KeywordAbility.kicker("{B}"))
                keywordAbility(KeywordAbility.kicker("{W}"))
                replacementEffect(EntersWithAbilities(
                    selfOnly = true, condition = Conditions.WasKickedWithFirstKicker,
                    activatedAbilities = listOf(grantedActivatedAbility { cost = Costs.PayLife(1); effect = gainLife(3) })
                ))
                replacementEffect(EntersWithAbilities(
                    selfOnly = true, condition = Conditions.WasKickedWithSecondKicker,
                    triggeredAbilities = listOf(grantedTriggeredAbility { trigger = Triggers.self.enters(); effect = gainLife(5) })
                ))
            }
            val white = you.resolves(body, paying = "{W}") {
                copy(declaredCostSlot = ChoiceSlot.KICKED, declaredCostIndices = setOf(1))
            }
            you.life shouldBe 25
            illegal { you.activates(white) }
            val both = you.resolves(body, paying = "{B}{W}", with = paying(ChoiceSlot.KICKED))
            you.life shouldBe 30
            you.activates(both)
            resolve()
            you.life shouldBe 32
            you.resolves(targeting(TargetFilter.Creature) { Effects.ReturnToHand(it) }, both)
            you.resolves(both)
            illegal { you.activates(both) }
            you.life shouldBe 32
        }
        rule("614.12a", "only if its price can be paid, which isn't optional") {
            val ruins = land { replacementEffect(EntersOnlyIfPaid(cost = Costs.pay.Sacrifice(Filter.Land.untapped(), count = 1), paymentOptional = false)) }
            val broke = you.holds(ruins)
            you.plays(broke)
            broke.inGraveyard shouldBe true
        }
        fact("with counters for cards of either player moved out of exile, both or neither") {
            val despoiler = creature(1, 1) {
                replacementEffect(EntersWithExileCounters(filter = anything.ownedByOpponent(), sourceZone = Zone.EXILE, maxCards = DynamicAmounts.fixed(2),
                    countersPerCard = 2, anyPlayersZone = true, destination = Zone.GRAVEYARD, allOrNone = true))
            }
            val cards = List(2) { opponent.hasInExile(bear) }
            val fed = you.casts(despoiler)
            resolveTop()
            yes()
            resolve()
            fed.counters() shouldBe 4
            opponent.graveyard.toSet() shouldBe cards.toSet()
        }
    }
})
