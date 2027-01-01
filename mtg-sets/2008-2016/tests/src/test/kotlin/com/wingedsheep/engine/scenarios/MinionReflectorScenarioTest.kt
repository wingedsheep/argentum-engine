package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.MinionReflector
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Minion Reflector (ALA #211) — {5} Artifact
 *
 * "Whenever a nontoken creature you control enters, you may pay {2}. If you do, create a token
 *  that's a copy of that creature, except it has haste and 'At the beginning of the end step,
 *  sacrifice this permanent.'"
 *
 * Covers the optional {2} (paid and declined), the hasty token and its end-step sacrifice, and —
 * the part that separates it from Flameshadow Conjuring — haste and the sacrifice trigger being
 * copiable values: a Clone copying the token has haste and is sacrificed too (2008-10-01 ruling).
 */
class MinionReflectorScenarioTest : FunSpec({

    val bear = CardDefinition.creature(
        name = "Test Bear",
        manaCost = ManaCost.parse("{1}"),
        subtypes = setOf(Subtype("Bear")),
        power = 2,
        toughness = 2
    )

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(MinionReflector, bear))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = driver.activePlayer!!
        driver.putPermanentOnBattlefield(you, "Minion Reflector")
        driver.putLandOnBattlefield(you, "Mountain")
        driver.putLandOnBattlefield(you, "Mountain")
        return driver
    }

    fun castBear(driver: GameTestDriver, playerId: EntityId): EntityId {
        val cardId = driver.putCardInHand(playerId, "Test Bear")
        driver.giveColorlessMana(playerId, 1)
        driver.castSpell(playerId, cardId)
        driver.bothPass()
        return cardId
    }

    /**
     * Drive the stack empty: answer the Reflector's pay question with [pay], auto-tap the
     * Mountains when paying, keep the default order for simultaneous triggers. Returns whether
     * paying was possible.
     */
    fun drain(driver: GameTestDriver, playerId: EntityId, pay: Boolean = false): Boolean {
        var payable = false
        var guard = 0
        while (guard++ < 40) {
            when (val decision = driver.pendingDecision) {
                is YesNoDecision -> {
                    payable = payable || decision.yesAvailable
                    driver.submitYesNo(playerId, pay)
                }
                is SelectManaSourcesDecision -> driver.submitManaAutoPayOrDecline(playerId, true)
                is OrderTriggersDecision -> driver.submitDecision(
                    decision.playerId,
                    TriggerOrderResponse(decision.id, decision.triggers.indices.toList())
                )
                null -> if (driver.state.stack.isNotEmpty()) driver.bothPass() else break
                else -> error("Unexpected decision: $decision")
            }
        }
        return payable
    }

    fun tokensNamed(driver: GameTestDriver, playerId: EntityId, name: String): List<EntityId> =
        driver.getPermanents(playerId).filter { id ->
            val entity = driver.state.getEntity(id)
            entity?.has<TokenComponent>() == true && entity.get<CardComponent>()?.name == name
        }

    fun nontokensNamed(driver: GameTestDriver, playerId: EntityId, name: String): List<EntityId> =
        driver.getPermanents(playerId).filter { id ->
            val entity = driver.state.getEntity(id)
            entity?.has<TokenComponent>() == false && entity.get<CardComponent>()?.name == name
        }

    test("paying {2} creates a hasty token copy that is sacrificed at the beginning of the end step") {
        val driver = createDriver()
        val you = driver.activePlayer!!

        val bearId = castBear(driver, you)
        drain(driver, you, pay = true) shouldBe true

        val token = tokensNamed(driver, you, "Test Bear").single()
        driver.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
        driver.state.projectedState.getPower(token) shouldBe 2
        driver.state.projectedState.getToughness(token) shouldBe 2
        driver.state.projectedState.hasKeyword(bearId, Keyword.HASTE) shouldBe false
        // The token entering is a token: it doesn't trigger the Reflector again.
        driver.state.stack.shouldBeEmpty()

        driver.passPriorityUntil(Step.END)
        drain(driver, you)
        tokensNamed(driver, you, "Test Bear").shouldBeEmpty()
        nontokensNamed(driver, you, "Test Bear") shouldHaveSize 1
    }

    test("declining the {2} creates no token") {
        val driver = createDriver()
        val you = driver.activePlayer!!

        castBear(driver, you)
        drain(driver, you, pay = false) shouldBe true

        tokensNamed(driver, you, "Test Bear").shouldBeEmpty()
        nontokensNamed(driver, you, "Test Bear") shouldHaveSize 1
    }

    test("a Clone copying the token copies haste and the end-step sacrifice too") {
        val driver = createDriver()
        val you = driver.activePlayer!!

        castBear(driver, you)
        drain(driver, you, pay = true) shouldBe true
        val token = tokensNamed(driver, you, "Test Bear").single()

        // Clone enters as a copy of the token. Its own Reflector trigger can't be paid (both
        // Mountains are tapped), so it can only be refused.
        val clone = driver.putCardInHand(you, "Clone")
        driver.giveMana(you, Color.BLUE, 4)
        driver.castSpell(you, clone)
        driver.bothPass()
        (driver.pendingDecision is SelectCardsDecision) shouldBe true
        driver.submitCardSelection(you, listOf(token))
        drain(driver, you) shouldBe false

        driver.state.getEntity(clone)?.get<CardComponent>()?.name shouldBe "Test Bear"
        driver.state.projectedState.hasKeyword(clone, Keyword.HASTE) shouldBe true

        driver.passPriorityUntil(Step.END)
        drain(driver, you)
        tokensNamed(driver, you, "Test Bear").shouldBeEmpty()
        driver.getPermanents(you).contains(clone) shouldBe false
        driver.getGraveyardCardNames(you).contains("Clone") shouldBe true
        nontokensNamed(driver, you, "Test Bear") shouldHaveSize 1
    }
})
