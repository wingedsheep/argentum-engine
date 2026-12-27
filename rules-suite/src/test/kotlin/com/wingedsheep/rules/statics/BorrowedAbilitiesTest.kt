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

/** Permanents that have the abilities, keywords or types of other objects, and what counts as one of those. */
class BorrowedAbilitiesTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)
    fun doing(effect: Effect, vararg keywords: Keyword, cost: AbilityCost = Costs.Free) = creature(1, 1, *keywords) { activatedAbility { this.cost = cost; this.effect = effect } }

    section("Activated abilities of other permanents") {
        fact("all of them, mana and loyalty abilities included") {
            opponent.controls(land { activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddColorlessMana(1) } })
            opponent.controls(planeswalker(3) { loyaltyAbility(0) { effect = gainLife(1) } })
            opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife(10) } })
            val mimic = you.controls(creature(2, 2) { staticAbility { ability = GainActivatedAbilitiesOfPermanents(Group.source(), anything.opponentControls(), CopiedAbilities.ALL) } })
            you.legalActions.count { it is ActivateAbility && it.sourceId == mimic.id } shouldBe 3
        }
        fact("only loyalty abilities, on a planeswalker") {
            opponent.controls(planeswalker(3) { loyaltyAbility(2) { effect = gainLife(1) } })
            opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife(10) } })
            val bolas = you.controls(permanent("Legendary Planeswalker — Bolas") {
                startingLoyalty = 4
                staticAbility { ability = GainActivatedAbilitiesOfPermanents(Group.source(), anything.opponentControls(), CopiedAbilities.LOYALTY) }
            })
            you.activates(bolas)
            resolve()
            (you.life to bolas.counters(CounterType.LOYALTY)) shouldBe (21 to 6)
        }
        fact("all but loyalty abilities, paid for with mana of any color") {
            opponent.controls(artifact { activatedAbility { cost = Costs.Mana("{G}"); effect = gainLife(10) } })
            opponent.controls(planeswalker(3) { loyaltyAbility(0) { effect = gainLife(1) } })
            val fence = you.controls(creature(2, 2) {
                staticAbility { ability = GainActivatedAbilitiesOfPermanents(Group.source(), anything.opponentControls(), CopiedAbilities.NON_LOYALTY, spendAsThoughAnyColor = true) }
            })
            you.activates(fence, paying = "{R}")
            resolve()
            you.life shouldBe 30
            illegal { you.activates(fence, index = 1) }
        }
    }

    section("Activated abilities of cards") {
        fun heir(donors: DonorCards, oncePerTurnEach: Boolean = false, text: CardBuilder.() -> Unit = {}) = creature(2, 2) {
            text()
            staticAbility { ability = HasAllActivatedAbilitiesOfCards(donors, cardFilter = creatures, oncePerTurnEach = oncePerTurnEach) }
        }
        fact("in your graveyard") {
            you.hasInGraveyard(doing(gainLife()))
            opponent.hasInGraveyard(doing(gainLife()))
            val it = you.controls(heir(DonorCards.YOUR_GRAVEYARD))
            you.legalActions.count { a -> a is ActivateAbility && a.sourceId == it.id } shouldBe 1
            you.activates(it)
            resolve()
            you.life shouldBe 21
        }
        fact("on top of your library") {
            val it = you.controls(heir(DonorCards.TOP_OF_YOUR_LIBRARY))
            illegal { you.activates(it) }
            you.hasOnTopOfLibrary(doing(gainLife()))
            you.activates(it)
        }
        fact("anywhere in exile, each once a turn") {
            opponent.hasInExile(doing(gainLife()))
            val it = you.controls(heir(DonorCards.ALL_EXILE, oncePerTurnEach = true))
            you.activates(it)
            resolve()
            illegal { you.activates(it) }
            advanceToNextTurn()
            you.activates(it)
        }
        fact("exiled with it") {
            val it = you.controls(heir(DonorCards.LINKED_EXILE) { activatedAbility { cost = Costs.Free; val card = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(card) } })
            opponent.hasInExile(doing(gainLife(100)))
            you.activates(it, you.hasInGraveyard(doing(gainLife())))
            resolve()
            you.activates(it, index = 1)
            resolve()
            you.life shouldBe 21
        }
        rule("702.167c", "it was crafted from") {
            val back = creature(1, 1, cost = "", type = "Artifact Creature — Golem") { staticAbility { ability = HasAllActivatedAbilitiesOfCards(DonorCards.CRAFT_MATERIALS) } }
            val jewel = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(creatures, "{2}", count = 1) }, back))
            you.activates(jewel, paying = "{2}") { copy(costPayment = costs(exiling = listOf(you.hasInGraveyard(doing(gainLife()))))) }
            resolve()
            you.activates(jewel)
            resolve()
            you.life shouldBe 21
        }
    }

    section("Keywords of cards") {
        fun soul(pool: KeywordCardPool, vararg families: KeywordFamily, keywords: List<Keyword> = listOf(Keyword.FLYING, Keyword.TRAMPLE), text: CardBuilder.() -> Unit = {}) = creature(4, 4, cost = "{1}") {
            text()
            staticAbility { ability = GainKeywordsOfCards(keywords, families.toSet(), pool) }
        }
        fact("exiled with it") {
            val it = you.controls(soul(KeywordCardPool.CARDS_EXILED_WITH_SOURCE) { activatedAbility { cost = Costs.Free; val card = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(card) } })
            opponent.hasInExile(creature(1, 1, Keyword.TRAMPLE))
            you.activates(it, you.hasInGraveyard(creature(1, 1, Keyword.FLYING)))
            resolve()
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { k -> it has k } shouldBe listOf(true, false)
        }
        fact("exiled to delve for it") {
            val card = you.hasInGraveyard(creature(1, 1, Keyword.FLYING))
            you.resolves(soul(KeywordCardPool.CREATURE_CARDS_EXILED_WITH_DELVE) { keywords(Keyword.DELVE) }, paying = "") {
                copy(alternativePayment = AlternativePaymentChoice(delvedCards = listOf(card.id)))
            } has Keyword.FLYING shouldBe true
        }
        fact("in exile with a counter") {
            opponent.hasInExile(creature(1, 1, Keyword.TRAMPLE))
            opponent.hasInExile(creature(1, 1, Keyword.FLYING)).withCounters(CounterType.BLOOD, 1)
            val it = you.controls(creature(1, 1) {
                staticAbility { ability = GainKeywordsOfCards(listOf(Keyword.FLYING, Keyword.TRAMPLE), cards = KeywordCardPool.CREATURE_CARDS_IN_EXILE, requiredCounter = CounterType.BLOOD) }
            })
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { k -> it has k } shouldBe listOf(true, false)
        }
        fact("in exile, but none from a face-down card") {
            opponent.hasInExile(creature(1, 1, Keyword.TRAMPLE))
            val hidden = you.holds(creature(1, 1, Keyword.FLYING))
            you.does(Effects.Pipeline { move(gather(Zone.HAND), CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN) })
            hidden.zone shouldBe Zone.EXILE
            val it = you.controls(soul(KeywordCardPool.CREATURE_CARDS_IN_EXILE))
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { k -> it has k } shouldBe listOf(false, true)
        }
        fun shifter() = soul(KeywordCardPool.OPPOSING_CREATURES_WITH_DIFFERENT_NAME, KeywordFamily.COLOR_PROTECTION)
        fact("creatures opponents control by another name") {
            val shifter = shifter()
            val it = you.controls(shifter)
            you.controls(creature(1, 1, Keyword.TRAMPLE))
            opponent.controls(shifter)
            val angel = opponent.controls(creature(1, 1, Keyword.FLYING) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { k -> it has k } shouldBe listOf(true, false)
            illegal { opponent.casts(damageSpell(1, cost = "{R}"), it) }
            opponent.does(angel) { Effects.Destroy(it) }
            (it has Keyword.FLYING) shouldBe false
        }
        rule("102.3", "but not those a teammate does", players = 4, format = Format.TwoHeadedGiant()) {
            val it = you.controls(shifter())
            seats[1].controls(creature(1, 1, Keyword.FLYING))
            (it has Keyword.FLYING) shouldBe false
            seats[2].controls(creature(1, 1, Keyword.FLYING))
            (it has Keyword.FLYING) shouldBe true
        }
        rule("702.16a", "every variety of hexproof, landwalk and protection") {
            you.hasInGraveyard(creature(1, 1, Keyword.FORESTWALK) {
                keywordAbility(KeywordAbility.protectionFrom(Color.RED))
                keywordAbility(KeywordAbility.Hexproof(ProtectionScope.Color(Color.BLACK)))
            })
            val it = you.controls(soul(KeywordCardPool.CREATURE_CARDS_IN_GRAVEYARDS, *KeywordFamily.entries.toTypedArray(), keywords = emptyList()))
            illegal { you.casts(damageSpell(1, cost = "{R}"), it) }
            illegal { opponent.casts(targeting(TargetFilter.Creature, cost = "{B}") { t -> Effects.Tap(t) }, it) }
            opponent.controls(land("Basic Land — Forest"))
            attack(it)
            val blocker = opponent.controls(bear)
            illegal { block(blocker to it) }
        }
        rule("702.167c", "it was crafted from") {
            val back = creature(1, 1, cost = "", type = "Artifact Creature — Golem") {
                staticAbility { ability = GainKeywordsOfCards(listOf(Keyword.FLYING, Keyword.TRAMPLE), cards = KeywordCardPool.CRAFT_MATERIALS) }
            }
            opponent.hasInExile(creature(1, 1, Keyword.TRAMPLE))
            val throne = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(creatures, "{2}", count = 1) }, back))
            you.activates(throne, paying = "{2}") { copy(costPayment = costs(exiling = listOf(you.hasInGraveyard(creature(1, 1, Keyword.FLYING))))) }
            resolve()
            listOf(Keyword.FLYING, Keyword.TRAMPLE).map { k -> throne has k } shouldBe listOf(true, false)
        }
    }

    section("Types, wherever the card is") {
        fun Section.everywhere(words: String, ability: StaticAbility, wanted: Filter, asItEnters: Game.() -> Unit = {}) = rule("611.3a", words) {
            you.casts(enchantment { if (words.startsWith("the chosen")) replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE)); staticAbility { this.ability = ability } })
            resolveTop()
            asItEnters()
            val mine = listOf(you.controls(bear), you.holds(bear), you.hasInGraveyard(bear), you.casts(bear))
            val theirs = opponent.holds(bear)
            val found = matching(wanted)
            mine.map { it in found } shouldBe List(4) { true }
            (theirs in found) shouldBe false
        }
        val yours = Group(creatures.youControl())
        everywhere("an added card type", GrantCardType("ARTIFACT", yours, includeControlledSpells = true, includeOwnedCardsOutsideBattlefield = true), Filter.Artifact)
        everywhere("the chosen creature type", GrantChosenSubtype(yours, includeControlledSpells = true, includeOwnedCardsOutsideBattlefield = true), anything.withSubtype("Elf")) { chooseOption("Elf") }
        everywhere("every creature type", IsAllCreatureTypes(yours, includeControlledSpells = true, includeOwnedCardsOutsideBattlefield = true), anything.withSubtype("Goblin"))
        everywhere("more power and toughness", ModifyStats(5, 0, yours, includeControlledSpells = true, includeOwnedCardsOutsideBattlefield = true), creatures.powerAtLeast(7))
        rule("611.3a", "a fixed subtype, for cards and permanents but not spells") {
            you.controls(static(GrantSubtype("Elf", yours, includeOwnedCardsOutsideBattlefield = true)))
            val elves = listOf(you.controls(bear), you.holds(bear), you.hasInGraveyard(bear))
            you.casts(bear)
            opponent.holds(bear)
            // Asked of a source: an unsourced question also expects a card in hand to be what it will be as a spell.
            matching(anything.withSubtype("Elf"), source = elves[0]) shouldBe elves.toSet()
        }
        rule("205.1a", "another creature type, or none, leaves other subtypes alone, but having no subtypes doesn't") {
            for ((ability, subtypes) in listOf(
                TransformPermanent(setCreatureSubtypes = setOf("Fish")) to setOf("Fish", "Equipment"),
                TransformPermanent(clearCreatureSubtypes = true) to setOf("Equipment"),
                TransformPermanent(clearSubtypes = true) to emptySet(),
            )) {
                val it = you.controls(creature(2, 2, type = "Artifact Creature — Bear Equipment"))
                you.resolves(aura { staticAbility { this.ability = ability } }, it)
                it.subtypes shouldBe subtypes
            }
        }
    }

    section("Lost, or never had") {
        rule("613.1f", "all abilities but mana abilities") {
            you.controls(static(LoseAllAbilities(Group(Filter.Land), exceptManaAbilities = true)))
            val soil = you.controls(land {
                activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddColorlessMana(1) }
                activatedAbility { cost = Costs.Free; effect = gainLife() }
            })
            you.activates(soil)
            illegal { you.activates(soil, index = 1) }
        }
        rule("113.12", "a keyword, and any later one") {
            val ghost = opponent.controls(creature(2, 2, Keyword.HEXPROOF))
            you.controls(static(RemoveKeywordStatic(Keyword.HEXPROOF, Group(creatures), cantHaveOrGain = true)))
            opponent.does(ghost) { Effects.GrantKeyword(Keyword.HEXPROOF, it) }
            you.casts(destroySpell, ghost)
        }
        fact("protection from enchantments can spare its own Aura and still prohibit new ones") {
            val host = you.controls(bear)
            val old = you.resolves(aura(), host)
            val ward = you.resolves(aura {
                staticAbility { ability = GrantProtectionFromCardType(CardType.ENCHANTMENT, spares = ProtectionSpares.SELF) }
            }, host)
            (old.onBattlefield to ward.onBattlefield) shouldBe (false to true)
            illegal { you.casts(aura(), host) }
            you.does(host) { Effects.GrantProtectionFromCardType(CardType.ENCHANTMENT, it) }
            ward.onBattlefield shouldBe false
        }
        rule("702.16n", "protection that spares this Aura, or every Aura") {
            fun red(spares: ProtectionSpares) = GrantProtection(Color.RED, spares = spares)
            fun each(spares: ProtectionSpares) = GrantProtectionFromToGroup(ProtectionScope.Colors(Color.entries.toSet()), spares = spares)
            for (protection in listOf(::red, ::each)) for ((spares, survivors) in listOf(ProtectionSpares.SELF to 1, ProtectionSpares.AURAS to 2)) {
                val it = you.controls(bear)
                val other = you.resolves(aura(cost = "{R}"), it)
                val ward = you.resolves(aura(cost = "{R}") { staticAbility { ability = protection(spares) } }, it)
                listOf(other, ward).count { a -> a.onBattlefield } shouldBe survivors
            }
        }
        rule("101.2", "Auras other than this one") {
            val it = you.controls(bear)
            val first = you.resolves(aura { staticAbility { ability = PreventEnchantment(exceptSource = true, filter = Group.attachedCreature()) } }, it)
            illegal { you.casts(aura(), it) }
            first.onBattlefield shouldBe true
        }
        rule("702.16p", "protection that spares what you already attached to it, but nothing later or anyone else's") {
            val it = you.controls(bear)
            val ribbon = aura(cost = "{R}") { keywords(Keyword.FLASH) }
            val (mine, theirs) = you.resolves(ribbon, it) to opponent.resolves(ribbon, it)
            you.casts(aura {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                staticAbility { ability = GrantProtectionFromChosenColorToGroup(filter = Filters.EnchantedCreature, spares = ProtectionSpares.CONTROLLED_ATTACHMENTS) }
            }, it)
            resolveTop()
            chooseColor(Color.RED)
            (mine.onBattlefield to theirs.onBattlefield) shouldBe (true to false)
            illegal { you.casts(ribbon, it) }
        }
    }
})
