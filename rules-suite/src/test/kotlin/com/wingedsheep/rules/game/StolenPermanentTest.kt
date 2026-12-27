package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import io.kotest.matchers.*

/**
 * "You" on a permanent is the player who controls it now (CR 109.5), not the one it entered under. Each way a permanent
 * serves its controller is tried by a player who stole it: it must work for them, and no longer for the player who lost it.
 */
class StolenPermanentTest : RulesTest({

    val creatures = Filter.Creature
    val bear = creature(2, 2)
    fun Game.steals(card: CardDefinition): Obj =
        opponent.controls(card).also { stolen -> you.does(stolen) { Effects.GainControl(it) } }

    section("What its controller may do") {
        /** A permission or discount, and a move only it makes possible. */
        fun may(words: String, ability: StaticAbility, move: Game.() -> Unit) = rule("109.5", words) {
            val source = opponent.controls(static(ability))
            illegal { move() }
            you.does(source) { Effects.GainControl(it) }
            legal { move() }
            opponent.does(source) { Effects.GainControl(it) }
            illegal { move() }
        }
        may("play anything from the top of the library", PlayFromTopOfLibrary) { you.casts(you.hasOnTopOfLibrary(bear)) }
        may("play a land from there", PlayLandsAndCastFilteredFromTopOfLibrary(creatures)) { you.plays(you.hasOnTopOfLibrary(land())) }
        may("cast a creature from there", PlayLandsAndCastFilteredFromTopOfLibrary(creatures)) { you.casts(you.hasOnTopOfLibrary(bear)) }
        may("cast spells of a type from there", CastSpellTypesFromTopOfLibrary(creatures)) { you.casts(you.hasOnTopOfLibrary(bear)) }
        may("cast them without paying", PlayFromTopWithAlternativeCost(withoutPayingManaCost = true)) {
            you.casts(you.hasOnTopOfLibrary(creature(2, 2, cost = "{2}")), paying = "")
        }
        may("plot the top card", PlotFromTopOfLibrary()) {
            val top = you.hasOnTopOfLibrary(creature(2, 2, cost = "{2}"))
            you.takes("{2}") { PlotCard(it, top.id, PaymentStrategy.FromPool) }
        }
        may("equip for less", ReduceEquipCost(1)) {
            you.activates(you.controls(equipment("{3}")), you.controls(bear), paying = "{2}")
        }
    }

    section("What it does for its controller") {
        rule("109.5", "gives the creatures that player puts onto the battlefield a counter") {
            val yours = EventPattern.ZoneChangeEvent(filter = creatures.youControl(), to = Zone.BATTLEFIELD)
            steals(replacing(EntersWithCounters(count = 1, appliesTo = yours)))
            (you.resolves(bear).counters() to opponent.resolves(creature(2, 2, Keyword.FLASH)).counters()) shouldBe (1 to 0)
        }
        rule("109.5", "changes what happens when that player's creature explores") {
            steals(replacing(ModifyKeywordAction(gainLife(), EventPattern.ExploredEvent(filter = creatures.youControl()))))
            you.hasOnTopOfLibrary(land())
            you.does(you.controls(bear)) { Effects.Explore(it) }
            you.life shouldBe 21
        }
        rule("109.5", "keeps that player's abilities from being countered") {
            steals(static(GrantCantBeCountered(Filter.Any.youControl(), includesAbilities = true)))
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
            opponent.resolves(targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack) { Effects.CounterAbility() }, obj(state.stack.last()))
            you.life shouldBe 21
        }
    }

    section("As part of a cost") {
        rule("702.51a", "is tapped for convoke by the player who controls it") {
            val helper = steals(bear)
            you.casts(creature(1, 1, Keyword.CONVOKE, cost = "{1}"), paying = "") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment())))
            }
            helper.isTapped shouldBe true
        }
        rule("701.21a", "is sacrificed by that player when an unpaid cost says so") {
            val stolen = steals(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.PayOrSuffer(Costs.pay.PayLife(1), SacrificeSelfEffect) }
            })
            you.activates(stolen)
            resolve()
            no()
            stolen.inGraveyard shouldBe true
        }
        rule("702.180a", "is tapped to harmonize") {
            val helper = steals(creature(3, 3))
            val song = you.hasInGraveyard(sorcery("{5}", text = { keywordAbility(KeywordAbility.harmonize("{4}")) }) { effect = gainLife() })
            you.casts(song, paying = "{1}") {
                copy(
                    useAlternativeCost = true, alternativeCostType = AlternativeCostType.HARMONIZE,
                    alternativePayment = AlternativePaymentChoice(harmonizeCreature = helper.id),
                )
            }
            helper.isTapped shouldBe true
        }
        rule("701.67a", "is tapped to waterbend") {
            val helper = steals(bear)
            val leaper = you.controls(artifact { activatedAbility { cost = Costs.Mana("{2}"); hasWaterbend = true; effect = gainLife() } })
            you.activates(leaper, paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = setOf(helper.id)))
            }
            helper.isTapped shouldBe true
        }
        rule("602.2", "is returned to its owner's hand to pay for its own ability") {
            val boomerang = steals(artifact { activatedAbility { cost = Costs.ReturnSelfToHand; effect = gainLife() } })
            you.activates(boomerang)
            resolve()
            (you.life to opponent.hand.contains(boomerang)) shouldBe (21 to true)
        }
        rule("709.5e", "has its doors unlocked by that player alone") {
            val room = you.resolves(card("Den // Vault") {
                layout = CardLayout.SPLIT
                face("Den") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Vault") { manaCost = "{3}"; typeLine = "Enchantment — Room" }
            }, paying = "{1}") { copy(faceIndex = 0) }
            fun Seat.unlocks() = takes("{3}") { UnlockRoomDoor(it, room.id, RoomFaceId("Vault"), PaymentStrategy.FromPool) }
            legal { you.unlocks() }
            opponent.does(room) { Effects.GainControl(it) }
            illegal { you.unlocks() }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.unlocks()
        }
    }

    section("With an ability that sacrifices it") {
        rule("702.147a", "decayed, is sacrificed by the player who attacked with it") {
            val zombie = steals(creature(2, 2, Keyword.HASTE) { decayed() })
            attack(zombie)
            combatDamage()
            (opponent.life to zombie.inGraveyard) shouldBe (18 to true)
        }
    }
})
