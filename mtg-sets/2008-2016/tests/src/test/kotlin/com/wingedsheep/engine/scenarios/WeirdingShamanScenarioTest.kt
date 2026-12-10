package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.WeirdingShaman
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Weirding Shaman (MOR #84) — {3}{B}, Sacrifice a Goblin: Create two 1/1 black Goblin Rogue
 * creature tokens.
 *
 * "A Goblin" includes the Shaman itself: it can pay with itself, and it gets two tokens back.
 */
class WeirdingShamanScenarioTest : FunSpec({

    val abilityId = WeirdingShaman.activatedAbilities.first().id

    test("sacrificing itself creates two 1/1 black Goblin Rogue tokens") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(WeirdingShaman)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)

        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(4) { driver.putLandOnBattlefield(me, "Swamp") }
        val shaman = driver.putCreatureOnBattlefield(me, "Weirding Shaman")

        driver.submit(
            ActivateAbility(
                playerId = me,
                sourceId = shaman,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(shaman)),
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()

        withClue("the Shaman paid the cost with itself") {
            driver.findPermanent(me, "Weirding Shaman") shouldBe null
        }
        val tokens = driver.getPermanents(me).filter { driver.state.getEntity(it)?.has<TokenComponent>() == true }
        withClue("two tokens were created") { tokens.size shouldBe 2 }
        tokens.forEach { token ->
            val card = driver.state.getEntity(token)!!.get<CardComponent>()!!
            withClue("each token is a 1/1 black Goblin Rogue") {
                driver.state.projectedState.getPower(token) shouldBe 1
                driver.state.projectedState.getToughness(token) shouldBe 1
                card.colors shouldBe setOf(Color.BLACK)
                card.typeLine.subtypes.map { it.value }.toSet() shouldBe setOf("Goblin", "Rogue")
            }
        }
    }
})
