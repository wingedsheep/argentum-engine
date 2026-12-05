package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.HellionEruption
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Hellion Eruption {5}{R} — "Sacrifice all creatures you control, then create that many 4/4 red
 * Hellion creature tokens."
 *
 * "That many" is the number of creatures sacrificed, read after they've left the battlefield; the
 * opponent's creatures are untouched.
 */
class HellionEruptionScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, com.wingedsheep.sdk.model.EntityId, com.wingedsheep.sdk.model.EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(HellionEruption)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val caster = driver.activePlayer!!
        val spell = driver.putCardInHand(caster, "Hellion Eruption")
        driver.giveMana(caster, Color.RED, 6)
        return Triple(driver, caster, spell)
    }

    fun hellions(driver: GameTestDriver, player: com.wingedsheep.sdk.model.EntityId) =
        driver.getPermanents(player).filter { driver.getCardName(it) == "Hellion Token" }

    test("sacrifices every creature you control and creates that many red 4/4 Hellions") {
        val (driver, caster, spell) = setup()
        val opponent = driver.getOpponent(caster)
        val mine = listOf(
            driver.putCreatureOnBattlefield(caster, "Grizzly Bears"),
            driver.putCreatureOnBattlefield(caster, "Grizzly Bears"),
            driver.putCreatureOnBattlefield(caster, "Hill Giant"),
        )
        val land = driver.putLandOnBattlefield(caster, "Mountain")
        val theirs = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        driver.castSpell(caster, spell).error shouldBe null
        driver.bothPass()

        mine.none { it in driver.state.getBattlefield() } shouldBe true
        driver.getGraveyardCardNames(caster).count { it == "Grizzly Bears" || it == "Hill Giant" } shouldBe 3
        (land in driver.state.getBattlefield()) shouldBe true
        (theirs in driver.state.getBattlefield()) shouldBe true

        val tokens = hellions(driver, caster)
        tokens shouldHaveSize 3
        val projected = driver.state.projectedState
        tokens.forEach { token ->
            projected.getPower(token) shouldBe 4
            projected.getToughness(token) shouldBe 4
            projected.getColors(token) shouldBe setOf(Color.RED.name)
            projected.hasSubtype(token, "Hellion") shouldBe true
        }
        hellions(driver, opponent) shouldHaveSize 0
    }

    test("with no creatures it creates no Hellions") {
        val (driver, caster, spell) = setup()

        driver.castSpell(caster, spell).error shouldBe null
        driver.bothPass()

        hellions(driver, caster) shouldHaveSize 0
    }
})
