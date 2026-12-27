package com.wingedsheep.rules.effects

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

/** What a permanent is: its colors, types, power, toughness and abilities, and what changes them. */
class CharacteristicsTest : RulesTest({

    val creatures = Filter.Creature
    val yours = Group.AllCreaturesYouControl
    val permanently = Duration.Permanent

    fun elf(text: CardBuilder.() -> Unit = {}) = creature(1, 2, cost = "{G}", type = "Creature — Elf", text = text)

    section("Colors") {
        rule("105.3", "becoming a color replaces the old ones, unless it's in addition") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.AddColor(Color.RED, it) }
            elf.colors shouldBe setOf("GREEN", "RED")
            you.does(elf) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            elf.colors shouldBe setOf("BLUE")
            advanceToNextTurn()
            elf.colors shouldBe setOf("GREEN", "RED")
        }
        fact("a color of your choice, or everything of yours at once") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.ChooseColorThen(Effects.ChangeColorToChosen(it)) }
            chooseColor(Color.WHITE)
            elf.colors shouldBe setOf("WHITE")
            you.does(Effects.ChangeGroupColor(setOf(Color.BLACK)))
            elf.colors shouldBe setOf("BLACK")
        }
        fact("the color of the mana paid for it") {
            val chameleon = you.controls(creature(1, 1, cost = "{G}") {
                activatedAbility {
                    cost = Costs.Mana("{1}"); manaAbility = true
                    effect = Effects.Composite(listOf(Effects.AddAnyColorMana(), Effects.BecomeChosenManaColor()))
                }
            })
            you.addMana("{1}")
            you.activates(chameleon) { copy(manaColorChoice = Color.RED) }
            chameleon.colors shouldBe setOf("RED")
        }
    }

    section("Types") {
        fact("an additional card type or subtype") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.AddCardType("ARTIFACT", it) }
            elf.types shouldContainAll listOf("CREATURE", "ARTIFACT")
            you.does(elf) { Effects.AddCreatureType("Warrior", it) }
            you.does(elf) { Effects.AddSubtype("Rogue", it) }
            elf.subtypes shouldContainAll listOf("Elf", "Warrior", "Rogue")
        }
        rule("205.1a", "new creature types replace the old ones") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.SetCreatureSubtypes(setOf("Goblin"), it) }
            elf.subtypes shouldBe setOf("Goblin")
            you.does(elf) { Effects.LoseAllCreatureTypes(it) }
            elf.subtypes shouldBe emptySet()
            you.does(Effects.SetGroupCreatureSubtypes(setOf("Rat")))
            elf.subtypes shouldBe setOf("Rat")
        }
        fact("becoming a Frog with a new base power and toughness doesn't keep the target a creature") {
            val statue = you.controls(artifact())
            you.does(statue) { Effects.BecomeCreature(it, 3, 6, duration = Duration.EndOfCombat) }
            you.does(statue) {
                Effects.SetCreatureSubtypes(setOf("Frog"), it, Duration.EndOfTurn) then
                    Effects.SetBasePowerAndToughness(3, 3, it, Duration.EndOfTurn)
            }
            statue.power shouldBe 3
            statue.toughness shouldBe 3
            statue.subtypes shouldBe setOf("Frog")
            advanceTo(Step.POSTCOMBAT_MAIN)
            statue.isCreature shouldBe false
        }
        fact("a creature type of your choice") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.BecomeCreatureType(it) }
            chooseOption("Merfolk")
            elf.subtypes shouldBe setOf("Merfolk")
        }
        rule("305.7", "a land set to a basic type loses its abilities and gains that type's mana") {
            val vault = you.controls(land { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            you.does(vault) { Effects.SetLandType("Island", it) }
            vault.subtypes shouldBe setOf("Island")
            you.legalActions.filterIsInstance<ActivateAbility>().count { it.sourceId == vault.id } shouldBe 1
            you.activates(vault, index = 1)
            you.pool.blue shouldBe 1
        }
        rule("305.7", "a land creature set to a basic type is still a creature, with what other effects gave it") {
            val vault = you.controls(land())
            you.does(vault) {
                Effects.BecomeCreature(it, Amount.Fixed(3), Amount.Fixed(3), keywords = setOf(Keyword.FLYING), creatureTypes = setOf("Elemental"))
            }
            you.does(vault) { Effects.SetLandType("Swamp", it) }
            vault.isCreature shouldBe true
            vault.subtypes shouldBe setOf("Swamp", "Elemental")
            vault.stats shouldBe (3 to 3)
            vault has Keyword.FLYING shouldBe true
        }
        rule("611.2c", "a whole group's new color or land type doesn't reach what enters later") {
            fun bearAndLand() = you.controls(creature(2, 2, cost = "{G}")) to you.controls(land())
            val (bear, land) = bearAndLand()
            you.does(Effects.ChangeGroupColor(setOf(Color.BLACK), Group.AllCreatures) then
                Effects.ForEachInGroup(Group.AllLands) { Effects.SetLandType("Swamp", it) })
            val (lateBear, lateLand) = bearAndLand()
            (bear.colors to land.subtypes) shouldBe (setOf("BLACK") to setOf("Swamp"))
            (lateBear.colors to lateLand.subtypes) shouldBe (setOf("GREEN") to emptySet())
        }
        fact("a land type choice changes the named options, even when encoded as exclusions") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        chooseOption(OptionType.BASIC_LAND_TYPE, excludedOptions = listOf("Swamp", "Mountain", "Forest"))
                    }
                }
            })
            you.does(source) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
            changeWord("Plains", "Forest")
            you.activates(source)
            resolve()
            pending<ChooseOptionDecision>().options.toSet() shouldBe setOf("Forest", "Island")
        }

        fact("a creature type exception follows a text change") {
            val source = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.BecomeCreatureType(EffectTarget.Self, excludedTypes = listOf("Wall"))
                }
            })
            you.does(source) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Wall", "Elf")
            you.activates(source)
            resolve()
            val options = pending<ChooseOptionDecision>().options
            ("Wall" in options) shouldBe true
            ("Elf" in options) shouldBe false
        }

        rule("612.2", "changing a word in the text changes what the text does") {
            val lord = you.controls(creature(1, 1, type = "Creature — Lord") {
                staticAbility { ability = ModifyStats(1, 1, Group(creatures.withSubtype("Elf"))) }
            })
            val elf = you.controls(elf())
            val rat = you.controls(creature(1, 1, type = "Creature — Rat"))
            elf.stats shouldBe (2 to 3)
            you.does(lord) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Elf", "Rat")
            elf.stats shouldBe (1 to 2)
            rat.stats shouldBe (2 to 2)
        }
        rule("612.2", "a color word") {
            val knight = you.controls(creature(1, 1) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            you.does(knight) { Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), it) }
            changeWord("Red", "Blue")
            illegal { you.casts(damageSpell(1, "{U}"), knight) }
            you.casts(damageSpell(0, "{R}"), knight)
        }
        rule("612.2", "or a basic land type") {
            val lord = you.controls(creature(1, 1) { staticAbility { ability = CantBeBlockedIfDefenderControls(Filter.Land.withSubtype("Forest"), landwalk = true) } })
            val wall = opponent.controls(creature(0, 4))
            opponent.controls(land("Basic Land — Island"))
            you.does(lord) { Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), it) }
            changeWord("Forest", "Island")
            attack(lord)
            illegal { block(wall to lord) }
        }
        rule("612.2", "or the creature type an evasion ability names") {
            val stalker = you.controls(creature(1, 1) { staticAbility { ability = CantBeBlockedBy(creatures.withSubtype("Elf")) } })
            val rat = opponent.controls(creature(1, 1, type = "Creature — Rat"))
            you.does(stalker) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Elf", "Rat")
            attack(stalker)
            illegal { block(rat to stalker) }
        }
        rule("612.2", "or the creature type a trigger watches for") {
            val caller = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.you.casts(Filter.Any.withSubtype("Elf")); effect = gainLife() } })
            you.does(caller) { Effects.ChangeCreatureTypeText(it) }
            changeWord("Elf", "Rat")
            you.resolves(creature(1, 1, type = "Creature — Rat"))
            you.life shouldBe 21
        }
        rule("604.3", "a planeswalker that is a creature card everywhere but on the battlefield") {
            val grist = planeswalker(3) { outsideBattlefieldCreature("Insect", 1, 1) }
            val (held, buried) = you.holds(grist) to you.hasInGraveyard(grist)
            val cast = you.casts(grist)
            matching(Filter.Creature.withSubtype("Insect")) shouldBe setOf(held, buried, cast)
            resolve()
            cast.isCreature shouldBe false
            matching(Filter.Creature.withSubtype("Insect")) shouldBe setOf(held, buried)
        }
        rule("205.3d", "no creature type for what isn't a creature, even if it becomes one later") {
            val rock = you.controls(artifact())
            you.does(rock) { Effects.AddCreatureType("Golem", it) }
            rock.subtypes shouldBe emptySet()
        }
    }

    section("Becoming something else") {
        fact("a creature") {
            val rock = you.controls(artifact())
            you.does(rock) { Effects.BecomeCreature(it, 3, 3, setOf(Keyword.FLYING), setOf("Golem")) }
            rock.isCreature shouldBe true
            rock.stats shouldBe (3 to 3)
            (rock has Keyword.FLYING) shouldBe true
            advanceToNextTurn()
            rock.isCreature shouldBe false
        }
        fact("an animated land, which stays a land") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.does(forest) { Effects.AnimateLand(it, 2, 2) }
            forest.types shouldContainAll listOf("LAND", "CREATURE")
            forest.stats shouldBe (2 to 2)
        }
        fact("all of them at once") {
            val rocks = List(2) { you.controls(artifact("{2}")) }
            you.does(Effects.MassAnimate(Filter.Artifact, Amount.Fixed(4), Amount.Fixed(4)))
            rocks.map { it.stats } shouldBe listOf(4 to 4, 4 to 4)
        }
        fact("an artifact and nothing else") {
            val flyer = you.controls(creature(2, 2, Keyword.FLYING, cost = "{U}"))
            you.does(flyer) { Effects.BecomeArtifact(it) }
            flyer.types shouldBe setOf("ARTIFACT")
            flyer.colors shouldBe emptySet()
        }
        fact("an Aura") {
            val bear = you.controls(creature(2, 2))
            val form = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    val host = target(TargetFilter.Creature)
                    effect = Effects.BecomeAura(creatures, host)
                }
            })
            val destroy = you.holds(instant {
                effect = Effects.Destroy(target(TargetFilter.Permanent.enchanted()))
            })
            illegal { you.casts(destroy, bear) }
            you.activates(form, bear)
            resolve()
            form.subtypes shouldContain "Aura"
            you.casts(destroy, bear)
            resolve()
            bear.inGraveyard shouldBe true
            form.inGraveyard shouldBe true
        }
        fact("a permanent stops being enchanted when its only Aura phases out") {
            val bear = you.controls(creature(2, 2))
            val charm = you.resolves(aura(), bear)
            val destroy = instant {
                effect = Effects.Destroy(target(TargetFilter.Permanent.enchanted()))
            }
            you.casts(destroy, bear)
            opponent.does(charm) { Effects.PhaseOut(it) }
            bear.onBattlefield shouldBe true
            illegal { you.casts(destroy, bear) }
        }
        rule("116.2c", "an Aura, until its controller pays to be rid of the effect") {
            val bear = you.controls(creature(2, 2))
            val licid = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val host = target(TargetFilter.Creature)
                    effect = Effects.BecomeAura(creatures, host, endCost = ManaCost.parse("{1}"))
                }
                staticAbility { ability = GrantKeyword(Keyword.HASTE, Group.attachedCreature()) }
            })
            you.activates(licid, bear)
            resolve()
            (licid.isCreature to (bear has Keyword.HASTE)) shouldBe (false to true)
            illegal { opponent.takes("{1}") { IgnoreStaticEffect(it, licid.id, PaymentStrategy.FromPool) } }
            you.takes("{1}") { IgnoreStaticEffect(it, licid.id, PaymentStrategy.FromPool) }
            stackSize shouldBe 0
            (licid.isCreature to (bear has Keyword.HASTE)) shouldBe (true to false)
        }
        rule("707.2", "a copy of a permanent, without its counters or its Auras") {
            val dragon = you.controls(creature(5, 5, Keyword.FLYING, type = "Creature — Dragon")).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val bear = you.controls(creature(2, 2))
            you.does(dragon) { Effects.EachPermanentBecomesCopyOfTarget(it) }
            bear.stats shouldBe (5 to 5)
            (bear has Keyword.FLYING) shouldBe true
            dragon.stats shouldBe (6 to 6)
        }
        fact("legendary, or a creature, without losing its abilities") {
            val rock = you.controls(artifact { keywords(Keyword.INDESTRUCTIBLE) })
            you.does(rock) {
                Effects.BecomeArtifact(target = it, cardTypes = null, subtypes = null, colors = null, loseAllAbilities = false, name = "Vitu-Ghazi", duration = Duration.Permanent)
            }
            (rock.name to (rock has Keyword.INDESTRUCTIBLE)) shouldBe ("Vitu-Ghazi" to true)
            you.does(Effects.MassAnimate(filter = Filter.Artifact.notCreature().youControl(), power = DynamicAmounts.fixed(2), toughness = DynamicAmounts.fixed(2), loseAllAbilities = false))
            (rock.isCreature to (rock has Keyword.INDESTRUCTIBLE)) shouldBe (true to true)
        }
        rule("702.73a", "a creature with every creature type, for as long as it is one") {
            val vault = you.controls(land())
            you.does(vault) { Effects.BecomeCreature(it, 2, 2, keywords = setOf(Keyword.CHANGELING)) }
            (vault.stats to vault.subtypes.containsAll(setOf("Elf", "Merfolk"))) shouldBe ((2 to 2) to true)
            advanceToNextTurn()
            vault.subtypes.contains("Elf") shouldBe false
        }
        rule("704.5g", "damage marked on something that is no longer a creature doesn't destroy it") {
            val totem = you.controls(artifact())
            you.does(totem) { Effects.BecomeCreature(it, 2, 2, addTypes = setOf("CREATURE")) }
            opponent.does(totem) { Effects.DealDamage(1, it) }
            totem.onBattlefield shouldBe true
        }
        fact("an artifact and nothing more, or one with an ability of its own") {
            val angel = opponent.controls(creature(4, 4, Keyword.FLYING))
            you.does(angel) { Effects.BecomeArtifact(it, grantedStaticAbilities = listOf(ModifyStats(1, 1, Group(Filter.Creature.youControl())))) }
            (angel.isCreature to (angel has Keyword.FLYING)) shouldBe (false to false)
            opponent.controls(creature(1, 1)).stats shouldBe (2 to 2)
        }
        rule("613.7", "an ability gained before it loses all of them is lost too, one gained after isn't") {
            val bear = you.controls(creature(2, 2))
            fun gains(life: Int) = you.does(bear) { Effects.GrantTriggeredAbility(TriggeredAbility.create(trigger = Triggers.self.dies(), effect = gainLife(life)), it, Duration.Permanent) }
            gains(1)
            you.does(bear) { Effects.RemoveAllAbilities(it, Duration.Permanent) }
            gains(3)
            you.does(bear) { Effects.Destroy(it) }
            you.life shouldBe 23
        }
        rule("604.2", "a creature that strips its own abilities no longer strengthens others") {
            val captain = you.controls(creature(2, 2) {
                staticAbility { ability = ModifyStats(1, 1, Group(Filter.Creature.youControl(), excludeSelf = true)) }
                activatedAbility { cost = Costs.Free; effect = Effects.RemoveAllAbilities(EffectTarget.Self) }
            })
            val bear = you.controls(creature(2, 2))
            bear.stats shouldBe (3 to 3)
            you.activates(captain)
            resolve()
            bear.stats shouldBe (2 to 2)
        }
        rule("613.1f", "an artifact with a static ability of its own, given by what made it one") {
            val (hero, bear) = List(2) { you.controls(creature(2, 2)) }
            you.does(hero) { Effects.BecomeArtifact(it, grantedStaticAbilities = listOf(ModifyStats(1, 1, Group(Filter.Creature.youControl())))) }
            (hero.isCreature to bear.stats) shouldBe (false to (3 to 3))
        }
    }

    section("Power and toughness") {
        rule("613.4b", "base values are set before +X/+X is added") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.ModifyStats(1, 1, it) }
            you.does(bear) { Effects.SetBasePowerAndToughness(0, 4, it) }
            bear.stats shouldBe (1 to 5)
        }
        rule("613.4b", "base power or toughness alone") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.SetBasePower(it, Amount.Fixed(5)) }
            you.does(bear) { Effects.SetBaseToughness(it, Amount.Fixed(7)) }
            bear.stats shouldBe (5 to 7)
        }
        rule("613.4d", "switching applies after everything else, even later changes") {
            val elf = you.controls(elf())
            you.does(elf) { Effects.SwitchPowerToughness(it) }
            elf.stats shouldBe (2 to 1)
            you.does(elf) { Effects.ModifyStats(0, 3, it) }
            elf.stats shouldBe (5 to 1)
        }
        rule("701.12g", "exchanging a life total with a creature's power") {
            val giant = you.controls(creature(7, 7) {
                activatedAbility { cost = Costs.Free; effect = Effects.ExchangeLifeAndStat() }
            })
            you.activates(giant)
            resolve()
            you.life shouldBe 7
            giant.power shouldBe 20
        }
        rule("608.2h", "+1/+0 for each other attacking creature, a teammate's too, counted once as it resolves", players = 4, format = Format.TwoHeadedGiant()) {
            val attackers = Filter.Creature.attacking()
            val run = spell(Effects.ForEachInGroup(
                Group(attackers.youControl()),
                Effects.ModifyStats(DynamicAmounts.battlefield(Player.Each, attackers).count() - 1, Amount.Fixed(0), EffectTarget.IterationEntity)
            ))
            val (one, two, home) = List(3) { you.controls(creature(1, 1)) }
            val ally = seats[1].controls(creature(1, 1))
            attack(one, two, ally, defender = seats[2])
            you.resolves(run)
            listOf(one, two, home, ally).map { it.power } shouldBe listOf(3, 3, 1, 1)
            for (gone in listOf(two, ally)) you.does(gone) { Effects.Destroy(it) }
            one.power shouldBe 3
            you.resolves(run)
            one.power shouldBe 3
        }
        rule("107.3f", "+X/+0 for an {X} paid as the ability resolves, to the creature targeted before that") {
            fun devil() = creature(2, 1) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.MayPayX(then = Effects.ModifyStats(DynamicAmounts.xValue(), Amount.Fixed(0), creature))
                }
            }
            val bear = you.controls(creature(2, 2))
            you.addMana("{3}")
            you.casts(devil())
            resolveTop()
            chooseTargets(bear)
            resolve()
            yes()
            chooseNumber(2)
            (bear.stats to you.floatingMana) shouldBe ((4 to 2) to 1)
            you.casts(devil())
            resolveTop()
            chooseTargets(bear)
            opponent.does(bear) { Effects.Destroy(it) }
            (decision to you.floatingMana) shouldBe (null to 1)
        }
        fact("as big as something keeps being, this turn") {
            val marvel = you.controls(creature(1, 1))
            val rocks = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, Filter.Artifact)
            you.does(marvel) { Effects.SetBasePower(it, rocks, Duration.EndOfTurn, reevaluateContinuously = true) }
            marvel.power shouldBe 0
            repeat(2) { you.controls(artifact()) }
            marvel.power shouldBe 2
            advanceToNextTurn()
            marvel.power shouldBe 1
        }
    }

    section("Abilities") {
        rule("613.1f", "it loses what it has, but not what it gains later") {
            val flyer = you.controls(creature(2, 2, Keyword.FLYING))
            you.does(flyer) { Effects.RemoveAllAbilities(it) }
            (flyer has Keyword.FLYING) shouldBe false
            you.does(flyer) { Effects.GrantKeyword(Keyword.TRAMPLE, it) }
            (flyer has Keyword.TRAMPLE) shouldBe true
        }
        fact("it gains an activated, triggered, static or replacement ability") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Tap; effect = gainLife(1) }, it) }
            you.activates(bear)
            resolve()
            you.life shouldBe 21
            you.does(bear) { Effects.GrantStaticAbility(ModifyStats(3, 0, Group.source()), it) }
            bear.power shouldBe 5
            you.does(bear) { Effects.GrantReplacementEffect(EntersTapped(), it) }
        }
        fact("so do all your creatures") {
            val bears = List(2) { you.controls(creature(2, 2)) }
            you.resolves(instant { effect = Effects.GrantActivatedAbilityToGroup(grantedActivatedAbility { cost = Costs.Tap; effect = gainLife(1) }) })
            bears.forEach { you.activates(it) }
            resolve()
            you.life shouldBe 22
        }
        fact("it gains all of another creature's activated abilities") {
            val donor = opponent.controls(creature(1, 1) { activatedAbility { cost = Costs.Free; effect = gainLife(3) } })
            val thief = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.PayLife(1)
                    val other = target(TargetFilter.Creature)
                    effect = Effects.GainAllActivatedAbilitiesOf(other)
                }
            })
            you.activates(thief, donor)
            resolve()
            you.activates(thief, index = 1)
            resolve()
            you.life shouldBe 22
        }
        rule("612.5", "exchanging text boxes exchanges the abilities") {
            val flyer = you.controls(creature(1, 1, Keyword.FLYING))
            val bear = you.controls(creature(2, 2))
            you.does(flyer, bear) { a, b -> Effects.ExchangeTextBoxes(a, b) }
            (flyer has Keyword.FLYING) shouldBe false
            (bear has Keyword.FLYING) shouldBe true
            bear.stats shouldBe (2 to 2)
        }
        fact("hexproof or protection from a color of your choice") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(it)) }
            chooseColor(Color.RED)
            illegal { you.casts(damageSpell(1, "{R}"), bear) }
            val other = you.controls(creature(2, 2))
            you.does(other) { Effects.ChooseColorThen(Effects.GrantHexproofFromChosenColor(it)) }
            chooseColor(Color.RED)
            illegal { opponent.casts(damageSpell(1, "{R}"), other) }
            opponent.casts(damageSpell(0, "{B}"), other)
        }
        rule("702.16b", "protection from it for you") {
            you.does(Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(EffectTarget.Controller)))
            chooseColor(Color.RED)
            illegal { opponent.casts(damageSpell(1, "{R}"), you) }
            opponent.casts(damageSpell(1, "{B}"), you)
        }
        fact("protection from a card type of your choice, or from colorless") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.GrantProtectionFromChosenCardType(it) }
            chooseOption("Instant")
            illegal { you.casts(damageSpell(1), bear) }
            val other = you.controls(creature(2, 2))
            you.does(other) { Effects.GrantProtectionFromColorlessOrChosenColor(it) }
            chooseOption("Colorless")
            illegal { you.casts(damageSpell(1), other) }
        }
        fact("the keywords its fellows share") {
            val bear = you.controls(creature(2, 2))
            you.controls(creature(1, 1) { keywordAbility(KeywordAbility.protectionFrom(Color.RED)) })
            you.does(bear) { Effects.GrantKeywordVariantsSharedByGroup(Keyword.PROTECTION, yours, it) }
            illegal { you.casts(damageSpell(1, "{R}"), bear) }
        }
        fact("everything of the enchanted creature's type") {
            val elves = List(2) { you.controls(elf()) }
            val aura = you.resolves(aura {
                activatedAbility { cost = Costs.Free; effect = Effects.GrantToEnchantedCreatureTypeGroup(1, 1) }
            }, elves[0])
            you.activates(aura)
            resolve()
            elves.map { it.stats } shouldBe listOf(2 to 3, 2 to 3)
        }
        rule("611.2b", "an activated or static one, for as long as you control something, and not again after") {
            val rock = you.controls(artifact())
            val spy = you.controls(creature(2, 1) {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Artifact)
                    effect = Effects.GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = gainLife() }, it, Duration.WhileYouControlSource("Spy")) }
            })
            you.activates(spy, rock)
            resolve()
            you.activates(rock)
            resolve()
            you.life shouldBe 21
            opponent.does(spy) { Effects.GainControl(it) }
            illegal { you.activates(rock) }
            you.does(spy) { Effects.GainControl(it) }
            illegal { you.activates(rock) }
        }
    }

    section("More abilities") {
        rule("603.8", "a state trigger, granted for good") {
            val vampire = you.controls(creature(1, 1))
            you.resolves(instant {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantStateTriggeredAbility(
                    StateTriggeredAbility.create(Conditions.YouControl(Filter.Land, negate = true), Effects.Exile(EffectTarget.Self)), creature,
                )
            }, vampire)
            pass()
            pass()
            resolve()
            vampire.zone shouldBe Zone.EXILE
        }
        fact("stronger each time this turn") {
            val cudgels = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    effect = IncrementAbilityResolutionCountEffect then
                        Effects.ModifyStats(DynamicAmounts.abilityResolutionsThisTurn(), Amount.Fixed(0), EffectTarget.Self)
                }
            })
            repeat(2) { you.activates(cudgels); resolve() }
            cudgels.power shouldBe 4
            advanceToNextTurn()
            you.activates(cudgels)
            resolve()
            cudgels.power shouldBe 2
        }
        fact("no longer suspected") {
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.Suspect(it) }
            (bear has Keyword.MENACE) shouldBe true
            you.does(bear) { Effects.NoLongerSuspected(it) }
            (bear has Keyword.MENACE) shouldBe false
        }
        fact("a triggered ability once only, or an ability it gets without gaining it") {
            val musician = you.controls(creature(1, 1))
            val lesson = targeting(TargetFilter.Creature) {
                Effects.GrantTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.you.beginningOf(Step.END); effect = gainLife() }, it, Duration.Permanent, onlyIfAbsent = true)
            }
            repeat(2) { you.resolves(lesson, musician) }
            advanceTo(Step.END)
            resolve()
            you.life shouldBe 21
            advanceTo(Step.PRECOMBAT_MAIN, you)
            val wall = opponent.controls(creature(3, 3))
            you.does(musician) { Effects.GrantStaticAbility(CantBeBlockedBy(creatures.powerAtLeast(3)), it, gainsAbility = false) }
            attack(musician)
            illegal { block(wall to musician) }
        }
        fact("a keyword it keeps perpetually, wherever it goes") {
            val (forever, now) = List(2) { you.controls(creature(1, 1)) }
            you.does(forever) { Effects.GrantKeywordPerpetually(Keyword.FLYING, it) }
            you.does(now) { Effects.GrantKeyword(Keyword.FLYING, it, Duration.Permanent) }
            listOf(forever, now).map { it has Keyword.FLYING } shouldBe listOf(true, true)
            for (bird in listOf(forever, now)) {
                you.does(bird) { Effects.ReturnToHand(it) }
                you.resolves(bird)
            }
            listOf(forever, now).map { it has Keyword.FLYING } shouldBe listOf(true, false)
        }
        fact("a triggered ability, for as long as a counter is on it") {
            val mannequin = you.controls(creature(2, 2)).withCounters(CounterType.CHARGE, 1)
            you.does(mannequin) { Effects.GrantTriggeredAbility(TriggeredAbility.create(trigger = Triggers.self.becomesTarget(), effect = gainLife()), it, Duration.WhileAffectedHasCounter(CounterType.CHARGE)) }
            opponent.does(mannequin) { Effects.Tap(it) }
            you.life shouldBe 21
            you.does(mannequin) { Effects.RemoveCounters(CounterType.CHARGE, 1, it) }
            you.life shouldBe 22
            opponent.does(mannequin) { Effects.Untap(it) }
            you.life shouldBe 22
        }
    }
})
