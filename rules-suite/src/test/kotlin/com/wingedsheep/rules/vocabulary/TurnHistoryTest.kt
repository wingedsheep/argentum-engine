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

/** "This turn" and "last turn": every tally the game keeps on a player, and that it starts over. */
class TurnHistoryTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)

    /** [event] takes each tally of this turn from zero to what it says, and the next turn starts from zero again. */
    fun Section.tallies(words: String, vararg expected: Pair<TurnTracker, Int>, about: Player = Player.You, players: Int = 2, event: Game.() -> Unit) =
        fact(words, players) {
            fun readings() = expected.map { (tally, _) -> tally to count(Amount.TurnTracking(about, tally)) }
            val zero = expected.map { (tally, _) -> tally to 0 }
            readings() shouldBe zero
            event()
            resolve()
            readings() shouldBe expected.toList()
            advanceToNextTurn()
            readings() shouldBe zero
        }

    section("Life and damage") {
        tallies("life gained and lost", TurnTracker.LIFE_GAINED to 3, TurnTracker.LIFE_LOST to 1, TurnTracker.LIFE_LOST_AMOUNT to 5) {
            you.does(gainLife(3))
            repeat(2) { you.does(Effects.LoseLife(1, EffectTarget.Controller)) }
            opponent.resolves(damageSpell(3), you)
        }
        rule("120.3a", "life lost to damage is what was lost, not what was dealt") {
            you.controls(replacing(ModifyLifeLoss(2)))
            you.does(Effects.LoseLife(1, EffectTarget.Controller))
            opponent.resolves(damageSpell(2), you)
            count(DynamicAmounts.lifeLostThisTurn()) shouldBe 6
            opponent.controls(replacing(LifeLossFloor()))
            attack(you.controls(creature(25, 25)))
            combatDamage()
            count(DynamicAmounts.lifeLostThisTurn(Player.EachOpponent)) shouldBe 20 - opponent.life
            count(DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent)) shouldBe 25
        }
        rule("510.2", "life a player would have lost to all combat damage at once isn't lost when something else happens instead") {
            opponent.controls(replacing(ReplaceLifeReductionToZero(Effects.GainLife(1))))
            opponent.does(Effects.SetLifeTotal(5))
            attack(you.controls(creature(3, 3)), you.controls(creature(4, 4)))
            combatDamage()
            (opponent.life to count(DynamicAmounts.lifeLostThisTurn(Player.EachOpponent))) shouldBe (6 to 15)
        }
        tallies("opponents who lost life", TurnTracker.OPPONENTS_WHO_LOST_LIFE to 1, players = 3) { repeat(2) { you.resolves(damageSpell(1), opponent) } }
        tallies("damage a player was dealt", TurnTracker.DAMAGE_RECEIVED to 5, TurnTracker.NONCOMBAT_DAMAGE_RECEIVED to 3,
            TurnTracker.DAMAGE_RECEIVED_FROM_ARTIFACTS to 2, TurnTracker.DEALT_NONCOMBAT_DAMAGE to 1,
            about = Player.EachOpponent) {
            attack(you.controls(creature(2, 2, type = "Artifact Creature — Golem")))
            combatDamage()
            you.resolves(damageSpell(3), opponent)
        }
        tallies("noncombat damage dealt by red sources you control, and by how many sources", TurnTracker.RED_NONCOMBAT_DAMAGE_DEALT to 3, TurnTracker.DAMAGE_SOURCES to 2) {
            you.resolves(damageSpell(3, cost = "{R}"), opponent)
            you.resolves(damageSpell(1), opponent)
        }
        fact("greatest damage to one opponent includes a departed player, without adding opponents together", players = 3) {
            val greatest = DynamicAmounts.greatestAmongPlayers(DynamicAmounts.damageReceivedThisTurn(), Player.EachOpponent)
            you.resolves(damageSpell(2), opponent)
            you.resolves(damageSpell(1), seats[2])
            count(greatest) shouldBe 2
            opponent.holds(bear)
            opponent.does(Patterns.Hand.discardHand())
            you.resolves(damageSpell(18), opponent)
            count(greatest) shouldBe 20
            count(DynamicAmounts.cardsDiscardedThisTurn(Player.EachOpponent)) shouldBe 1
        }
        fact("damage a player was dealt by this very object") {
            val sources = List(2) { you.controls(creature(it + 1, 2)) }
            attack(*sources.toTypedArray())
            combatDamage()
            sources.map { count(Amount.TurnTracking(Player.EachOpponent, TurnTracker.DAMAGE_RECEIVED_FROM_SOURCE), it) } shouldBe listOf(1, 2)
        }
        tallies("a permanent of theirs was dealt excess damage", TurnTracker.PERMANENT_DEALT_EXCESS_DAMAGE to 1, about = Player.EachOpponent) {
            you.resolves(damageSpell(3), opponent.controls(bear))
        }
        fact("last turn: life lost, and noncombat damage") {
            you.resolves(damageSpell(1), opponent)
            val lastTurn = listOf(TurnTracker.LIFE_LOST_LAST_TURN, TurnTracker.DEALT_NONCOMBAT_DAMAGE_LAST_TURN)
            fun readings() = lastTurn.map { count(Amount.TurnTracking(Player.EachOpponent, it)) }
            readings() shouldBe listOf(0, 0)
            advanceToNextTurn()
            readings() shouldBe listOf(1, 1)
            advanceToNextTurn()
            readings() shouldBe listOf(0, 0)
        }
        fact("combat damage since your last turn") {
            fun hitSinceMyTurn() = count(Amount.TurnTracking(Player.You, TurnTracker.DEALT_COMBAT_DAMAGE_SINCE_YOUR_LAST_TURN))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(opponent.controls(bear))
            combatDamage()
            hitSinceMyTurn() shouldBe 1
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            hitSinceMyTurn() shouldBe 1
            advanceToNextTurn()
            hitSinceMyTurn() shouldBe 0
        }
    }

    section("Combat") {
        tallies("players and creatures that attacked", TurnTracker.PLAYER_ATTACKED to 1, TurnTracker.OPPONENTS_ATTACKED to 2, players = 3) {
            attackEach(you.controls(bear) to opponent, you.controls(bear) to thirdPlayer)
        }
        fact("creatures that attacked this combat") {
            attack(you.controls(bear), you.controls(bear))
            count(DynamicAmounts.creaturesAttackedThisCombat()) shouldBe 2
            combatDamage()
            count(DynamicAmounts.creaturesAttackedThisCombat()) shouldBe 0
        }
        tallies("creatures that dealt combat damage to a player, gone or not", TurnTracker.CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER to 2) {
            val (hits, dies) = List(2) { you.controls(bear) }
            val blocked = you.controls(bear)
            attack(hits, dies, blocked)
            block(opponent.controls(creature(0, 9)) to blocked)
            combatDamage()
            you.does(dies) { Effects.Destroy(it) }
        }
    }

    section("Permanents coming and going") {
        tallies("entering", TurnTracker.LANDS_PLAYED to 1, TurnTracker.LANDS_ENTERED_UNDER_CONTROL to 1, TurnTracker.NONLAND_PERMANENTS_ENTERED to 3,
            TurnTracker.CREATURES_ENTERED_UNDER_CONTROL to 2, TurnTracker.NONTOKEN_CREATURES_ENTERED_UNDER_CONTROL to 1, TurnTracker.TOKENS_CREATED to 1) {
            val land = you.holds(land())
            you.takes { PlayLand(it, land.id) }
            you.resolves(bear)
            you.resolves(artifact())
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
        }
        tallies("dying", TurnTracker.CREATURES_DIED to 2, TurnTracker.NONTOKEN_CREATURES_DIED to 1, TurnTracker.ARTIFACTS_DIED to 1,
            TurnTracker.PERMANENTS_PUT_INTO_GRAVEYARD_FROM_BATTLEFIELD to 3, TurnTracker.CREATURES_LEFT_BATTLEFIELD to 2) {
            you.controls(bear)
            you.controls(artifact())
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
            you.does(Effects.DestroyAll(anything))
        }
        tallies("going back to a hand", TurnTracker.PERMANENTS_PUT_INTO_HAND_FROM_BATTLEFIELD to 1, TurnTracker.CREATURES_LEFT_BATTLEFIELD to 1) {
            you.does(you.controls(bear)) { Effects.ReturnToHand(it) }
        }
        tallies("creatures of your opponents exiled", TurnTracker.OPPONENT_CREATURES_EXILED to 1) {
            you.does(opponent.controls(bear)) { Effects.Exile(it) }
        }
        tallies("creatures of your opponents exiled, by what they were on the battlefield", TurnTracker.OPPONENT_CREATURES_EXILED to 1) {
            val lands = List(2) { opponent.controls(land()) }
            you.does(lands[0]) { Effects.BecomeCreature(it, 2, 2) }
            for (land in lands) you.does(land) { Effects.Exile(it) }
        }
        tallies("lands tapped for mana", TurnTracker.LANDS_TAPPED_FOR_MANA to 1) {
            you.activates(you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }))
        }
        tallies("counters put on creatures", TurnTracker.COUNTERS_PUT_ON_CREATURE to 1, TurnTracker.PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES to 3) {
            you.does(you.controls(bear)) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, it) }
        }
    }

    section("Cards") {
        fact("draws from the previous turn stay separate from new draws, including off-turn draws") {
            you.does(Effects.DrawCards(2))
            count(DynamicAmounts.cardsDrawnLastTurn()) shouldBe 0
            advanceToNextTurn()
            count(DynamicAmounts.cardsDrawnLastTurn()) shouldBe 2
            you.does(Effects.DrawCards(1))
            count(DynamicAmounts.cardsDrawnLastTurn()) shouldBe 2
            advanceToNextTurn()
            count(DynamicAmounts.cardsDrawnLastTurn()) shouldBe 1
        }
        tallies("drawn, discarded and binned", TurnTracker.CARDS_DRAWN to 2, TurnTracker.CARDS_DISCARDED to 1, TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_HAND to 1,
            TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY to 2, TurnTracker.CREATURE_CARDS_PUT_INTO_GRAVEYARD to 1, TurnTracker.DESCENDED to 3) {
            you.does(Effects.DrawCards(2))
            val card = you.holds(bear)
            you.does(Effects.Discard(1, EffectTarget.Controller)); choose(card); resolve()
            you.does(Patterns.Library.mill(2))
        }
        fact("a death is excluded from nonbattlefield arrivals, but the spell and the milled cards count") {
            val creature = you.controls(bear)
            opponent.does(creature) { Effects.Destroy(it) }
            you.does(Patterns.Library.mill(2))
            count(DynamicAmounts.cardsPutIntoGraveyardThisTurn()) shouldBe 4
            count(DynamicAmounts.cardsPutIntoGraveyardNotFromBattlefieldThisTurn()) shouldBe 3
        }
        tallies("every card put into a graveyard, spells too", TurnTracker.CARDS_PUT_INTO_GRAVEYARD to 1) { you.does(Effects.Nothing) }
        tallies("a countered spell and what countered it, but no token", TurnTracker.CARDS_PUT_INTO_GRAVEYARD to 2, TurnTracker.DESCENDED to 0) {
            you.casts(counterSpell, you.casts(spell(gainLife())))
            resolve()
            opponent.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"), controller = EffectTarget.PlayerRef(Player.EachOpponent)))
            you.tokens.size shouldBe 1
            opponent.does(you.tokens.single()) { Effects.Destroy(it) }
        }
        fact("a Food you sacrificed, for a cost or not") {
            val food = you.controls(permanent("Artifact — Food"))
            holds(Conditions.SacrificedFoodThisTurn) shouldBe false
            you.does(Effects.Pipeline { sacrifice(gather(Filter.Any.withSubtype("Food"))) })
            food.inGraveyard shouldBe true
            holds(Conditions.SacrificedFoodThisTurn) shouldBe true
        }
        tallies("leaving a graveyard, for exile", TurnTracker.CARDS_LEFT_GRAVEYARD to 1, TurnTracker.CARDS_PUT_INTO_EXILE to 1) {
            you.does(you.hasInGraveyard(bear)) { Effects.Exile(it) }
        }
        tallies("whether you scried or surveiled", TurnTracker.SCRIED_OR_SURVEILED to 1, TurnTracker.SURVEILED to 1) {
            you.does(Effects.Scry(1)); choose(); resolve()
            you.does(Effects.Surveil(1)); choose()
        }
        fact("as the turn began: cards in hand and untapped lands") {
            you.controls(land())
            val tallies = listOf(TurnTracker.CARDS_IN_HAND_AT_TURN_START, TurnTracker.UNTAPPED_LANDS_AT_TURN_START)
            advanceToNextTurn()
            val hand = you.hand.size
            you.does(Effects.DrawCards(1))
            you.controls(land())
            tallies.map { count(Amount.TurnTracking(Player.You, it)) } shouldBe listOf(hand, 1)
        }
        tallies("creature cards leaving a graveyard", TurnTracker.CREATURE_CARDS_LEFT_GRAVEYARD to 1, TurnTracker.CARDS_LEFT_GRAVEYARD to 2) {
            listOf(bear, land()).forEach { card -> you.does(you.hasInGraveyard(card)) { Effects.Exile(it) } }
        }
    }

    section("Odds and ends") {
        tallies("loyalty abilities activated", TurnTracker.LOYALTY_ABILITIES_ACTIVATED to 1) {
            you.activates(you.controls(planeswalker(2) { loyaltyAbility(1) { effect = Effects.Nothing } }))
        }
        tallies("dilemmas faced", TurnTracker.DILEMMAS_FACED to 1) {
            you.casts(instant { modal { mode("Gain 1 life", gainLife()); mode("Draw a card", Effects.DrawCards(1)) } }) { copy(chosenModes = listOf(0)) }
        }
        tallies("{E} paid", TurnTracker.ENERGY_PAID_OR_LOST to 2) {
            you.does(Effects.GetEnergy(3))
            you.does(Effects.PayExactCounters(CounterType.ENERGY, 2))
        }
        tallies("kinds of bending", TurnTracker.DISTINCT_BENDS to 2) {
            listOf(BendType.AIR, BendType.WATER, BendType.AIR).forEach { you.does(Effects.EmitBend(it)) }
        }
        fact("each player's own last turn: spells cast, nontoken permanents put") {
            you.resolves(bear)
            fun readings() = listOf(TurnTracker.SPELLS_CAST_DURING_THEIR_LAST_TURN, TurnTracker.NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN)
                .map { count(Amount.TurnTracking(Player.You, it)) }
            readings() shouldBe listOf(0, 0)
            advanceToNextTurn()
            readings() shouldBe listOf(1, 1)
        }
        tallies("abilities activated in a graveyard, not on the battlefield", TurnTracker.GRAVEYARD_ABILITIES_ACTIVATED to 1) {
            you.activates(you.hasInGraveyard(creature(1, 1) { activatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = Effects.Nothing } }))
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.Nothing } }))
        }
    }
})
