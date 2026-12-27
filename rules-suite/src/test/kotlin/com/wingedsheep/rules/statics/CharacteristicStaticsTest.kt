package com.wingedsheep.rules.statics

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Effects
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

/** Static abilities that change what objects are: types, colors, names, abilities, control and protection. */
class CharacteristicStaticsTest : RulesTest({

    val creatures = Filter.Creature
    val yours = Group.AllCreaturesYouControl
    val self = Group.source()
    fun having(ability: StaticAbility, type: String = "Creature — Bear") =
        creature(2, 2, type = type) { staticAbility { this.ability = ability } }

    /** A bear with an Aura that gives it [ability]. */
    fun Game.enchanted(ability: StaticAbility, host: CardDefinition = creature(2, 2, cost = "{G}")): Obj {
        val bear = you.controls(host)
        you.resolves(aura(enchants = TargetFilter.Permanent) { staticAbility { this.ability = ability } }, bear)
        return bear
    }

    section("Color, type and name") {
        rule("201.2a", "additional creature card names include neither legends nor noncreatures") {
            you.holds(creature(3, 3, name = "Fox"))
            you.holds(creature(3, 3, type = "Legendary Creature", name = "Hero"))
            val bear = enchanted(SetName(addNonlegendaryCreatureNames = true), creature(2, 2, name = "Wolf"))
            you.does(Effects.DestroyAll(Filter.Creature.named("Hero")))
            bear.onBattlefield shouldBe true
            you.does(Effects.DestroyAll(Filter.Creature.named("Fox")))
            bear.inGraveyard shouldBe true
            val hero = enchanted(SetName(addNonlegendaryCreatureNames = true),
                creature(4, 4, type = "Legendary Creature", name = "Champion"))
            you.does(Effects.DestroyAll(Filter.Creature.named("Champion")))
            hero.inGraveyard shouldBe true
        }
        rule("201.2a", "a static ability that names one card sees the additional names too") {
            you.holds(creature(3, 3, name = "Fox"))
            you.holds(creature(3, 3, type = "Legendary Creature", name = "Hero"))
            fun boosts(name: String) = having(ModifyStats(1, 1, Group(Filter.Creature.named(name))))
            fun counts(name: String) = having(ConditionalStaticAbility(ModifyStats(1, 1, self), Conditions.YouControl(Filter.Creature.named(name))))
            val (fox, hero) = listOf("Fox", "Hero").map { you.controls(counts(it)) }
            you.controls(boosts("Fox"))
            you.controls(boosts("Hero"))
            val other = you.controls(creature(2, 2, name = "Owl"))
            val bear = enchanted(SetName(addNonlegendaryCreatureNames = true), creature(2, 2, name = "Wolf"))
            bear.power shouldBe 3
            other.power shouldBe 2
            fox.power shouldBe 3
            hero.power shouldBe 2
        }
        fact("a color, a supertype, a subtype, a card type or a name") {
            enchanted(GrantColor(Color.RED)).colors shouldBe setOf("GREEN", "RED")
            enchanted(GrantSupertype("LEGENDARY")).types shouldContain "LEGENDARY"
            enchanted(SetName("Bob")).name shouldBe "Bob"
            you.controls(having(GrantSubtype("Rat"))).subtypes shouldContainAll listOf("Bear", "Rat")
            you.controls(having(GrantCardType("ARTIFACT"))).types shouldContainAll listOf("CREATURE", "ARTIFACT")
        }
        fact("for a whole group") {
            val bear = you.controls(creature(2, 2, cost = "{G}"))
            you.controls(static(SetColors(setOf(Color.BLUE), yours)))
            you.controls(static(GrantAdditionalTypesToGroup(yours, listOf("ARTIFACT"), listOf("Golem"))))
            bear.colors shouldBe setOf("BLUE")
            bear.types shouldContain "ARTIFACT"
            bear.subtypes shouldContainAll listOf("Bear", "Golem")
        }
        rule("702.73a", "every creature type") {
            enchanted(IsAllCreatureTypes()).subtypes shouldContainAll listOf("Elf", "Goblin", "Zombie")
        }
        fact("the creature types of something else") {
            val elf = you.controls(creature(1, 1, type = "Creature — Elf Druid"))
            val mimic = you.controls(equipment { staticAbility { ability = HasCreatureTypesOf(EffectTarget.EquippedCreature, filter = yours) } })
            you.does(mimic, elf) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.controls(creature(1, 1)).subtypes shouldContainAll listOf("Elf", "Druid")
        }
        fact("the color or type chosen as it entered") {
            val bear = you.controls(creature(2, 2))
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = GrantChosenColor(yours) } })
            resolve()
            chooseColor(Color.RED)
            bear.colors shouldContain "RED"
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE)); staticAbility { ability = GrantChosenSubtype(yours) } })
            resolve()
            chooseOption("Goblin")
            bear.subtypes shouldContain "Goblin"
        }
        fact("every color word changed to the chosen color") {
            val knight = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = ChangeAllColorWordsToChosenColor } })
            resolve()
            chooseColor(Color.BLUE)
            you.casts(damageSpell(0, "{R}"), knight)
            resolve()
            illegal { you.casts(damageSpell(0, "{U}"), knight) }
        }
        fact("a chosen creature type can be limited to cards in your graveyard") {
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))
                staticAbility {
                    ability = GrantChosenSubtype(
                        Group(Filter.Creature.currentlyIn(Zone.GRAVEYARD)), includeOwnedCardsOutsideBattlefield = true
                    )
                }
            })
            resolveTop()
            chooseOption("Elf")
            val bear = creature(1, 1, type = "Creature — Bear")
            val buried = you.hasInGraveyard(bear)
            you.controls(bear)
            you.holds(bear)
            opponent.hasInGraveyard(bear)
            matching(Filter.Any.withSubtype("Elf")) shouldBe setOf(buried)
            matching(Filter.Any.withSubtype("Bear")) shouldContain buried
        }
        rule("612.3", "once, in what a permanent gives another") {
            val bear = you.controls(creature(2, 2))
            you.controls(static(GrantProtection(Color.RED, Group(creatures))))
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = ChangeAllColorWordsToChosenColor } })
            resolve()
            chooseColor(Color.BLUE)
            you.resolves(damageSpell(0, "{R}"), bear)
            illegal { you.casts(damageSpell(0, "{U}"), bear) }
        }
        fact("in what spells can't be cast too, until it leaves") {
            opponent.controls(static(PlayersCantCastSpells(Player.EachOpponent, creatures.withColor(Color.RED))))
            val mists = you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = ChangeAllColorWordsToChosenColor } })
            resolve()
            chooseColor(Color.BLUE)
            illegal { you.casts(creature(1, 1, cost = "{U}")) }
            you.resolves(creature(1, 1, cost = "{R}"))
            you.does(mists) { Effects.Destroy(it) }
            illegal { you.casts(creature(1, 1, cost = "{R}")) }
            you.resolves(creature(1, 1, cost = "{U}"))
        }
        fact("the chosen creature type instead of its others, wherever your cards are") {
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))
                staticAbility { ability = GrantChosenSubtype(yours, includeOwnedCardsOutsideBattlefield = true, replacesCreatureTypes = true) }
            })
            resolveTop()
            chooseOption("Elf")
            val (bear, buried) = creature(1, 1, type = "Creature — Bear").let { you.controls(it) to you.hasInGraveyard(it) }
            bear.subtypes shouldBe setOf("Elf")
            matching(Filter.Any.withSubtype("Elf")) shouldContain buried
        }
        rule("105.3", "a new color replaces the old ones, for a land that becomes a creature") {
            val grove = you.controls(land())
            you.does(grove) { Effects.ChangeColor(it, setOf(Color.BLACK), Duration.Permanent) }
            you.does(Effects.Nothing)
            you.controls(static(AnimateLandGroup(filter = Group(Filter.Land.youControl()), power = 1, toughness = 1, colors = setOf(Color.GREEN))))
            (grove.colors to grove.stats) shouldBe (setOf("GREEN") to (1 to 1))
        }
    }

    section("Lands") {
        fun Game.forest() = you.controls(land("Basic Land — Forest"))
        rule("305.7", "set to a basic land type") {
            enchanted(SetEnchantedLandType("Island"), land("Basic Land — Forest")).subtypes shouldBe setOf("Island")
            val forest = forest()
            you.controls(static(SetLandTypesForGroup(Group(Filter.Land.withSubtype("Forest")), setOf("Swamp"))))
            forest.subtypes shouldBe setOf("Swamp")
            you.activates(forest)
            you.pool.black shouldBe 1
        }
        fact("the basic land type chosen as it entered") {
            val forest = forest()
            you.casts(aura(enchants = TargetFilter.Land) {
                replacementEffect(EntersWithChoice(ChoiceType.BASIC_LAND_TYPE))
                staticAbility { ability = SetEnchantedLandTypeFromChosen }
            }, forest)
            resolve()
            chooseOption("Plains")
            forest.subtypes shouldBe setOf("Plains")
        }
        fact("animated") {
            val forest = forest()
            you.controls(static(AnimateLandGroup(Group(Filter.Land), 1, 1, listOf("Elemental"))))
            forest.stats shouldBe (1 to 1)
            forest.types shouldContainAll listOf("LAND", "CREATURE")
        }
    }

    section("Abilities given and taken") {
        rule("613.1f", "all abilities lost, or one keyword") {
            val flyer = enchanted(LoseAllAbilities(), creature(2, 2, Keyword.FLYING, Keyword.TRAMPLE))
            listOf(Keyword.FLYING, Keyword.TRAMPLE).none { flyer has it } shouldBe true
            val other = enchanted(RemoveKeywordStatic(Keyword.FLYING.name), creature(2, 2, Keyword.FLYING, Keyword.TRAMPLE))
            listOf(other has Keyword.FLYING, other has Keyword.TRAMPLE) shouldBe listOf(false, true)
        }
        fact("a static, triggered or replacement ability, or ward") {
            enchanted(GrantStaticAbility(ModifyStats(2, 0, self))).power shouldBe 4
            val bear = you.controls(creature(2, 2))
            you.controls(enchantment {
                staticAbility {
                    ability = GrantTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.self.attacks(); effect = gainLife() }, yours)
                }
            })
            val warded = enchanted(GrantWard(WardCost.Mana("{2}")))
            opponent.resolves(destroySpell, warded)
            warded.onBattlefield shouldBe true
            attack(bear)
            resolve()
            you.life shouldBe 21
        }
        fact("the activated abilities of other permanents, or of cards") {
            opponent.controls(creature(1, 1) { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            val mimic = you.controls(having(GainActivatedAbilitiesOfPermanents(self, creatures)))
            you.activates(mimic)
            resolve()
            you.life shouldBe 21
            opponent.hasInGraveyard(creature(1, 1) { activatedAbility { cost = Costs.Free; effect = gainLife(5) } })
            val necro = you.controls(having(HasAllActivatedAbilitiesOfCards(DonorCards.ALL_GRAVEYARDS, creatures)))
            you.activates(necro)
            resolve()
            you.life shouldBe 26
        }
        fact("the keywords of creature cards in graveyards") {
            you.hasInGraveyard(creature(1, 1, Keyword.FLYING))
            val soulflayer = you.controls(having(GainKeywordsOfCards(listOf(Keyword.FLYING, Keyword.TRAMPLE))))
            listOf(soulflayer has Keyword.FLYING, soulflayer has Keyword.TRAMPLE) shouldBe listOf(true, false)
        }
        fact("several at once") {
            val lord = you.controls(having(CompositeStaticAbility(listOf(ModifyStats(1, 1, self), GrantKeyword(Keyword.FLYING, self)))))
            lord.stats shouldBe (3 to 3)
            (lord has Keyword.FLYING) shouldBe true
        }
        rule("613.4b", "base power and toughness that are counted") {
            you.controls(having(SetBasePowerToughnessDynamicStatic(Amount.Fixed(4), Amount.Fixed(5)))).stats shouldBe (4 to 5)
        }
        rule("611.3a", "+1/+1 for each color the enchanted creature has now, whatever the Aura's own are") {
            val bear = you.controls(creature(2, 2, cost = "{G}{W}"))
            val each = DynamicAmounts.colorCountOf(EffectTarget.EnchantedCreature)
            you.resolves(aura("{R}") { staticAbility { ability = GrantDynamicStats(Group.attachedCreature(), each, each) } }, bear)
            bear.stats shouldBe (4 to 4)
            you.does(bear) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            bear.stats shouldBe (3 to 3)
            you.does(bear) { Effects.ChangeColor(it, emptySet()) }
            bear.stats shouldBe (2 to 2)
        }
        rule("109.5", "\"as long as you ...\" on an Aura is about its controller, not the enchanted creature's") {
            val bear = opponent.controls(creature(2, 2))
            val card = opponent.holds(land())
            you.resolves(aura { staticAbility { condition = Conditions.EmptyHand; ability = ModifyStats(2, 0, Group.attachedCreature()) } }, bear)
            bear.stats shouldBe (4 to 2)
            card.putInto(Zone.LIBRARY)
            you.holds(land())
            bear.stats shouldBe (2 to 2)
        }
        rule("704.5f", "-4/-4 for each card in its controller's hand, whoever that is, until that is too many") {
            val penalty = DynamicAmounts.cardsInYourHand() * -4
            val slag = you.controls(creature(9, 9) { staticAbility { ability = GrantDynamicStats(self, penalty, penalty) } })
            slag.stats shouldBe (9 to 9)
            repeat(2) { you.holds(land()) }
            slag.stats shouldBe (1 to 1)
            opponent.does(slag) { Effects.GainControl(it) }
            slag.stats shouldBe (9 to 9)
            repeat(2) { opponent.holds(land()) }
            slag.stats shouldBe (1 to 1)
            you.does(opponent) { Effects.DrawCards(1, it) }
            slag.inGraveyard shouldBe true
        }
        rule("611.3a", "an activated ability, for only as long as it is enchanted") {
            val archer = you.controls(creature(2, 2) {
                staticAbility {
                    condition = Conditions.SourceMatches(Filter.Any.enchanted())
                    ability = GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }, self)
                }
            })
            illegal { you.activates(archer) }
            val charm = you.resolves(aura(), archer)
            you.activates(archer)
            resolve()
            you.life shouldBe 21
            you.does(charm) { Effects.Destroy(it) }
            illegal { you.activates(archer) }
        }
        rule("113.6b", "a static ability that works from a graveyard") {
            you.hasInGraveyard(having(ZoneScopedStaticAbility(ModifyStats(1, 1, yours), setOf(Zone.GRAVEYARD))))
            you.controls(creature(2, 2)).stats shouldBe (3 to 3)
        }
        rule("208.2a", "power and toughness equal to a number plus something") {
            val mob = you.controls(creature(0, 0) {
                dynamicStats(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count(), powerOffset = 2, toughnessOffset = 1)
            })
            mob.stats shouldBe (2 to 1)
            repeat(2) { you.controls(artifact()) }
            mob.stats shouldBe (4 to 3)
        }
        fact("for the creature chosen as it entered") {
            val (chosen, other) = List(2) { you.controls(creature(1, 1)) }
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD))
                staticAbility { ability = GrantKeyword(Keyword.FLYING, Group(Filter.Creature, scope = Scope.ChosenCreature)) }
            })
            resolveTop()
            choose(chosen)
            ((chosen has Keyword.FLYING) to (other has Keyword.FLYING)) shouldBe (true to false)
        }
        rule("113.12", "\"can't have\" beats a grant that came first, until it is over") {
            val bird = you.controls(creature(1, 1))
            you.does(bird) { Effects.GrantKeyword(Keyword.FLYING, it, Duration.Permanent) }
            val web = opponent.controls(static(RemoveKeywordStatic(Keyword.FLYING, Group(Filter.Creature), cantHaveOrGain = true)))
            (bird has Keyword.FLYING) shouldBe false
            you.does(web) { Effects.Destroy(it) }
            (bird has Keyword.FLYING) shouldBe true
        }
        rule("113.6b", "from the graveyard, while something is true") {
            you.hasInGraveyard(creature(2, 2) { staticAbility {
                activeZones = setOf(Zone.GRAVEYARD)
                condition = Conditions.YouControl(Filter.Land.withSubtype("Mountain"))
                ability = GrantKeyword(Keyword.HASTE, Group(Filter.Creature.youControl()))
            } })
            val bear = you.controls(creature(2, 2))
            (bear has Keyword.HASTE) shouldBe false
            val mountain = you.controls(land("Basic Land — Mountain"))
            (bear has Keyword.HASTE) shouldBe true
            you.does(mountain) { Effects.Destroy(it) }
            (bear has Keyword.HASTE) shouldBe false
        }
        rule("613.1f", "to others of its type that you control, not to itself, other types or theirs") {
            fun soldier() = creature(1, 1, type = "Creature — Soldier")
            val lord = you.controls(creature(2, 2, type = "Creature — Soldier") {
                staticAbility { ability = ModifyStats(0, 1, Group(Filter.Creature.withSubtype("Soldier").youControl(), excludeSelf = true)) }
            })
            listOf(lord, you.controls(soldier()), you.controls(creature(1, 1, type = "Creature — Rat")), opponent.controls(soldier())).map { it.stats.second } shouldBe listOf(2, 2, 1, 1)
        }
        rule("613.7", "an activated ability is lost with all others, unless it is given afterwards") {
            fun Game.ready(first: Boolean): Boolean {
                val bear = you.controls(creature(1, 1))
                val gives = { you.does(bear) { Effects.GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }, it, Duration.Permanent) } }
                val takes = { you.does(bear) { Effects.RemoveAllAbilities(it, Duration.Permanent) } }
                if (first) { gives(); takes() } else { takes(); gives() }
                return you.legalActions.any { it is ActivateAbility && it.sourceId == bear.id }
            }
            (ready(first = true) to ready(first = false)) shouldBe (false to true)
        }
    }

    section("Protection and targeting") {
        fun Game.safeFrom(spell: CardDefinition, target: com.wingedsheep.rules.support.Target, by: Seat = opponent) = illegal { by.casts(spell, target) }
        val red = damageSpell(0, "{R}")
        val plain = damageSpell(0, "{B}")

        rule("702.16b", "protection from a color, a card type or anything else") {
            enchanted(GrantProtection(Color.RED)).let { safeFrom(red, it); opponent.casts(plain, it); resolve() }
            enchanted(GrantProtectionFromCardType(CardType.INSTANT)).let { safeFrom(plain, it) }
            enchanted(GrantProtectionFromToGroup(ProtectionScope.Spells)).let { safeFrom(plain, it) }
        }
        fact("protection from the colors you control, or from a chosen one") {
            enchanted(GrantProtectionFromControlledColors(), creature(2, 2, cost = "{R}")).let { safeFrom(red, it) }
            val bear = you.controls(creature(2, 2))
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = GrantProtectionFromChosenColorToGroup() } })
            resolve()
            chooseColor(Color.BLACK)
            safeFrom(plain, bear)
        }
        rule("702.11d", "hexproof from something") {
            enchanted(GrantHexproofFromToGroup(ProtectionScope.Color(Color.RED))).let { safeFrom(red, it); you.casts(red, it); resolve() }
            you.controls(static(GrantHexproofFromOwnColorsToGroup()))
            safeFrom(red, you.controls(creature(1, 1, cost = "{R}")))
        }
        rule("702.11c", "a player with hexproof, shroud or protection") {
            val shield = you.controls(static(GrantHexproofToController))
            safeFrom(plain, you)
            you.casts(plain, you)
            resolve()
            you.does(shield) { Effects.Destroy(it) }
            val shroud = you.controls(static(GrantShroudToController))
            safeFrom(plain, you, by = you)
            you.does(shroud) { Effects.Destroy(it) }
            you.controls(static(GrantProtectionToController()))
            safeFrom(plain, you)
        }
        fact("not the target of some spells or abilities") {
            fun pinger(type: String = "Creature — Bear") = creature(1, 1, type = type) {
                activatedAbility { cost = Costs.Free; val t = target(Targets.Any); effect = Effects.DealDamage(1, t) }
            }
            val shy = you.controls(having(CantBeTargetedByOpponentAbilities))
            val theirs = opponent.controls(pinger())
            illegal { opponent.activates(theirs, shy) }
            opponent.casts(plain, shy)
            resolve()
            val warded = enchanted(CantBeTargetedBySourceTypeAbilities(CardType.CREATURE))
            illegal { opponent.activates(theirs, warded) }
            val coy = you.controls(having(CantBeTargetedBy(UntargetableBy.SpellsWithSubtype(Subtype("Arcane")))))
            safeFrom(instant(type = "Instant — Arcane") { val t = target(TargetFilter.Creature); effect = Effects.Tap(t) }, coy)
            opponent.casts(plain, coy)
        }
        fact("cards in graveyards can't be targeted") {
            val card = you.hasInGraveyard(land())
            you.controls(static(CardsInZonesCantBeTargeted()))
            illegal { you.does(card) { Effects.ReturnToHand(it) } }
        }
        fact("hexproof or ward switched off") {
            val coy = opponent.controls(creature(2, 2, Keyword.HEXPROOF))
            safeFrom(plain, coy, by = you)
            you.controls(static(SuppressTargetingKeywordForGroup()))
            you.casts(plain, coy)
            resolve()
            val warded = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{9}"))) })
            you.controls(static(SuppressWardForGroup()))
            you.resolves(destroySpell, warded)
            warded.inGraveyard shouldBe true
        }
        rule("702.14c", "landwalk of a chosen type, and landwalk switched off") {
            val walker = you.controls(creature(2, 2, Keyword.FORESTWALK))
            opponent.controls(land("Basic Land — Forest"))
            val blocker = opponent.controls(creature(2, 2))
            val trail = opponent.controls(static(SuppressLandwalkForGroup(setOf(Keyword.FORESTWALK))))
            attack(walker)
            legal { block(blocker to walker) }
            you.does(trail) { Effects.RemoveAllAbilities(it) }
            illegal { block(blocker to walker) }
        }
        rule("612.2", "every landwalk switched off, whatever land type a text change names") {
            val walker = you.controls(creature(2, 2, Keyword.FORESTWALK))
            opponent.controls(land("Basic Land — Forest"))
            val blocker = opponent.controls(creature(2, 2))
            val staff = opponent.controls(static(SuppressLandwalkForGroup(Keyword.LANDWALK)))
            you.does(staff) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
            changeWord("Forest", "Swamp")
            attack(walker)
            block(blocker to walker)
        }
        fact("Auras can't enchant it") {
            val bear = you.controls(having(PreventEnchantment()))
            illegal { you.casts(aura(), bear) }
        }
        rule("702.16b", "protection from the mana value of each artifact you control") {
            you.controls(static(GrantProtectionFromControlledColors(qualities = ProtectionQualities.ARTIFACT_MANA_VALUES, filter = Group(Filter.Artifact.youControl()))))
            val relic = you.controls(artifact("{2}"))
            fun tapSpell(cost: String) = targeting(TargetFilter.Permanent, cost) { Effects.Tap(it) }
            safeFrom(tapSpell("{2}"), relic)
            legal { opponent.casts(tapSpell("{1}"), relic) }
            you.controls(artifact("{1}"))
            safeFrom(tapSpell("{1}"), relic)
        }
    }

    section("Control and prohibitions") {
        fact("you control the enchanted permanent") {
            val bear = opponent.controls(creature(2, 2))
            val leash = you.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, bear)
            bear.controller shouldBe you
            you.does(leash) { Effects.Destroy(it) }
            bear.controller shouldBe opponent
        }
        fact("it can't be sacrificed, turned face up or get counters") {
            val bear = enchanted(CantBeSacrificed())
            you.does(Effects.SacrificeOwn(creatures))
            bear.onBattlefield shouldBe true
            enchanted(CantReceiveCounters()).let { b ->
                you.does(b) { Effects.AddCounters(CounterType.CHARGE, 1, it) }
                b.counters(CounterType.CHARGE) shouldBe 0
            }
        }
        fact("it can't have more than some number of counters") {
            val rock = you.controls(artifact { staticAbility { ability = MaxCounters(CounterType.CHARGE, 2) } })
            you.does(rock) { Effects.AddCounters(CounterType.CHARGE, 5, it) }
            rock.counters(CounterType.CHARGE) shouldBe 2
        }
        rule("704.5j", "the legend rule switched off") {
            you.controls(static(LegendRuleDoesNotApplyTo(creatures)))
            val bob = creature(1, 1, type = "Legendary Creature — Bear")
            repeat(2) { you.resolves(bob) }
            decision shouldBe null
            you.creatures.size shouldBe 2
        }
        fact("a global legend rule exemption extends to opponents") {
            opponent.controls(static(LegendRuleDoesNotApplyTo(creatures, controllerOnly = false)))
            val bear = creature(1, 1, type = "Legendary Creature — Bear")
            repeat(2) { you.resolves(bear) }
            decision shouldBe null
            you.creatures.size shouldBe 2
        }
        fact("a temporary entry prohibition on a player survives its source and expires at cleanup") {
            you.resolves(spell(Effects.GrantStaticAbility(
                CantEnterTheBattlefield(creatures, setOf(Zone.GRAVEYARD)), EffectTarget.Controller,
            )))
            val bear = you.hasInGraveyard(creature(1, 1))
            you.does(bear) { Effects.PutOntoBattlefieldFromGraveyard(it) }
            bear.inGraveyard shouldBe true
            advanceToNextTurn()
            advanceToNextTurn()
            you.does(bear) { Effects.PutOntoBattlefieldFromGraveyard(it) }
            bear.onBattlefield shouldBe true
        }
        fact("cards can't enter the battlefield from graveyards") {
            you.controls(static(CantEnterTheBattlefield(creatures, setOf(Zone.GRAVEYARD))))
            val bear = you.hasInGraveyard(creature(1, 1))
            you.does(bear) { Effects.PutOntoBattlefieldFromGraveyard(it) }
            bear.inGraveyard shouldBe true
            you.resolves(creature(1, 1)).onBattlefield shouldBe true
        }
        rule("702.26c", "permanents can't phase in") {
            val bear = you.controls(creature(1, 1))
            opponent.controls(static(CantPhaseIn))
            you.does(bear) { Effects.PhaseOut(it) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.creatures shouldBe emptyList()
        }
        fact("lands or spells of a kind can't be played, by anyone, while others can") {
            val swamp = Filter.Land.withSubtype("Swamp")
            you.controls(enchantment {
                staticAbility { ability = PlayersCantPlayLands(affected = Player.Each, landFilter = swamp) }
            })
            illegal { you.plays(you.holds(land("Basic Land — Swamp"))) }
            you.plays(you.holds(land("Basic Land — Island")))
        }
    }
})
