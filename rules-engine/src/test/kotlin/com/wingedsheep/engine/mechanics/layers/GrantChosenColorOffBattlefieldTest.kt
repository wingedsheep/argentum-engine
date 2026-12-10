package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenColor
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [GrantChosenColor] with an off-battlefield reach — Painter's Servant's "All cards that aren't on
 * the battlefield, spells, and permanents are the chosen color in addition to their other colors".
 *
 * Pins: the chosen color is *added* (a red card in hand is red and blue) on permanents, cards in
 * every zone of either player, and spells on the stack (a blue-spell cast trigger fires for Lightning
 * Bolt, a blue-spell Medallion discounts a red spell); a colorless card becomes only that color; no
 * chosen color adds nothing; and the additive rule folds in layer order with [SetColors]' setting
 * one, so whichever came later wins.
 */
class GrantChosenColorOffBattlefieldTest : FunSpec({

    val painter = card("Test Painter") {
        manaCost = "{2}"
        typeLine = "Artifact"
        staticAbility {
            ability = GrantChosenColor(GroupFilter(GameObjectFilter.Any), offBattlefield = Player.Each)
        }
    }

    val everythingColorless = card("Test Everything Colorless") {
        manaCost = "{6}"
        typeLine = "Artifact"
        staticAbility {
            ability = SetColors(emptySet(), GroupFilter(GameObjectFilter.Any), offBattlefield = Player.Each)
        }
    }

    val blueWatcher = card("Test Blue Watcher") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.BLUE))
            effect = Effects.GainLife(1)
        }
    }

    val blueMedallion = card("Test Blue Medallion") {
        manaCost = "{2}"
        typeLine = "Artifact"
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCast(GameObjectFilter.Any.withColor(Color.BLUE)),
                modification = CostModification.ReduceGeneric(1),
            )
        }
    }

    val redCantrip = card("Test Red Cantrip") {
        manaCost = "{1}{R}"
        typeLine = "Instant"
        spell { effect = Effects.DrawCards(1) }
    }

    val predicates = PredicateEvaluator(cardRegistry = null)

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(painter, everythingColorless, blueWatcher, blueMedallion, redCantrip))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.paintBlue(): EntityId {
        val id = putPermanentOnBattlefield(player1, "Test Painter")
        addComponent(id, CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(Color.BLUE))))
        return id
    }

    fun GameTestDriver.has(id: EntityId, color: Color): Boolean =
        predicates.matches(state, state.projectedState, id, GameObjectFilter.Any.withColor(color), PredicateContext(controllerId = player1))

    test("a permanent of either player gains the chosen color and keeps its own") {
        val driver = newDriver()
        driver.paintBlue()
        val theirs = driver.putCreatureOnBattlefield(driver.player2, "Centaur Courser")

        driver.state.projectedState.getColors(theirs) shouldBe setOf("GREEN", "BLUE")
    }

    test("cards in every zone, of either player, gain the chosen color in addition to their own") {
        val driver = newDriver()
        driver.paintBlue()
        val cards = listOf(
            driver.putCardInHand(driver.player1, "Lightning Bolt"),
            driver.putCardInGraveyard(driver.player1, "Lightning Bolt"),
            driver.putCardOnTopOfLibrary(driver.player1, "Lightning Bolt"),
            driver.putCardInExile(driver.player1, "Lightning Bolt"),
            driver.putCardInHand(driver.player2, "Lightning Bolt"),
        )
        for (id in cards) {
            driver.has(id, Color.BLUE) shouldBe true
            driver.has(id, Color.RED) shouldBe true
            driver.state.projectedState.colorsOf(id) shouldBe setOf("RED", "BLUE")
        }
    }

    test("a colorless card becomes only the chosen color") {
        val driver = newDriver()
        driver.paintBlue()
        val artifact = driver.putCardInHand(driver.player2, "Test Everything Colorless")
        driver.state.projectedState.colorsOf(artifact) shouldBe setOf("BLUE")
    }

    test("a red spell on the stack is also blue: a blue-spell cast trigger fires") {
        val driver = newDriver()
        driver.paintBlue()
        driver.putPermanentOnBattlefield(driver.player1, "Test Blue Watcher")
        val life = driver.getLifeTotal(driver.player1)
        val bolt = driver.putCardInHand(driver.player1, "Lightning Bolt")
        driver.giveMana(driver.player1, Color.RED, 1)

        driver.castSpell(driver.player1, bolt, listOf(driver.player2)).error shouldBe null
        driver.state.spellsCastThisTurnByPlayer[driver.player1]!!.single().colors shouldBe setOf(Color.RED, Color.BLUE)
        driver.bothPass()
        driver.bothPass()

        driver.getLifeTotal(driver.player1) shouldBe life + 1
    }

    test("a blue-spell cost reducer discounts a red spell") {
        val driver = newDriver()
        driver.paintBlue()
        driver.putPermanentOnBattlefield(driver.player1, "Test Blue Medallion")
        val cantrip = driver.putCardInHand(driver.player1, "Test Red Cantrip")
        driver.giveMana(driver.player1, Color.RED, 1)

        driver.castSpell(driver.player1, cantrip).error shouldBe null
    }

    test("without a chosen color nothing is added") {
        val driver = newDriver()
        driver.putPermanentOnBattlefield(driver.player1, "Test Painter")
        val bolt = driver.putCardInHand(driver.player1, "Lightning Bolt")
        driver.state.projectedState.colorsOf(bolt) shouldBe setOf("RED")
    }

    test("a later color-setting effect overrides it; an earlier one is painted over") {
        val later = newDriver()
        later.paintBlue()
        later.putPermanentOnBattlefield(later.player1, "Test Everything Colorless")
        val boltA = later.putCardInHand(later.player2, "Lightning Bolt")
        later.state.projectedState.colorsOf(boltA) shouldBe emptySet()

        val earlier = newDriver()
        earlier.putPermanentOnBattlefield(earlier.player1, "Test Everything Colorless")
        earlier.paintBlue()
        val boltB = earlier.putCardInHand(earlier.player2, "Lightning Bolt")
        earlier.state.projectedState.colorsOf(boltB) shouldBe setOf("BLUE")
    }
})
