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
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Descriptions that only mean something next to another object: "of the chosen color", "that convoked it". */
class RelativeFilterTest : RulesTest({

    /**
     * An artifact of yours for which you choose a [type] as it enters, answering with [answer], can
     * exile all creatures matching [filter]: [yes] does, [no] doesn't.
     */
    fun Section.chosen(words: String, type: ChoiceType, filter: Filter, yes: CardDefinition, no: CardDefinition, answer: Game.() -> Unit) =
        rule("607.2d", words) {
            val (matching, other) = you.controls(yes) to you.controls(no)
            val relic = you.casts(artifact {
                replacementEffect(EntersWithChoice(type, cardNamePool = CardNamePool.ANY))
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(filter)) } }
            })
            resolveTop()
            answer()
            you.activates(relic)
            resolve()
            (matching.zone to other.zone) shouldBe (Zone.EXILE to Zone.BATTLEFIELD)
        }

    section("Chosen as it entered") {
        fun kind(type: String) = creature(1, 1, type = "Creature — $type")
        chosen("the chosen color", ChoiceType.COLOR, Filter.Creature.sharingChosenColorWithSource(),
            creature(1, 1, cost = "{G}"), creature(1, 1, cost = "{W}")) { chooseColor(Color.GREEN) }
        chosen("the chosen creature type", ChoiceType.CREATURE_TYPE, Filter.Creature.withChosenSubtype(), kind("Elf"), kind("Orc")) { chooseOption("Elf") }
        chosen("not of the chosen creature type", ChoiceType.CREATURE_TYPE, Filter.Creature.notOfSourceChosenType(), kind("Elf"), kind("Orc")) { chooseOption("Orc") }
        chosen("the chosen name", ChoiceType.CARD_NAME, Filter.Creature.namedFromChosenComponent(),
            creature(1, 1, name = "Chosen Bear"), creature(1, 1)) { chooseOption("Chosen Bear") }
        rule("607.2d", "the chosen permanent") {
            val (chosen, other) = List(2) { opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }) }
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD, permanentFilter = Filter.Artifact))
                staticAbility { ability = PreventActivatedAbilities(Filter.ChosenBySource) }
            })
            resolveTop()
            choose(chosen)
            illegal { opponent.activates(chosen) }
            opponent.activates(other)
        }
        rule("607.2d", "the chosen card type") {
            val key = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.ChooseCardTypeForSource() }
                staticAbility { ability = ModifySpellCost(SpellCostTarget.YouCast(Filter.Any.ofChosenCardTypeComponent()), CostModification.ReduceGeneric(1)) }
            })
            you.activates(key)
            resolve()
            chooseOption("Artifact")
            you.resolves(artifact("{2}"), paying = "{1}")
            illegal { you.casts(creature(1, 1, cost = "{2}"), paying = "{1}") }
        }
    }

    section("Cards exiled with it") {
        /** Spells matching [filter] cost {1} less while a {2} artifact named "Exiled" is exiled with this. */
        fun Section.exiled(words: String, filter: Filter, yes: CardDefinition, no: CardDefinition) = fact(words) {
            you.hasInGraveyard(artifact("{2}"))
            val anvil = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD), linkToSource = true) } }
                staticAbility { ability = ModifySpellCost(SpellCostTarget.YouCast(filter), CostModification.ReduceGeneric(1)) }
            })
            you.activates(anvil)
            resolve()
            you.casts(yes, paying = "{1}")
            resolve()
            illegal { you.casts(no, paying = "{1}") }
        }
        exiled("share a card type", Filter.Any.sharingCardTypeWithLinkedExile(), artifact("{2}"), sorcery("{2}") { effect = gainLife() })
        fact("share a name") {
            val twin = artifact("{2}")
            you.hasInGraveyard(twin)
            val ritual = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD), linkToSource = true) } }
                staticAbility { ability = PlayersCantCastSpells(Player.Each, Filter.Any.sharingNameWithLinkedExile()) }
            })
            you.activates(ritual)
            resolve()
            illegal { you.casts(twin) }
            you.casts(artifact("{2}"))
        }
    }

    section("How it was cast") {
        rule("702.51c", "creatures that convoked it") {
            val (helper, idler) = List(2) { you.controls(creature(1, 1)) }
            you.casts(creature(4, 4, Keyword.CONVOKE, cost = "{1}") {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.ForEachInGroup(Group(Filter.Creature.thatConvokedSource())) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
                }
            }, paying = "") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment())))
            }
            resolve()
            (helper.power to idler.power) shouldBe (2 to 1)
        }

        /** "When this {2}{G} creature enters, exile target creature matching [filter]", paid with {G}{G}{R}. */
        fun Section.archaic(words: String, filter: Filter, reach: Int) = fact(words) {
            val creatures = List(4) { opponent.controls(creature(1, 1, cost = "{${it + 1}}")) }
            you.casts(creature(1, 1, cost = "{2}{G}") {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val prey = target(TargetFilter(filter))
                    effect = Effects.Exile(prey)
                }
            }, paying = "{G}{G}{R}")
            advanceToDecision()
            illegal { chooseTargets(creatures[reach]) }
            chooseTargets(creatures[reach - 1])
            resolve()
            opponent.exile shouldBe listOf(creatures[reach - 1])
        }
        archaic("mana value up to the mana spent on it", Filter.Creature.manaValueAtMostEntityManaSpent(EffectTarget.Self), reach = 3)
        archaic("mana value up to the colors of mana spent on it", Filter.Creature.manaValueAtMostColorsSpent(EffectTarget.Self), reach = 2)

        fact("a mana cost the mana spent could have paid") {
            val (green, white) = listOf("{1}{G}", "{1}{W}").map { you.holds(creature(1, 1, cost = it)) }
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{X}")
                    effect = Effects.Pipeline { discard(gather(Zone.HAND, filter = Filter.Creature.manaCostPayableWithManaSpent())) }
                }
            }), x = 2, paying = "{G}{G}")
            resolve()
            (green.zone to white.zone) shouldBe (Zone.GRAVEYARD to Zone.HAND)
        }
    }

    section("On the stack") {
        val bolt = damageSpell(1)

        /** Puts two objects on the stack and checks that only the first can be the target of "counter target [filter]". */
        fun Section.counterable(words: String, filter: TargetFilter, setup: Game.() -> Pair<Obj, Obj>) = rule("115.1", words) {
            val (yes, no) = setup()
            val counter = targeting(filter) { Effects.CounterAbility() }
            illegal { you.casts(counter, no) }
            you.casts(counter, yes)
        }
        fun Game.top() = obj(state.stack.last())
        fun Game.ability(source: CardDefinition): Obj { opponent.activates(opponent.controls(source)); return top() }
        fun Game.trigger(): Obj {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.casts(); effect = gainLife() } })
            opponent.casts(instant { effect = gainLife() })
            return top()
        }
        val relic = artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }
        val bear = creature(1, 1) { activatedAbility { cost = Costs.Free; effect = gainLife() } }

        counterable("an activated, not a triggered, ability", TargetFilter.ActivatedAbilityOnStack) { ability(relic) to trigger() }
        counterable("an ability from an artifact source", TargetFilter.ActivatedAbilityOnStack.abilitySourceMatches(Filter.Artifact)) { ability(relic) to ability(bear) }
        counterable("an ability of a creature, even one sacrificed for it, but not of a creature card",
            TargetFilter.ActivatedAbilityOnStack.abilitySourceMatches(Filter.Creature.onBattlefield())) {
            val ghoul = opponent.hasInGraveyard(creature(1, 1) { activatedAbility { activateFromZone = Zone.GRAVEYARD; cost = Costs.ExileSelf; effect = gainLife() } })
            ability(creature(1, 1) { activatedAbility { cost = Costs.SacrificeSelf; effect = gainLife() } }) to run { opponent.activates(ghoul); top() }
        }
        rule("113.7a", "power up to the counters its source had when it was sacrificed") {
            val allure = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    val t = target(TargetFilter(Filter.Creature.powerAtMostDynamic(DynamicAmounts.countersOnSelf(CounterType.TREASURE))))
                    effect = Effects.GainControl(t)
                }
            }).withCounters(CounterType.TREASURE, 2)
            val (small, large) = opponent.controls(creature(2, 2)) to opponent.controls(creature(3, 3))
            illegal { you.activates(allure, large) }
            you.activates(allure, small)
            resolve()
            small.controller shouldBe you
        }
        counterable("a loyalty ability", TargetFilter.LoyaltyAbilityOnStack) {
            val hero = you.controls(planeswalker(3) { loyaltyAbility(1) { effect = gainLife() } })
            you.activates(hero)
            top() to ability(relic)
        }
        fact("spells by what they target") {
            fun counter(filter: Filter) = targeting(TargetFilter(filter, zone = Zone.STACK)) { Effects.CounterSpell() }
            val creature = you.controls(creature(1, 1))
            val (atCreature, atYou) = opponent.casts(bolt, creature) to opponent.casts(bolt, you)
            for ((filter, target, other) in listOf(
                Triple(Filter.Any.targetsMatching(Filter.Creature), atCreature, atYou),
                Triple(Filter.Any.targetsPlayer(Player.You), atYou, atCreature),
            )) {
                illegal { you.casts(counter(filter), other) }
                you.casts(counter(filter), target)
                resolveTop()
            }
            stackSize shouldBe 0
        }
        rule("701.8a", "a spell that would destroy a land") {
            val land = you.controls(land())
            val (boil, heal) = opponent.casts(destroySpell, land) to opponent.casts(instant { effect = gainLife() })
            val equinox = targeting(TargetFilter(Filter.Any.wouldDestroy(Filter.Land.youControl()), zone = Zone.STACK)) { Effects.CounterSpell() }
            illegal { you.casts(equinox, heal) }
            you.casts(equinox, boil)
            resolve()
            land.onBattlefield shouldBe true
        }
    }

    section("Colors and names in common") {
        rule("615.1", "a source that shares a color with what it would damage") {
            you.controls(replacing(PreventDamage(
                appliesTo = EventPattern.DamageEvent(Recipient.AnyCreature, Filter.Creature.sharingColorWithRecipient()),
            )))
            val dealers = listOf("{G}", "{R}").map { you.controls(creature(1, 1, cost = it)) }
            val target = opponent.controls(creature(1, 9, cost = "{G}{W}"))
            for (dealer in dealers) you.does(dealer, target) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            target.damage shouldBe 1
        }
        fact("a creature that shares a color with the mana a land made") {
            val forest = you.controls(land("Basic Land — Forest", name = "Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) {
                triggeredAbility {
                    trigger = Triggers.attached.tappedForMana()
                    effect = Effects.GainLife(DynamicAmounts.battlefield(Player.You, Filter.Creature.sharingColorWithTriggeringMana()).count())
                }
            }, forest)
            for (cost in listOf("{G}", "{W}", "{G}{W}")) you.controls(creature(1, 1, cost = cost))
            you.activates(forest)
            resolve()
            you.life shouldBe 22
        }
        fact("a name no Aura on it shares") {
            val bear = you.controls(creature(1, 1))
            val (worn, spare) = List(2) { aura() }
            you.resolves(worn, bear)
            val cards = listOf(worn, spare).map { you.hasInGraveyard(it) }
            you.does(bear) {
                Effects.Pipeline { exile(gather(Zone.GRAVEYARD, filter = Filter.Enchantment.nameNotSharedWithAttachmentOf(it, Filter.Enchantment))) }
            }
            you.exile shouldBe listOf(cards[1])
        }
        rule("709.5", "a name no Room you control has") {
            fun room(left: String, right: String) = card("$left // $right") {
                layout = CardLayout.SPLIT
                face(left) { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face(right) { manaCost = "{1}"; typeLine = "Enchantment — Room" }
            }
            val lobby = room("Lobby", "Vault")
            you.resolves(lobby, paying = "{1}") { copy(faceIndex = 0) }
            val cards = listOf(lobby, room("Kitchen", "Pantry")).map { you.hasInGraveyard(it) }
            you.does(Effects.Pipeline {
                exile(gather(Zone.GRAVEYARD, filter = Filter.Any.withSubtype(Subtype.ROOM).nameNotSharedWithControlledRoom()))
            })
            you.exile shouldBe listOf(cards[1])
        }
    }
})
