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

    section("Words changed in an ability") {
        fun of(color: Color) = Filter.Creature.withColor(color)
        fun red() = creature(1, 1, cost = "{R}")
        fun blue() = creature(1, 1, cost = "{U}")
        /** Changes a color word in the text of [of] for the turn. */
        fun Game.recolor(of: Obj, from: String, to: String) {
            you.does(of) { Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), it) }
            changeWord(from, to)
        }
        /** The life you gain as [act] happens and everything resolves. */
        fun Game.gained(act: () -> Unit): Int {
            val before = you.life
            act()
            resolve()
            return you.life - before
        }
        fun lifePer(color: Color) = Effects.GainLife(DynamicAmounts.battlefield(Player.You, of(color)).count())
        fun caster(color: Color) = TriggeredAbility.create(Triggers.you.casts(Filter.Any.withColor(color)), gainLife())
        fun altar(color: Color) = grantedActivatedAbility { cost = Costs.Sacrifice(of(color)); effect = gainLife() }
        fun Game.casting(cost: String) = gained { you.casts(spell(Effects.Nothing, cost)) }
        /** The life sacrificing [fodder] to [source]'s ability gains, 0 if that is illegal. */
        fun Game.sacrificing(source: Obj, fodder: CardDefinition): Int {
            val creature = you.controls(fodder)
            val sacrifice = { you.activates(source) { copy(costPayment = costs(sacrificing = listOf(creature))) } }
            if (runCatching { gained(sacrifice) }.getOrDefault(0) == 1) return 1
            illegal(sacrifice)
            you.does(creature) { Effects.Exile(it) }
            return 0
        }

        rule("612.2", "in its cost, its restriction, its target or its effect") {
            val sage = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Sacrifice(of(Color.RED)); effect = gainLife() }
                activatedAbility {
                    cost = Costs.Free
                    restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(of(Color.RED))))
                    effect = gainLife()
                }
                activatedAbility { cost = Costs.Free; target(TargetFilter(of(Color.RED))); effect = lifePer(Color.RED) }
            })
            val mage = you.controls(blue())
            illegal { you.activates(sage, index = 1) }
            illegal { you.activates(sage, mage, index = 2) }
            recolor(sage, "Red", "Blue")
            gained { you.activates(sage, index = 1) } shouldBe 1
            gained { you.activates(sage, mage, index = 2) } shouldBe 1
            sacrificing(sage, red()) shouldBe 0
            sacrificing(sage, blue()) shouldBe 1
        }
        rule("612.2", "once, even when the new word is one an earlier change replaces") {
            val sage = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Sacrifice(of(Color.GREEN)); effect = gainLife() }
                triggeredAbility { trigger = Triggers.you.casts(Filter.Any.withColor(Color.GREEN)); effect = gainLife() }
            })
            recolor(sage, "Red", "Blue")
            recolor(sage, "Green", "Red")
            listOf("{R}", "{U}", "{G}").map { casting(it) } shouldBe listOf(1, 0, 0)
            sacrificing(sage, blue()) shouldBe 0
            sacrificing(sage, red()) shouldBe 1
        }
        rule("612.2", "in the color or the protection its effect gives, once") {
            val sage = you.controls(creature(1, 1, cost = "{G}") {
                activatedAbility { cost = Costs.Free; effect = Effects.GrantProtectionFromColor(Color.GREEN, EffectTarget.Self) }
                activatedAbility { cost = Costs.Free; effect = Effects.ChangeColor(EffectTarget.Self, setOf(Color.GREEN, Color.WHITE)) }
                activatedAbility { cost = Costs.Free; effect = Effects.ChangeColor(EffectTarget.Self, Color.entries.toSet()) }
            })
            recolor(sage, "Red", "Blue")
            recolor(sage, "Green", "Red")
            for (index in 0..1) { you.activates(sage, index = index); resolve() }
            sage.colors shouldBe setOf("RED", "WHITE")
            illegal { you.casts(damageSpell(0, "{R}"), sage) }
            for (cost in listOf("{G}", "{U}")) { you.casts(damageSpell(0, cost), sage); resolve() }
            you.activates(sage, index = 2)
            resolve()
            sage.colors shouldBe Color.entries.map { it.name }.toSet()
        }
        rule("612.3", "not in a protection a resolved effect gave") {
            val sage = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; effect = Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self) }
            })
            you.activates(sage)
            resolve()
            recolor(sage, "Red", "Blue")
            illegal { you.casts(damageSpell(0, "{R}"), sage) }
            you.casts(damageSpell(0, "{U}"), sage)
        }
        rule("612.2", "in the color of the token it creates, but not the token's mana symbols") {
            val maker = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.CreateToken(1, 1, colors = setOf(Color.RED), creatureTypes = setOf("Elf"), activatedAbilities = listOf(
                        grantedActivatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.RED) }))
                }
            })
            recolor(maker, "Red", "Blue")
            you.activates(maker)
            resolve()
            val token = you.tokens.single()
            token.colors shouldBe setOf("BLUE")
            advanceToNextTurn()
            advanceToNextTurn()
            you.activates(token)
            (you.pool.red to you.pool.blue) shouldBe (1 to 0)
        }
        rule("612.2", "in the color its devotion counts, but not a mana symbol") {
            val oracle = you.controls(creature(1, 1, cost = "{U}{U}") {
                activatedAbility { cost = Costs.Free; effect = Effects.GainLife(DynamicAmounts.devotionTo(Color.RED)) }
                activatedAbility { cost = Costs.Mana("{R}"); effect = gainLife() }
            })
            recolor(oracle, "Red", "Blue")
            gained { you.activates(oracle) } shouldBe 2
            you.addMana("{R}")
            gained { you.activates(oracle, index = 1) } shouldBe 1
        }
        rule("612.2", "in the color of mana it asks was spent, but not when it shows a mana symbol") {
            for ((symbol, life) in listOf(false to 2, true to 1)) {
                val spell = you.casts(instant("{3}") { effect = Effects.GainLife(DynamicAmounts.manaOfColorSpent(Color.RED, fixedColor = symbol)) }, paying = "{R}{U}{U}")
                recolor(spell, "Red", "Blue")
                gained { } shouldBe life
            }
        }
        rule("612.2", "in the color of mana its {X} may be paid with") {
            val drain = you.holds(instant("{X}{G}") { xManaRestriction = setOf(Color.RED); effect = Effects.Nothing })
            you.casts(enchantment { replacementEffect(EntersWithChoice(ChoiceType.COLOR)); staticAbility { ability = ChangeAllColorWordsToChosenColor } })
            resolve()
            chooseColor(Color.BLUE)
            illegal { you.casts(drain, x = 2, paying = "{R}{R}{G}") }
            you.does(Effects.LoseUnspentMana(EffectTarget.Controller))
            you.casts(drain, x = 2, paying = "{U}{U}{G}")
        }
        rule("612.2", "in the chapter of a Saga") {
            val saga = you.resolves(permanent("Enchantment — Saga") {
                sagaChapter(1) { effect = Effects.Nothing }
                sagaChapter(2) { effect = lifePer(Color.RED) }
                sagaChapter(3) { effect = Effects.Nothing }
            })
            recolor(saga, "Red", "Blue")
            you.controls(blue())
            gained { you.does(saga) { Effects.AddCounters(CounterType.LORE, 1, it) } } shouldBe 1
        }
        rule("612.2", "in what a ward cost asks for") {
            val guarded = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(WardCost.Sacrifice(of(Color.RED)))) })
            opponent.does(guarded) { Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), it) }
            changeWord("Red", "Blue")
            val (kept, fodder) = you.controls(red()) to you.controls(blue())
            val bolt = you.casts(damageSpell(0), guarded)
            resolveTop()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(fodder)
            fodder.inGraveyard shouldBe true
            kept.inGraveyard shouldBe false
            bolt.inGraveyard shouldBe false
        }
        for ((how, group) in listOf("an Aura" to false, "every creature" to true)) {
            rule("612.3", "not in a trigger gained from $how: only a change to what grants it counts") {
                val bear = you.controls(creature(2, 9))
                val source = if (group) you.controls(enchantment { staticAbility { ability = GrantTriggeredAbility(caster(Color.BLUE), Group(Filter.Creature)) } })
                    else you.casts(aura { staticAbility { ability = GrantTriggeredAbility(caster(Color.BLUE)) } }, bear).also { resolve() }
                recolor(bear, "Blue", "Red")
                (casting("{U}") to casting("{R}")) shouldBe (1 to 0)
                recolor(source, "Blue", "Red")
                (casting("{U}") to casting("{R}")) shouldBe (0 to 1)
            }
            rule("612.3", "not in an activated ability gained from $how: only a change to what grants it counts") {
                val bear = you.controls(creature(2, 9, cost = "{G}"))
                val green = Group(of(Color.GREEN))
                val source = if (group) you.controls(enchantment { staticAbility { ability = GrantActivatedAbility(altar(Color.BLUE), green) } })
                    else you.casts(aura { staticAbility { ability = GrantActivatedAbility(altar(Color.BLUE)) } }, bear).also { resolve() }
                recolor(bear, "Blue", "Red")
                (sacrificing(bear, blue()) to sacrificing(bear, red())) shouldBe (1 to 0)
                recolor(source, "Blue", "Red")
                (sacrificing(bear, blue()) to sacrificing(bear, red())) shouldBe (0 to 1)
            }
        }
        rule("612.3", "not in one a resolved effect gave, before or after") {
            val bear = you.controls(creature(2, 2))
            recolor(bear, "Blue", "Red")
            you.does(bear) { Effects.GrantTriggeredAbility(caster(Color.BLUE), it) }
            you.does(bear) { Effects.GrantActivatedAbility(altar(Color.BLUE), it) }
            recolor(bear, "Blue", "Green")
            (casting("{U}") to casting("{R}")) shouldBe (1 to 0)
            sacrificing(bear, red()) shouldBe 0
            sacrificing(bear, blue()) shouldBe 1
        }
        rule("612.2", "in the condition of one it has only for as long as something is true") {
            val watcher = you.controls(creature(2, 2) {
                staticAbility {
                    condition = Conditions.YouControl(of(Color.RED))
                    ability = GrantTriggeredAbility(caster(Color.RED), Group.source())
                }
            })
            you.controls(blue())
            casting("{R}") shouldBe 0
            recolor(watcher, "Red", "Blue")
            (casting("{R}") to casting("{U}")) shouldBe (0 to 1)
        }
        rule("603.10a", "as it read when the creature left: its own words, or those of the Aura") {
            fun dies(color: Color) = TriggeredAbility.create(Triggers.self.dies(), lifePer(color))
            fun Game.death(creature: Obj) = gained { you.does(creature) { Effects.Destroy(it) } }
            you.controls(blue())
            val printed = you.controls(creature(2, 2) { triggeredAbility { trigger = Triggers.self.dies(); effect = lifePer(Color.RED) } })
            recolor(printed, "Red", "Blue")
            death(printed) shouldBe 1
            val conditional = you.controls(creature(2, 2) {
                staticAbility { condition = Conditions.YouControl(of(Color.RED)); ability = GrantTriggeredAbility(dies(Color.RED), Group.source()) }
            })
            recolor(conditional, "Red", "Blue")
            death(conditional) shouldBe 1
            for (changed in listOf("the host", "the Aura")) {
                val bear = you.controls(creature(2, 2))
                val aura = you.casts(aura { staticAbility { ability = GrantTriggeredAbility(dies(Color.RED)) } }, bear).also { resolve() }
                recolor(if (changed == "the host") bear else aura, "Red", "Blue")
                death(bear) shouldBe if (changed == "the host") 0 else 1
            }
        }
        rule("612.4", "in a token's own, a mana ability included") {
            you.resolves(instant { effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), activatedAbilities = listOf(
                grantedActivatedAbility { cost = Costs.Sacrifice(of(Color.RED)); manaAbility = true; effect = Effects.AddMana(Color.GREEN) },
                altar(Color.RED))) })
            val token = you.tokens.single()
            recolor(token, "Red", "Blue")
            for (index in 0..1) {
                val (kept, fodder) = you.controls(red()) to you.controls(blue())
                illegal { you.activates(token, index = index) { copy(costPayment = costs(sacrificing = listOf(kept))) } }
                you.activates(token, index = index) { copy(costPayment = costs(sacrificing = listOf(fodder))) }
                resolve()
                fodder.inGraveyard shouldBe true
            }
        }
        rule("612.3", "in one gained from another creature as that creature's text reads") {
            val donor = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Sacrifice(of(Color.RED)); effect = gainLife() } })
            val mimic = you.controls(creature(2, 2) { staticAbility { ability = GainActivatedAbilitiesOfPermanents(Group.source(), Filter.Creature) } })
            recolor(mimic, "Red", "Green")
            sacrificing(mimic, red()) shouldBe 1
            recolor(donor, "Red", "Blue")
            (sacrificing(mimic, red()) to sacrificing(mimic, blue())) shouldBe (0 to 1)
            val thief = you.controls(creature(2, 2))
            you.does(thief, donor) { gainer, from -> Effects.GainAllActivatedAbilitiesOf(from, target = gainer) }
            recolor(thief, "Blue", "Green")
            sacrificing(thief, blue()) shouldBe 1
        }
        rule("707.2", "once, in the ability a copy keeps: a changed word is not copied") {
            val stage = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val model = target(TargetFilter(of(Color.GREEN)))
                    effect = Effects.EachPermanentBecomesCopyOfTarget(model, affected = EffectTarget.Self, retainActivatingAbility = true)
                }
            })
            recolor(stage, "Red", "Blue")
            recolor(stage, "Green", "Red")
            val models = List(2) { you.controls(creature(3 + it, 3, cost = "{R}")) }
            val mage = you.controls(blue())
            for (model in models) {
                illegal { you.activates(stage, mage) }
                you.activates(stage, model)
                resolve()
                stage.stats shouldBe model.stats
            }
        }
        rule("709.5", "in what a Room does when its door is unlocked") {
            val room = you.controls(card("Color Rooms") {
                layout = CardLayout.SPLIT
                face("Hall") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Pit") {
                    manaCost = "{1}"; typeLine = "Enchantment — Room"
                    triggeredAbility { trigger = Triggers.self.doorUnlocked(); effect = lifePer(Color.RED) }
                }
            })
            you.controls(blue())
            recolor(room, "Red", "Blue")
            gained { you.takes(paying = "{1}") { UnlockRoomDoor(it, room.id, com.wingedsheep.engine.state.components.identity.RoomFaceId("Pit"), PaymentStrategy.FromPool) } } shouldBe 1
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
