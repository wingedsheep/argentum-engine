package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.KeywordGrantReach
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD] — "Creature cards you own that aren't on the
 * battlefield have flash" (Teferi, Mage of Zhalfir).
 *
 * The cards have the keyword (CR 702.8a), so a filter for flash sees it on a card in any zone and on
 * a spell; it follows the owner; it reaches only the filter's cards and no permanent; and it is
 * judged on the face being cast. It ends with its source or its source's abilities, and a graveyard
 * card loses it to a newer "Cards in graveyards lose all abilities".
 */
class OffBattlefieldKeywordGrantTest : FunSpec({

    val mage = card("Test Flash Mage") {
        manaCost = "{2}{U}"
        typeLine = "Creature — Wizard"
        power = 1
        toughness = 1
        staticAbility {
            ability = GrantKeyword(
                Keyword.FLASH, GroupFilter(GameObjectFilter.Creature), KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD
            )
        }
    }
    val flashWatcher = card("Test Flash Watcher") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.casts(GameObjectFilter.Any.withKeyword(Keyword.FLASH))
            effect = Effects.GainLife(1)
        }
    }
    val flashDiscount = card("Test Flash Discount") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCast(GameObjectFilter.Any.withKeyword(Keyword.FLASH)),
                modification = CostModification.ReduceGeneric(1),
            )
        }
    }
    val flashLibrary = card("Test Flash Library") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        staticAbility { ability = CastSpellTypesFromTopOfLibrary(GameObjectFilter.Any.withKeyword(Keyword.FLASH)) }
    }
    val mute = card("Test Mute") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        staticAbility { ability = LoseAllAbilities(GroupFilter(GameObjectFilter.Creature)) }
    }
    val jailer = card("Test Jailer") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        staticAbility { ability = LoseAllAbilities.cardsInGraveyards() }
    }
    val bear = card("Test Bear") {
        manaCost = "{2}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }
    val adventurer = card("Test Mage's Adventurer") {
        manaCost = "{1}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        adventure("Test Mage's Errand") {
            manaCost = "{1}"
            typeLine = "Sorcery — Adventure"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val morph = card("Test Morph") {
        manaCost = "{4}"
        typeLine = "Creature — Beast"
        power = 4
        toughness = 4
        keywordAbility(KeywordAbility.morph("{1}"))
    }
    val dryad = card("Test Dryad Land") {
        typeLine = "Land Creature — Forest Dryad"
        power = 1
        toughness = 1
    }
    val sorcery = card("Test Slow Sorcery") {
        manaCost = "{1}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(1) }
    }

    val predicates = PredicateEvaluator(cardRegistry = null)
    val withFlash = GameObjectFilter.Any.withKeyword(Keyword.FLASH)

    fun newDriver(step: Step = Step.PRECOMBAT_MAIN): GameTestDriver = GameTestDriver().also {
        it.registerCards(
            TestCards.all + listOf(
                mage, flashWatcher, flashDiscount, flashLibrary, mute, jailer, bear, adventurer, morph, sorcery, dryad
            )
        )
        it.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        it.passPriorityUntil(step)
    }

    fun GameTestDriver.hasFlash(id: EntityId): Boolean =
        predicates.matches(state, state.projectedState, id, withFlash, PredicateContext(controllerId = player1))

    /** Whether [cast] is offered, having checked that the engine accepts it exactly when it is. */
    fun GameTestDriver.castable(cast: CastSpell): Boolean {
        val offered = legalActions(cast.playerId).any { legal ->
            val action = legal.action as? CastSpell
            legal.affordable && action != null && action.cardId == cast.cardId &&
                action.faceIndex == cast.faceIndex && action.castFaceDown == cast.castFaceDown
        }
        val before = state
        val accepted = submit(cast.copy(paymentStrategy = PaymentStrategy.FromPool)).outcome == Outcome.Done
        replaceState(before)
        accepted shouldBe offered
        return offered
    }

    test("creature cards you own have flash in every zone but the battlefield; others don't") {
        val d = newDriver()
        val me = d.player1
        val source = d.putPermanentOnBattlefield(me, "Test Flash Mage")

        d.hasFlash(d.putCardInHand(me, "Test Bear")) shouldBe true
        d.hasFlash(d.putCardInGraveyard(me, "Test Bear")) shouldBe true
        d.hasFlash(d.putCardInExile(me, "Test Bear")) shouldBe true
        d.hasFlash(d.putCardOnTopOfLibrary(me, "Test Bear")) shouldBe true
        d.hasFlash(d.putCardInCommandZone(me, "Test Bear")) shouldBe true

        d.hasFlash(d.putCreatureOnBattlefield(me, "Test Bear")) shouldBe false
        d.hasFlash(source) shouldBe false
        d.hasFlash(d.putCardInHand(me, "Test Slow Sorcery")) shouldBe false
        d.hasFlash(d.putCardInHand(d.player2, "Test Bear")) shouldBe false
    }

    test("a creature card can be cast in your end step, a sorcery can't") {
        val d = newDriver(Step.END)
        val creature = d.putCardInHand(d.player1, "Test Bear")
        val slow = d.putCardInHand(d.player1, "Test Slow Sorcery")
        d.giveColorlessMana(d.player1, 2)
        d.castable(CastSpell(d.player1, creature)) shouldBe false

        val source = d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        d.castable(CastSpell(d.player1, creature)) shouldBe true
        d.castable(CastSpell(d.player1, slow)) shouldBe false

        d.moveToGraveyard(source)
        d.castable(CastSpell(d.player1, creature)) shouldBe false
    }

    test("the face being cast decides: a sorcery Adventure gets nothing, a face-down creature does") {
        val d = newDriver(Step.END)
        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        val elf = d.putCardInHand(d.player1, "Test Mage's Adventurer")
        val beast = d.putCardInHand(d.player1, "Test Morph")
        d.giveColorlessMana(d.player1, 3)

        d.castable(CastSpell(d.player1, elf)) shouldBe true
        d.castable(CastSpell(d.player1, elf, faceIndex = 0)) shouldBe false
        d.castable(CastSpell(d.player1, beast, castFaceDown = true)) shouldBe true
    }

    test("a land creature card is played outside your main phase, but only on your turn; a plain land isn't") {
        val d = newDriver(Step.END)
        val dryad = d.putCardInHand(d.player1, "Test Dryad Land")
        val plain = d.putCardInHand(d.player1, "Forest")
        val theirs = d.putCardInHand(d.player2, "Test Dryad Land")
        fun playable(playerId: EntityId, cardId: EntityId): Boolean {
            val offered = d.legalActions(playerId).any { (it.action as? PlayLand)?.cardId == cardId }
            val before = d.state
            (d.submit(PlayLand(playerId, cardId)).outcome == Outcome.Done) shouldBe offered
            d.replaceState(before)
            return offered
        }
        playable(d.player1, dryad) shouldBe false

        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        d.putPermanentOnBattlefield(d.player2, "Test Flash Mage")
        playable(d.player1, dryad) shouldBe true
        playable(d.player1, plain) shouldBe false
        d.passPriority(d.player1)
        playable(d.player2, theirs) shouldBe false
    }

    test("the reach refuses a filter it would only partly read") {
        shouldThrow<IllegalArgumentException> {
            GrantKeyword(Keyword.FLASH, reach = KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD)
        }
        shouldThrow<IllegalArgumentException> {
            GrantKeyword(
                Keyword.FLASH, GroupFilter(GameObjectFilter.Creature.youControl()), KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD
            )
        }
    }

    test("a creature spell you own is a spell with flash; a sorcery isn't") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        d.putPermanentOnBattlefield(d.player1, "Test Flash Watcher")
        val creature = d.putCardInHand(d.player1, "Test Bear")
        d.giveColorlessMana(d.player1, 3)

        d.castSpell(d.player1, creature).outcome shouldBe Outcome.Done
        d.hasFlash(creature) shouldBe true
        d.state.stack.size shouldBe 2
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 21
        d.bothPass()

        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Slow Sorcery")).outcome shouldBe Outcome.Done
        d.state.stack.size shouldBe 1
    }

    test("a copy of a creature spell isn't a card, so it has no flash") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        val creature = d.putCardInHand(d.player1, "Test Bear")
        d.giveColorlessMana(d.player1, 2)
        d.castSpell(d.player1, creature)
        d.hasFlash(creature) shouldBe true

        d.addComponent(creature, CopyOfComponent("Test Bear", "Test Bear"))
        d.hasFlash(creature) shouldBe false
    }

    test("a discount for spells with flash applies to your creature cards only") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Discount")
        val creature = d.putCardInHand(d.player1, "Test Bear")
        val slow = d.putCardInHand(d.player1, "Test Slow Sorcery")
        d.giveColorlessMana(d.player1, 1)
        d.castable(CastSpell(d.player1, creature)) shouldBe false

        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        d.castable(CastSpell(d.player1, creature)) shouldBe true
        d.castable(CastSpell(d.player1, slow)) shouldBe true
    }

    test("a permission to cast spells with flash off your library covers the creature card on top") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Library")
        val creature = d.putCardOnTopOfLibrary(d.player1, "Test Bear")
        d.giveColorlessMana(d.player1, 2)
        d.castable(CastSpell(d.player1, creature)) shouldBe false

        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        d.castable(CastSpell(d.player1, creature)) shouldBe true
    }

    test("the grant ends when its source loses its abilities, whichever came first") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        val creature = d.putCardInHand(d.player1, "Test Bear")
        d.hasFlash(creature) shouldBe true
        d.putPermanentOnBattlefield(d.player2, "Test Mute")
        d.hasFlash(creature) shouldBe false

        val other = newDriver()
        other.putPermanentOnBattlefield(other.player2, "Test Mute")
        other.putPermanentOnBattlefield(other.player1, "Test Flash Mage")
        other.hasFlash(other.putCardInHand(other.player1, "Test Bear")) shouldBe false
    }

    test("a graveyard card loses the flash to a newer graveyard ability loss and keeps it from an older one") {
        val d = newDriver()
        d.putPermanentOnBattlefield(d.player1, "Test Flash Mage")
        val buried = d.putCardInGraveyard(d.player1, "Test Bear")
        val held = d.putCardInHand(d.player1, "Test Bear")
        d.putPermanentOnBattlefield(d.player2, "Test Jailer")
        d.hasFlash(buried) shouldBe false
        d.hasFlash(held) shouldBe true

        val other = newDriver()
        other.putPermanentOnBattlefield(other.player2, "Test Jailer")
        other.putPermanentOnBattlefield(other.player1, "Test Flash Mage")
        other.hasFlash(other.putCardInGraveyard(other.player1, "Test Bear")) shouldBe true
    }

    test("the static's text reads as printed") {
        (mage.script.staticAbilities.single() as GrantKeyword).description.lowercase() shouldBe
            "creature cards you own that aren't on the battlefield have flash"
    }
})
