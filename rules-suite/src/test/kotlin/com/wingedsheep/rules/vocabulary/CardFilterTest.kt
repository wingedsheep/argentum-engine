package com.wingedsheep.rules.vocabulary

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
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate as Is
import com.wingedsheep.sdk.scripting.predicates.*

/** What each word of a card filter matches: "creature", "blue", "with power 2 or less". */
class CardFilterTest : RulesTest({

    /** One card of every kind. Every row below names exactly the ones it describes. */
    fun Game.zoo() {
        you.controls(creature(2, 2, cost = "{1}{G}", name = "bear"))
        you.controls(creature(1, 3, Keyword.FLYING, cost = "{G}{W}", type = "Legendary Creature — Elf", name = "elf"))
        you.controls(creature(4, 1, cost = "{4}", type = "Artifact Creature — Golem", name = "golem"))
        you.controls(permanent("Artifact", "{0}", "relic") {
            activatedAbility { cost = Costs.Mana("{1}"); effect = gainLife() }
        })
        you.controls(permanent("Enchantment", "{2}{B}{B}", "oath"))
        you.controls(land("Basic Land — Forest", "forest"))
        you.controls(land("Snow Land", "wastes") {
            activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) }
        })
        you.controls(permanent("Legendary Planeswalker — Jace", "{3}{U}", "jace") {
            startingLoyalty = 3
            loyaltyAbility(+1) { effect = gainLife() }
        })
        you.holds(card("shock") {
            manaCost = "{R}"
            typeLine = "Instant"
            keywordAbility(KeywordAbility.kicker("{1}"))
            spell { effect = gainLife() }
        })
        you.holds(card("rite") {
            manaCost = "{X}{U}"
            typeLine = "Kindred Sorcery — Elf"
            keywordAbility(KeywordAbility.cycling("{1}"))
            spell { effect = gainLife() }
        })
    }

    fun Section.describes(words: String, predicate: Is, vararg names: String, knowing: Knowing = { this }) =
        fact("$words: ${names.joinToString()}") {
            zoo()
            matching(predicate, knowing = knowing).map { it.name }.toSet() shouldBe names.toSet()
        }

    section("Types") {
        describes("a creature", Is.IsCreature, "bear", "elf", "golem")
        describes("noncreature", Is.IsNoncreature, "relic", "oath", "forest", "wastes", "jace", "shock", "rite")
        describes("an artifact", Is.IsArtifact, "golem", "relic")
        describes("nonartifact", Is.IsNonartifact, "bear", "elf", "oath", "forest", "wastes", "jace", "shock", "rite")
        describes("an enchantment", Is.IsEnchantment, "oath")
        describes("nonenchantment", Is.IsNonenchantment,
            "bear", "elf", "golem", "relic", "forest", "wastes", "jace", "shock", "rite")
        describes("a land", Is.IsLand, "forest", "wastes")
        describes("nonland", Is.IsNonland, "bear", "elf", "golem", "relic", "oath", "jace", "shock", "rite")
        describes("a basic land", Is.IsBasicLand, "forest")
        describes("a Forest", Is.HasBasicLandType("Forest"), "forest")
        describes("a planeswalker", Is.IsPlaneswalker, "jace")
        describes("an instant", Is.IsInstant, "shock")
        describes("a sorcery", Is.IsSorcery, "rite")
        describes("kindred", Is.IsKindred, "rite")
        describes("a permanent", Is.IsPermanent, "bear", "elf", "golem", "relic", "oath", "forest", "wastes", "jace")
        describes("legendary", Is.IsLegendary, "elf", "jace")
        describes("nonlegendary", Is.IsNonlegendary, "bear", "golem", "relic", "oath", "forest", "wastes", "shock", "rite")
        describes("snow", Is.IsSnow, "wastes")
        describes("an Elf, in any zone", Is.HasSubtype(Subtype.ELF), "elf", "rite")
        describes("not an Elf", Is.And(listOf(Is.IsCreature, Is.NotSubtype(Subtype.ELF))), "bear", "golem")
        describes("an Elf or a Golem", Is.HasAnyOfSubtypes(listOf(Subtype.ELF, Subtype.GOLEM)), "elf", "rite", "golem")
        fact("a battle, a double-faced card and a token") {
            val siege = you.controls(CardDefinition.doubleFacedPermanent(
                frontFace = permanent("Battle — Siege") { startingDefense = 3 },
                backFace = creature(1, 1, cost = ""),
            ))
            you.resolves(spell(Effects.CreateTreasure()))
            matching(Is.IsBattle) shouldBe setOf(siege)
            matching(Is.IsDoubleFaced) shouldBe setOf(siege)
            matching(Is.IsToken) shouldBe you.tokens.toSet()
            matching(Is.And(listOf(Is.IsNontoken, Is.IsPermanent))) shouldBe setOf(siege)
        }
        fact("an adventurer card") {
            val adventurer = you.holds(creature(1, 1) {
                adventure("Side Quest") { manaCost = "{1}"; typeLine = "Sorcery — Adventure"; spell { effect = gainLife() } }
            })
            you.holds(creature(1, 1))
            matching(Is.HasAdventure) shouldBe setOf(adventurer)
        }
    }

    section("Colors and mana costs") {
        describes("green", Is.HasColor(Color.GREEN), "bear", "elf")
        describes("nongreen creatures", Is.And(listOf(Is.IsCreature, Is.NotColor(Color.GREEN))), "golem")
        describes("colorless", Is.IsColorless, "golem", "relic", "forest", "wastes")
        describes("colored", Is.IsColored, "bear", "elf", "oath", "jace", "shock", "rite")
        describes("monocolored", Is.IsMonocolored, "bear", "oath", "jace", "shock", "rite")
        describes("multicolored", Is.IsMulticolored, "elf")
        describes("exactly two colors", Is.HasExactlyColors(2), "elf")
        describes("of the chosen color", Is.HasChosenColor, "shock") { copy(chosenColor = Color.RED) }
        describes("mana value 4", Is.ManaValueEquals(4), "golem", "oath", "jace")
        describes("mana value 4 or greater", Is.ManaValueAtLeast(4), "golem", "oath", "jace")
        describes("mana value 1 or less, X being 0", Is.And(listOf(Is.ManaValueAtMost(1), Is.IsNonland)), "relic", "shock", "rite")
        describes("mana value at most an amount", Is.And(listOf(Is.ManaValueAtMostDynamic(DynamicAmounts.xValue()), Is.IsCreature)),
            "bear", "elf") { copy(xValue = 3) }
        describes("mana value equal to an amount", Is.ManaValueEqualsDynamic(DynamicAmounts.xValue()), "bear", "elf") { copy(xValue = 2) }
        describes("even mana value", Is.And(listOf(Is.ManaValueIsEven, Is.IsCreature)), "bear", "elf", "golem")
        describes("odd mana value", Is.ManaValueIsOdd, "shock", "rite")
        describes("mana cost {4}", Is.ManaCostIs(ManaCost.parse("{4}")), "golem")
        describes("two or more black mana symbols", Is.ColoredManaSymbolsAtLeast(listOf(Color.BLACK), 2), "oath")
        describes("a repeated mana symbol", Is.HasRepeatedManaSymbol, "oath")
        describes("{X} in its cost", Is.HasManaSymbolInCost(ManaSymbolKind.X), "rite")
    }

    section("Power and toughness") {
        describes("power 2", Is.PowerEquals(2), "bear")
        describes("power 2 or greater", Is.PowerAtLeast(2), "bear", "golem")
        describes("power 2 or less", Is.PowerAtMost(2), "bear", "elf")
        describes("power at most an amount", Is.PowerAtMostDynamic(DynamicAmounts.xValue()), "elf") { copy(xValue = 1) }
        describes("power equal to an amount", Is.PowerEqualsDynamic(DynamicAmounts.xValue()), "golem") { copy(xValue = 4) }
        describes("toughness 3", Is.ToughnessEquals(3), "elf")
        describes("toughness 2 or greater", Is.ToughnessAtLeast(2), "bear", "elf")
        describes("toughness 2 or less", Is.ToughnessAtMost(2), "bear", "golem")
        describes("toughness equal to an amount", Is.ToughnessEqualsDynamic(DynamicAmounts.xValue()), "golem") { copy(xValue = 1) }
        describes("toughness greater than power", Is.ToughnessGreaterThanPower, "elf")
        describes("power or toughness 3 or greater", Is.PowerOrToughnessAtLeast(3), "elf", "golem")
        describes("power or toughness 1 or less", Is.PowerOrToughnessAtMost(1), "elf", "golem")
        describes("total power and toughness 4 or less", Is.TotalPowerAndToughnessAtMost(4), "bear", "elf")
        describes("a property compared with an amount", Is.CompareNumericProperty(
            CardNumericProperty.POWER, ComparisonOperator.GT, DynamicAmounts.fixed(3)), "golem")
        fact("power and toughness that aren't equal, as they are now") {
            val lopsided = you.controls(creature(1, 3))
            you.controls(creature(2, 2))
            val grown = you.controls(creature(4, 4) { staticAbility { ability = ModifyStats(1, 0, GroupFilter.source()) } })
            val card = you.holds(creature(3, 1))
            matching(Filter.Creature.powerNotEqualToToughness()) shouldBe setOf(lopsided, grown, card)
        }
        fact("base power and toughness ignore bonuses") {
            val grown = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val plain = you.controls(creature(2, 2))
            matching(Is.BasePowerEquals(1)) shouldBe setOf(grown)
            matching(Is.BaseToughnessEquals(1)) shouldBe setOf(grown)
            matching(Is.PowerEquals(2)) shouldBe setOf(grown, plain)
            matching(Is.PowerGreaterThanBase) shouldBe setOf(grown)
        }
    }

    section("Abilities") {
        describes("with flying", Is.HasKeyword(Keyword.FLYING), "elf")
        describes("without flying", Is.And(listOf(Is.IsCreature, Is.NotKeyword(Keyword.FLYING))), "bear", "golem")
        describes("with cycling", Is.HasCycling, "rite")
        describes("with kicker", Is.HasKicker, "shock")
        describes("with an activated ability", Is.HasActivatedAbility, "relic", "forest", "wastes", "jace")
        describes("with one that isn't a mana or loyalty ability", Is.HasNonManaActivatedAbility, "relic")
        describes("creatures with no abilities", Is.And(listOf(Is.IsCreature, Is.HasNoAbilities)), "bear", "golem")
        describes("a land that could produce colorless mana", Is.CouldProduceColorlessMana, "wastes")
    }

    section("Names and combinations") {
        describes("named bear", Is.NameEquals("bear"), "bear")
        describes("of the chosen name", Is.NameEqualsChosen("name"), "oath", knowing = chosen("name" to "oath"))
        describes("of the chosen subtype", Is.HasSubtypeFromVariable("type"), "golem", knowing = chosen("type" to "Golem"))
        describes("of the chosen card type", Is.CardTypeEqualsChosen("type"), "golem", "relic", knowing = chosen("type" to "ARTIFACT"))
        describes("of a listed subtype", Is.HasSubtypeInStoredList("types"), "bear", "golem") {
            copy(pipeline = PipelineState(storedStringLists = mapOf("types" to listOf("Bear", "Golem"))))
        }
        describes("sharing a subtype with each group", Is.HasSubtypeInEachStoredGroup("groups"), "elf", "rite") {
            copy(pipeline = PipelineState(storedSubtypeGroups = mapOf("groups" to listOf(setOf("Elf"), setOf("Elf", "Bear")))))
        }
        describes("sharing a subtype with any group", Is.HasSubtypeInEachStoredGroup("groups", anyGroup = true), "bear", "elf", "rite") {
            copy(pipeline = PipelineState(storedSubtypeGroups = mapOf("groups" to listOf(setOf("Elf"), setOf("Bear")))))
        }
        describes("neither", Is.And(listOf(Is.IsCreature, Is.Not(Is.IsArtifact))), "bear", "elf")
        describes("either", Is.Or(listOf(Is.IsInstant, Is.IsSorcery)), "shock", "rite")
        fact("originally printed in a set") {
            val old = you.holds(creature(1, 1).copy(setCode = "LEA"))
            you.holds(creature(1, 1).copy(setCode = "TST"))
            matching(Is.OriginallyPrintedInSet("lea")) shouldBe setOf(old)
        }
    }

    section("Compared with another object") {
        fact("power and mana value against a referenced creature") {
            val small = you.controls(creature(1, 1, cost = "{1}"))
            val medium = you.controls(creature(2, 2, cost = "{2}"))
            val large = you.controls(creature(3, 3, cost = "{3}"))
            matching(Is.PowerLessThanEntity(EffectTarget.Self), medium) shouldBe setOf(small)
            matching(Is.PowerAtMostEntity(EffectTarget.Self), medium) shouldBe setOf(small, medium)
            matching(Is.PowerGreaterThanEntity(EffectTarget.Self), medium) shouldBe setOf(large)
            matching(Is.ManaValueAtMostEntity(EffectTarget.Self), medium) shouldBe setOf(small, medium)
            matching(Is.SharesManaValueWith(EffectTarget.Self), medium) shouldBe setOf(medium)
        }
        fact("sharing a color, type, creature type or name") {
            val goblin = you.controls(creature(1, 1, cost = "{R}", type = "Creature — Goblin", name = "twin"))
            val twin = opponent.controls(creature(1, 1, cost = "{R}", type = "Creature — Goblin", name = "twin"))
            val elf = you.controls(creature(1, 1, cost = "{G}", type = "Creature — Elf"))
            val vase = you.controls(permanent("Artifact", "{R}"))
            matching(Is.SharesColorWith(EffectTarget.Self), goblin) shouldBe setOf(goblin, twin, vase)
            // Colorless is no color to share (CR 105.2c).
            matching(Is.SharesColorWith(EffectTarget.Self), List(2) { you.controls(artifact()) }.first()) shouldBe emptySet()
            matching(Is.SharesCardTypeWith(EffectTarget.Self, setOf(CardType.CREATURE)), goblin) shouldBe setOf(goblin, twin, elf)
            matching(Is.SharesCreatureTypeWith(EffectTarget.Self), goblin) shouldBe setOf(goblin, twin)
            matching(Is.SharesCreatureTypeWithSource, goblin) shouldBe setOf(goblin, twin)
            matching(Is.SharesCreatureTypeWithTriggeringEntity, knowing = about(elf)) shouldBe setOf(elf)
            matching(Is.SharesNameWith(EffectTarget.Self), goblin) shouldBe setOf(goblin, twin)
            matching(Is.SharesNameWithYourCard(Filter.Creature, excludeSelf = true, zone = Zone.BATTLEFIELD, anyController = false)) shouldBe setOf(twin)
            matching(Is.SharesColorWithPermanentYouControl(Filter.Artifact)) shouldBe setOf(goblin, twin, vase)
        }
        fact("sharing nothing with your permanents") {
            you.controls(creature(1, 1, type = "Creature — Elf"))
            you.controls(land("Basic Land — Island"))
            val elf = you.holds(creature(1, 1, type = "Creature — Elf"))
            val orc = you.holds(creature(1, 1, type = "Creature — Orc"))
            val island = you.holds(land("Basic Land — Island"))
            val swamp = you.holds(land("Basic Land — Swamp"))
            val stranger = matching(Is.DoesNotShareCreatureTypeWithPermanentYouControl(Filter.Creature))
            (orc in stranger) shouldBe true
            (elf in stranger) shouldBe false
            val newLand = matching(Is.DoesNotShareLandTypeWithPermanentYouControl(Filter.Land))
            (swamp in newLand) shouldBe true
            (island in newLand) shouldBe false
        }
        fact("enchant creature matches the exact enchant ability even without a host") {
            val unrestricted = you.holds(aura())
            you.holds(aura(enchants = TargetFilter.CreatureYouControl))
            you.holds(aura(enchants = TargetFilter.Land))
            matching(Is.HasEnchantAbility(Filter.Creature)) shouldBe setOf(unrestricted)
        }
        fact("an Aura that could be attached to it") {
            val bear = you.controls(creature(1, 1))
            val onCreature = you.holds(aura())
            val onLand = you.holds(aura(enchants = TargetFilter.Land))
            val could = matching(Is.CouldAttachTo(EffectTarget.Self), bear)
            (onCreature in could) shouldBe true
            (onLand in could) shouldBe false
        }
        fact("a returning Aura may enchant a shrouded creature but not one protected from it") {
            val redAura = you.hasInGraveyard(aura(cost = "{R}"))
            val shrouded = opponent.controls(creature(2, 2, Keyword.SHROUD))
            you.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.RED)))
            })
            you.controls(land())
            you.hasInGraveyard(creature(2, 2))
            matching(Filter.Any.couldHost(EffectTarget.Self), source = redAura) shouldBe setOf(shrouded)
        }
        fact("sharing a name with any permanent, or a card in your graveyard, itself included") {
            val twin = artifact()
            val theirs = opponent.controls(twin)
            val held = you.holds(twin)
            val odd = you.holds(artifact())
            matching(Filter.Any.sharingNameWithPermanent(), source = held) shouldBe setOf(theirs, held)
            val buried = you.hasInGraveyard(land())
            matching(Filter.Any.sharingNameWithCardInYour(Zone.GRAVEYARD)) shouldBe setOf(buried)
            odd.zone shouldBe Zone.HAND
        }
        fact("a total of power and toughness, or a different number") {
            val (one, other) = you.controls(creature(2, 2)) to you.controls(creature(1, 1))
            matching(Filter.Creature.compareNumericProperty(CardNumericProperty.TOTAL_POWER_AND_TOUGHNESS, ComparisonOperator.LT, DynamicAmounts.fixed(4))) shouldBe setOf(other)
            you.controls(creature(3, 3) {
                staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.ManaValue(ComparisonOperator.NEQ, 2), GroupFilter.source()) }
            }).let { haktos ->
                illegal { you.casts(damageSpell(1, cost = "{1}"), haktos) }
                you.resolves(damageSpell(1, cost = "{2}"), haktos)
                haktos.damage shouldBe 1
            }
            one.onBattlefield shouldBe true
        }
    }
}) 
