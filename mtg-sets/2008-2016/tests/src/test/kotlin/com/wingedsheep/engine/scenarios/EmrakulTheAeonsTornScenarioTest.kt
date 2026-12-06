package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.EmrakulTheAeonsTorn
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Emrakul, the Aeons Torn (ROE #4).
 *
 *  - The cast trigger grants its caster an extra turn, resolving before Emrakul itself.
 *  - Protection from spells that are one or more colors: Lightning Bolt can't target it, but a
 *    red creature's activated ability still can.
 */
class EmrakulTheAeonsTornScenarioTest : FunSpec({

    val name = "Emrakul, the Aeons Torn"

    val redPinger = card("Test Red Pinger") {
        manaCost = "{R}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{1}")
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(EmrakulTheAeonsTorn)
        driver.registerCard(redPinger)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.pendingExtraTurns(playerId: EntityId): Int =
        state.getEntity(playerId)?.get<ExtraTurnsComponent>()?.pending?.size ?: 0

    test("casting it takes an extra turn before Emrakul resolves") {
        val driver = createDriver()
        val caster = driver.activePlayer!!
        val emrakul = driver.putCardInHand(caster, name)
        driver.giveMana(caster, Color.GREEN, 15)
        driver.submit(
            CastSpell(playerId = caster, cardId = emrakul, paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null

        driver.bothPass() // the cast trigger
        driver.pendingExtraTurns(caster) shouldBe 1
        driver.findPermanent(caster, name) shouldBe null

        driver.bothPass() // Emrakul
        driver.findPermanent(caster, name) shouldNotBe null
    }

    test("a colored spell can't target it, but a colored creature's ability can") {
        val driver = createDriver()
        val caster = driver.activePlayer!!
        val opponent = driver.getOpponent(caster)
        val emrakul = driver.putCreatureOnBattlefield(caster, name)
        val bear = driver.putCreatureOnBattlefield(caster, "Grizzly Bears")
        driver.passPriority(caster) // the opponent gets priority

        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.castSpell(opponent, bolt, listOf(emrakul)).error shouldNotBe null
        withClue("the failure is protection, not priority") {
            driver.castSpell(opponent, bolt, listOf(bear)).error shouldBe null
        }

        // Lightning Bolt is a red spell; a red creature's ping is an ability, not a spell.
        val pinger = driver.putCreatureOnBattlefield(opponent, redPinger.name)
        driver.giveColorlessMana(opponent, 1)
        driver.submit(
            ActivateAbility(
                opponent, pinger, redPinger.script.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(emrakul))
            )
        ).error shouldBe null
    }
})
