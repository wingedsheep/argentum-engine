package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.matchers.shouldBe

/**
 * The moves a player is offered: only those that can be completed right now. That whatever is
 * offered is also accepted, and the other way around, is checked for every move in every test.
 */
class OffersTest : RulesTest({

    val wastes = land("Basic Land — Island")

    fun split(first: String, second: String, keyword: Keyword? = null) = card("Heads // Tails $first $second") {
        layout = CardLayout.SPLIT
        face("Heads") { manaCost = first; typeLine = "Instant"; spell { effect = gainLife(1) } }
        face("Tails") { manaCost = second; typeLine = "Instant"; keyword?.let { keywords(it) }; spell { effect = gainLife(10) } }
    }

    /** Every way [Obj] is offered to [by], as something to cast, play or activate. */
    fun Game.offers(what: Obj, by: Seat = you) = by.legalActions.filter {
        (it is CastSpell && it.cardId == what.id) || (it is ActivateAbility && it.sourceId == what.id) || (it is PlayLand && it.cardId == what.id)
    }

    /** The move that [has] puts within reach isn't offered until [need] is met. */
    fun Section.only(words: String, has: Game.() -> Obj, need: Game.() -> Unit) = fact(words) {
        val thing = has()
        offers(thing) shouldBe emptyList()
        need()
        givePriorityTo(you)
        offers(thing).isNotEmpty() shouldBe true
    }

    fun inPlay(cost: AbilityCost, mana: Boolean = false): Game.() -> Obj = {
        you.controls(artifact { activatedAbility { this.cost = cost; manaAbility = mana; effect = if (mana) Effects.AddMana(Color.RED) else gainLife() } })
    }
    val twoLands: Game.() -> Unit = { repeat(2) { you.controls(wastes) } }

    section("An ability, only once there is") {
        only("the mana for it", inPlay(Costs.Mana("{2}")), twoLands)
        only("the mana for all of it", inPlay(Costs.Composite(Costs.Mana("{2}"), Costs.PayLife(1))), twoLands)
        only("the mana a mana ability costs", inPlay(Costs.Composite(Costs.Mana("{2}"), Costs.Tap), mana = true), twoLands)
        only("something to sacrifice", inPlay(Costs.Sacrifice(Filter.Creature))) { you.controls(creature(1, 1)) }
        only("something to sacrifice, and the mana", { inPlay(Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(Filter.Creature)))().also { you.controls(wastes) } }) { you.controls(creature(1, 1)) }
        only("a target", { you.controls(artifact { activatedAbility { cost = Costs.Free; val it = target(TargetFilter.CreatureInYourGraveyard); effect = Effects.ReturnToHand(it) } }) }) {
            you.hasInGraveyard(creature(1, 1))
        }
        only("your turn, for a card that waits in the graveyard", {
            val card = you.hasInGraveyard(creature(1, 1) { activatedAbility {
                cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = gainLife(); restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
            } })
            advanceToNextTurn(); givePriorityTo(you); card
        }) { advanceToNextTurn() }
        fact("a mana cost to pay: a card without one can't be scavenged") {
            you.controls(enchantment { staticAbility { ability = GrantActivatedAbility(scavengeAbility(), Group(Filter.Creature.ownedByYou()), recipientZone = Zone.GRAVEYARD) } })
            you.controls(creature(1, 1))
            val (free, none) = you.hasInGraveyard(creature(1, 1, cost = "{0}")) to you.hasInGraveyard(creature(1, 1, cost = ""))
            (offers(free).size to offers(none).size) shouldBe (1 to 0)
        }
    }

    section("A spell, only once there is") {
        only("the mana for one of its halves", { you.holds(split("{2}", "{4}")) }, twoLands)
        fact("the mana for that half, not the other") {
            val card = you.holds(split("{2}", "{4}"))
            twoLands()
            offers(card).map { (it as CastSpell).faceIndex } shouldBe listOf(0)
        }
        only("the mana for one of the costs others lend it", {
            for (cost in listOf("{2}", "{W}{U}{B}{R}{G}")) you.controls(static(GrantAlternativeCastingCost(cost)))
            you.holds(creature(1, 1, cost = "{7}"))
        }, twoLands)
        only("something to exile, tap, reveal or return", {
            you.controls(wastes)
            you.holds(sorcery("{1}", text = { additionalCost(Costs.additional.ExileCards(count = 1, filter = Filter.Creature)) }) { effect = gainLife() })
        }) { you.hasInGraveyard(creature(1, 1)) }
        only("a creature its other face can enchant", {
            you.controls(wastes)
            you.hasInGraveyard(CardDefinition.doubleFacedPermanent(creature(1, 1, cost = "{5}") { disturb("{1}") }, aura(cost = "")))
        }) { you.controls(creature(2, 2)) }
    }

    section("From a graveyard, not once the cards there have lost their abilities") {
        fun Section.silenced(name: String, card: CardDefinition, also: Game.() -> Unit = {}) = fact(name) {
            you.controls(wastes)
            also()
            val spell = you.hasInGraveyard(card)
            offers(spell).size shouldBe 1
            opponent.controls(static(LoseAllAbilities.cardsInGraveyards()))
            offers(spell) shouldBe emptyList()
        }
        fun keeping(text: CardBuilder.() -> Unit) = sorcery("{5}", text = text) { effect = gainLife() }
        silenced("flashback", keeping { keywordAbility(KeywordAbility.flashback("{1}")) })
        silenced("harmonize", keeping { keywordAbility(KeywordAbility.harmonize("{1}")) })
        silenced("disturb", CardDefinition.doubleFacedCreature(creature(1, 1, cost = "{5}") { disturb("{1}") }, creature(3, 2, cost = "")))
        silenced("escape", creature(6, 6, cost = "{5}") { keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1))) }) { you.hasInGraveyard(land()) }
        silenced("beam me up", keeping { beamMeUp("{1}") }) { you.controls(creature(1, 1)) }
        silenced("aftermath", split("{5}", "{1}", Keyword.AFTERMATH))
        silenced("\"you may cast this card from your graveyard\"", creature(1, 1, cost = "{1}") { staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD)) } })
    }

    section("In no way at all, unless the spell's own condition is met") {
        val combat: SpellBuilder.() -> Unit = { castOnlyIf(Conditions.YouControl(Filter.Artifact)); effect = gainLife() }
        fun Section.conditional(name: String, zone: Seat.(CardDefinition) -> Obj, text: CardBuilder.() -> Unit = {}, also: Game.() -> Unit = {}) = rule("601.3", name) {
            repeat(6) { you.controls(wastes) }
            also()
            val spell = you.zone(sorcery("{5}", text = text, spell = combat))
            offers(spell) shouldBe emptyList()
            you.controls(artifact())
            offers(spell).isNotEmpty() shouldBe true
        }
        val graveyard: Seat.(CardDefinition) -> Obj = { hasInGraveyard(it) }
        val hand: Seat.(CardDefinition) -> Obj = { holds(it) }
        conditional("from hand", hand)
        conditional("overloaded", hand, { keywordAbility(KeywordAbility.overload("{1}")) })
        conditional("for free", hand) { you.controls(static(MayCastWithoutPayingManaCost())) }
        conditional("flashback", graveyard, { keywordAbility(KeywordAbility.flashback("{1}")) })
        conditional("harmonize", graveyard, { keywordAbility(KeywordAbility.harmonize("{1}")) })
        conditional("by a permission for the graveyard", graveyard) { you.controls(static(MayCastFromGraveyard(Filter.Any))) }
        conditional("beam me up", graveyard, { beamMeUp("{1}") }) { you.controls(creature(1, 1)) }
        conditional("from the top of the library", { hasOnTopOfLibrary(it) }) { you.controls(static(PlayFromTopOfLibrary)) }
        rule("601.3", "from exile") {
            repeat(6) { you.controls(wastes) }
            val (spell, forest) = you.hasInExile(sorcery("{1}", spell = combat)) to you.hasInExile(land())
            listOf(spell, forest).forEach { card -> you.does(card) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } } }
            (offers(spell).size to offers(forest).map { it::class }) shouldBe (0 to listOf(PlayLand::class))
            you.controls(artifact())
            offers(spell).size shouldBe 1
        }
    }
})
