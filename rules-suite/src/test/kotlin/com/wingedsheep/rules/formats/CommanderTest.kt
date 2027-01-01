package com.wingedsheep.rules.formats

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
import com.wingedsheep.sdk.core.Format

/** Commander: the command zone, its tax, commander damage, and what refers to "your commander". */
class CommanderTest : RulesTest({

    val chief = creature(7, 7, cost = "{1}{G}", type = "Legendary Creature — Elf", name = "Chief")
    fun Game.commander() = obj(state.getZone(you.id, Zone.COMMAND).single())
    fun Section.commander(cr: String, behaviour: String, body: Game.() -> Unit) = rule(cr, behaviour, format = Format.Commander(), commander = chief, body = body)

    section("The command zone") {
        commander("903.7", "each player starts at 40 life with their commander there") {
            seats.map { it.life } shouldBe listOf(40, 40)
            commander().name shouldBe "Chief"
        }
        commander("903.8", "costs {2} more for each time it was cast from there") {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            opponent.resolves(destroySpell, chief)
            yes()
            chief.zone shouldBe Zone.COMMAND
            illegal { you.casts(chief, paying = "{1}{G}") }
            you.resolves(chief, paying = "{3}{G}")
        }
        rule("601.2f", "its own conditional reduction applies when it is cast from there", format = Format.Commander(),
            commander = creature(8, 8, cost = "{8}{U}{U}", type = "Legendary Creature — Elemental Octopus", name = "Thesis") {
                staticAbility {
                    ability = ModifySpellCost(SpellCostTarget.SelfCast, CostModification.ReduceGeneric(8))
                    condition = Conditions.CardsInGraveyardMatchingAtLeast(8, Filter.InstantOrSorcery)
                }
            }) {
            val thesis = commander()
            repeat(7) { you.hasInGraveyard(instant { effect = gainLife() }) }
            illegal { you.casts(thesis, paying = "{U}{U}") }
            you.hasInGraveyard(instant { effect = gainLife() })
            you.resolves(thesis, paying = "{U}{U}")
            thesis.onBattlefield shouldBe true
        }
        rule("702.51a", "convoke and delve pay for one no mana can be spent on", format = Format.Commander(),
            commander = creature(8, 8, Keyword.CONVOKE, Keyword.DELVE, cost = "{1}{B/G}", type = "Legendary Creature — Avatar") {
                castManaSources = Filter.None
            }) {
            val avatar = commander()
            val green = you.controls(creature(1, 1, cost = "{G}"))
            you.canCast(avatar) shouldBe false
            val buried = you.hasInGraveyard(land())
            you.canCast(avatar) shouldBe true
            you.resolves(avatar, paying = "") {
                copy(alternativePayment = AlternativePaymentChoice(delvedCards = listOf(buried.id), convokedCreatures = mapOf(green.id to ConvokePayment(Color.GREEN))))
            }
            avatar.onBattlefield shouldBe true
        }
        rule("702.51a", "convoke given to spells cast from anywhere other than your hand helps pay for it", format = Format.Commander(),
            commander = creature(2, 2, cost = "{2}", type = "Legendary Creature — Bear")) {
            val helper = you.controls(creature(1, 1))
            you.controls(static(GrantKeywordToOwnSpells(Keyword.CONVOKE, fromZoneOtherThan = Zone.HAND)))
            you.casts(commander(), paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment())))
            }
            helper.isTapped shouldBe true
        }
        rule("118.9", "one with no mana cost is cast for its own alternative cost, plus the tax", format = Format.Commander(),
            commander = creature(3, 3, cost = "", type = "Legendary Creature — Wizard") {
                selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{B/R}"),
                    condition = Conditions.CompareAmounts(DynamicAmounts.cardsDiscardedThisTurn(), ComparisonOperator.GTE, 1))
            }) {
            val wizard = commander()
            you.controls(land("Basic Land — Swamp"))
            you.canCast(wizard) shouldBe false
            you.holds(land())
            you.does(Effects.Discard(1))
            val own = via(AlternativeCostType.SELF_ALTERNATIVE)
            you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == wizard.id }.map { it.alternativeCostType } shouldBe
                listOf(AlternativeCostType.SELF_ALTERNATIVE)
            illegal { you.casts(wizard, paying = "") }
            you.resolves(wizard, paying = "{B}", with = own)
            opponent.resolves(destroySpell, wizard)
            yes()
            illegal { you.casts(wizard, paying = "{B}", with = own) }
            you.resolves(wizard, paying = "{2}{R}", with = own)
            wizard.onBattlefield shouldBe true
        }
        commander("202.3", "its mana value counts wherever it is") {
            you.does(Effects.GainLife(DynamicAmounts.commanderMaxManaValue()))
            you.life shouldBe 42
        }
        commander("903.9a", "or its owner leaves it in the graveyard") {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            opponent.resolves(destroySpell, chief)
            no()
            you.does(gainLife())
            decision shouldBe null // it's asked only once
            chief.inGraveyard shouldBe true
        }
        rule("903.9a", "each player decides for their own commander", format = Format.Commander(), commander = chief) {
            val chiefs = seats.map { obj(state.getZone(it.id, Zone.COMMAND).single()) }
            you.resolves(chiefs[0], paying = "{1}{G}")
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.resolves(chiefs[1], paying = "{1}{G}")
            opponent.does(Effects.DestroyAll(Filter.Creature))
            decision!!.playerId shouldBe opponent.id
            no()
            decision!!.playerId shouldBe you.id
            yes()
            chiefs.map { it.zone } shouldBe listOf(Zone.COMMAND, Zone.GRAVEYARD)
        }
        rule("903.9a", "or it always goes there, in a game that plays it so", format = Format.Commander(alwaysDivertToCommand = true), commander = chief) {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            opponent.resolves(destroySpell, chief)
            (decision to chief.zone) shouldBe (null to Zone.COMMAND)
        }
        commander("903.10a", "21 combat damage from one commander loses the game") {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            repeat(3) {
                opponent.hasLost shouldBe false
                advanceToNextTurn()
                advanceToNextTurn()
                attack(chief)
                block()
                resolveTop()
            }
            (opponent.life to opponent.hasLost) shouldBe (19 to true)
        }
        commander("903.9b", "and its owner may put it there instead of into a hand or library") {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            val bounce = instant { val t = target(TargetFilter.Creature); effect = Effects.ReturnToHand(t) }
            opponent.casts(bounce, chief)
            resolve()
            legal {
                yes()
                chief.zone shouldBe Zone.COMMAND
            }
            no()
            you.resolves(chief, paying = "{1}{G}") // it costs no more from anywhere else
        }
        commander("903.9b", "also when they order it into their library with other cards") {
            val chief = commander()
            you.resolves(chief, paying = "{1}{G}")
            val other = you.controls(creature(1, 1))
            you.does(Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
                toLibraryBottom(gather(CardSource.BattlefieldMatching(Filter.Creature.ownedByYou())), order = CardOrder.OwnerChooses)
            }))
            choose(other, chief)
            legal {
                yes()
                resolve()
                chief.zone shouldBe Zone.COMMAND
                you.library.last() shouldBe other
            }
            no()
            resolve()
            you.library.takeLast(2) shouldBe listOf(other, chief)
        }
    }

    section("Your commander") {
        commander("903.3", "is a commander wherever it is") {
            matching(Filter.Any.commander()) shouldContain commander()
        }
        commander("608.2g", "cast for free as an ability resolves") {
            val chief = commander()
            you.does(Effects.Pipeline {
                run(Effects.CastFromCollectionWithoutPayingCost(chooseSpell(gather(Zone.COMMAND, filter = Filter.Any.commander()))))
            })
            choose(chief)
            resolve()
            chief.onBattlefield shouldBe true
        }
        commander("701.22a", "sharing a creature type with a spell its land's mana paid for") {
            val path = you.controls(land {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddManaOfChoice(ManaColorSet.CommanderIdentity, riders = setOf(ManaSpellRider.ScryOnSharedTypeWithCommander(1)))
                }
            })
            val changeling = creature(1, 1, Keyword.CHANGELING, cost = "{G}", type = "Creature — Shapeshifter")
            for ((spell, scries) in listOf("Orc", "Elf").map { creature(1, 1, cost = "{G}", type = "Creature — $it") }.zip(listOf(false, true)) + (changeling to true)) {
                you.activates(path)
                you.casts(spell, paying = "")
                resolveTop()
                (decision != null) shouldBe scries
                if (scries) choose()
                resolve()
                you.does(path) { Effects.Untap(it) }
            }
        }
        val ninja = creature(4, 4, cost = "{5}", type = "Legendary Creature — Ninja") { commanderNinjutsu("{U}") }
        rule("702.49d", "commander ninjutsu, from the command zone", format = Format.Commander(), commander = ninja) {
            val scout = you.controls(creature(1, 1))
            val yuriko = commander()
            attack(scout)
            block()
            you.activates(yuriko, index = 1, paying = "{U}") { copy(costPayment = costs(returning = listOf(scout))) }
            resolve()
            combatDamage()
            opponent.life shouldBe 36
        }
        commander("903.3", "may be all that some mana can be spent on") {
            you.does(Effects.AddMana(Color.GREEN, 2, ManaRestriction.CommanderSpellsOnly))
            val pretender = you.holds(creature(7, 7, cost = "{1}{G}", type = "Legendary Creature — Elf"))
            fun cast(card: Obj) = you.takes { CastSpell(it, card.id, paymentStrategy = PaymentStrategy.FromPool) }
            illegal { cast(pretender) }
            cast(commander())
            you.floatingMana shouldBe 0
        }
        commander("903.4", "protects from the colors outside its color identity") {
            you.controls(static(GrantProtectionFromControlledColors(qualities = ProtectionQualities.MISSING_COMMANDER_COLORS, filter = Group(Filter.Creature.youControl()))))
            val bear = you.controls(creature(2, 9))
            for (color in "WUBR") illegal { opponent.casts(damageSpell(1, "{$color}"), bear) }
            opponent.resolves(damageSpell(1, "{G}"), bear)
            bear.damage shouldBe 1
        }
        val piper = creature(3, 3, cost = "{5}", type = "Legendary Creature — Shapeshifter") { chooseCommanderColor = true }
        rule("903.4", "is the color chosen for it before the game, wherever it is", format = Format.Commander(), commander = piper) {
            val piper = commander()
            piper.colors.size shouldBe 1
            val color = piper.colors
            count(DynamicAmounts.commanderColorIdentityCount()) shouldBe 1
            you.resolves(piper, paying = "{5}")
            piper.colors shouldBe color
            you.controls(piper.printed).colors shouldBe emptySet()
        }
    }
})
