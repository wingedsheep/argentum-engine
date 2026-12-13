package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.FlashGrant
import com.wingedsheep.engine.state.components.player.FlashGrantsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A flash grant is judged by the face actually cast: an Adventure (CR 715.3a), a split half
 * (CR 709.3a) and each side of a modal double-faced card (CR 712.11c) stand on their own. Every case
 * checks the offer and the cast together, so enumeration and validation can't drift apart.
 */
class CastFaceFlashGrantTest : FunSpec({

    val adventurer = card("Test Adventurer") {
        manaCost = "{G}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        adventure("Test Errand") {
            manaCost = "{G}"
            typeLine = "Sorcery — Adventure"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val student = card("Test Student") {
        manaCost = "{G}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        modalBack("Test Lesson") {
            manaCost = "{G}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val split = card("Test Left // Test Right") {
        layout = CardLayout.SPLIT
        face("Test Left") {
            manaCost = "{G}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
        face("Test Right") {
            manaCost = "{W}"
            typeLine = "Sorcery"
            spell { effect = Effects.GainLife(1) }
        }
    }
    val hero = CardDefinition.modalDoubleFacedPermanent(
        frontFace = card("Test Hero") {
            manaCost = "{G}"
            typeLine = "Creature — Human"
            power = 1
            toughness = 1
        },
        backFace = card("Test Hero's Banner") {
            manaCost = "{G}"
            typeLine = "Artifact"
        },
    )
    val recall = card("Test Recall") {
        manaCost = "{G}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(1) }
        keywordAbility(KeywordAbility.flashback("{G}"))
    }

    val creatures = GameObjectFilter.Creature
    val sorceries = GameObjectFilter.Sorcery

    /** In player 1's end step, holding a lasting flash grant over [filter]. */
    fun driver(filter: GameObjectFilter): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(adventurer, student, split, hero, recall))
        it.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        it.passPriorityUntil(Step.END)
        it.addComponent(it.player1, FlashGrantsComponent(listOf(FlashGrant(filter))))
        it.giveMana(it.player1, Color.GREEN, 1)
        it.giveMana(it.player1, Color.WHITE, 1)
    }

    /** Whether [cast] is offered, having checked that the engine accepts it exactly when it is. */
    fun GameTestDriver.castable(cast: CastSpell): Boolean {
        val offered = legalActions(player1).any { legal ->
            val action = legal.action as? CastSpell
            legal.affordable && action != null && action.cardId == cast.cardId && action.faceIndex == cast.faceIndex &&
                action.alternativeCostType == cast.alternativeCostType
        }
        val before = state
        val accepted = submit(cast.copy(paymentStrategy = PaymentStrategy.FromPool)).outcome == Outcome.Done
        replaceState(before)
        accepted shouldBe offered
        return offered
    }

    fun GameTestDriver.face(card: EntityId, index: Int?) = CastSpell(player1, card, faceIndex = index)

    listOf("Test Adventurer", "Test Student").forEach { name ->
        test("$name: a creature grant covers the creature and not its sorcery face") {
            val d = driver(creatures)
            val card = d.putCardInHand(d.player1, name)
            d.castable(d.face(card, null)) shouldBe true
            d.castable(d.face(card, 0)) shouldBe false
        }

        test("$name: a sorcery grant covers the sorcery face and not the creature") {
            val d = driver(sorceries)
            val card = d.putCardInHand(d.player1, name)
            d.castable(d.face(card, null)) shouldBe false
            d.castable(d.face(card, 0)) shouldBe true
        }
    }

    test("a split card's halves are judged one by one, by color as well") {
        val d = driver(GameObjectFilter.Any.withColor(Color.WHITE))
        val card = d.putCardInHand(d.player1, "Test Left // Test Right")
        d.castable(d.face(card, 0)) shouldBe false
        d.castable(d.face(card, 1)) shouldBe true
    }

    test("a modal card's permanent back is judged as the back") {
        fun GameTestDriver.back(card: EntityId) = CastSpell(
            player1, card, useAlternativeCost = true, alternativeCostType = AlternativeCostType.MODAL_BACK_FACE
        )
        val front = driver(creatures)
        val first = front.putCardInHand(front.player1, "Test Hero")
        front.castable(front.face(first, null)) shouldBe true
        front.castable(front.back(first)) shouldBe false

        val back = driver(GameObjectFilter.Artifact)
        val second = back.putCardInHand(back.player1, "Test Hero")
        back.castable(back.face(second, null)) shouldBe false
        back.castable(back.back(second)) shouldBe true
    }

    test("a one-shot sorcery grant is spent by the Adventure it let through") {
        val d = driver(sorceries)
        d.addComponent(d.player1, FlashGrantsComponent(listOf(FlashGrant(sorceries, nextSpellOnly = true))))
        val card = d.putCardInHand(d.player1, "Test Adventurer")
        d.submitSuccess(d.face(card, 0).copy(paymentStrategy = PaymentStrategy.FromPool))
        d.state.getEntity(d.player1)?.get<FlashGrantsComponent>() shouldBe null
    }

    test("a grant reaches a flashback cast from the graveyard") {
        fun GameTestDriver.flashback(card: EntityId) = CastSpell(
            player1, card, useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK
        )
        val granted = driver(sorceries)
        granted.castable(granted.flashback(granted.putCardInGraveyard(granted.player1, "Test Recall"))) shouldBe true
        val other = driver(creatures)
        other.castable(other.flashback(other.putCardInGraveyard(other.player1, "Test Recall"))) shouldBe false
    }
})
