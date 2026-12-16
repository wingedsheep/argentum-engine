package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.drk.cards.TormodsCrypt
import com.wingedsheep.mtg.sets.definitions.fut.cards.Quagnoth
import com.wingedsheep.mtg.sets.definitions.gpt.cards.LeylineOfTheVoid
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Quagnoth (FUT #150) — "When a spell or ability an opponent controls causes you to discard this
 * card, return it to your hand."
 *
 * Pins the self-return's zone handling: it comes back from the graveyard, comes back from exile when
 * Leyline of the Void replaced the discard (2007-05-01 ruling), and does nothing once the card has
 * left the zone the discard put it in (CR 400.7). Your own discard spell never fires it.
 */
class QuagnothScenarioTest : FunSpec({

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(Quagnoth)
        driver.registerCard(TormodsCrypt)
        driver.registerCard(LeylineOfTheVoid)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    /** [caster] casts Mind Rot on [victim], who discards Quagnoth and a Grizzly Bears. */
    fun mindRot(driver: GameTestDriver, caster: EntityId, victim: EntityId): Pair<EntityId, EntityId> {
        val quagnoth = driver.putCardInHand(victim, "Quagnoth")
        val bears = driver.putCardInHand(victim, "Grizzly Bears")
        val mindRot = driver.putCardInHand(caster, "Mind Rot")
        driver.giveMana(caster, Color.BLACK, 3)
        driver.castSpell(caster, mindRot, listOf(victim)).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.submitCardSelection(victim, listOf(quagnoth, bears))
        return quagnoth to bears
    }

    test("an opponent's discard spell returns it from the graveyard to its owner's hand") {
        val driver = newDriver()
        val me = driver.player1
        val foe = driver.player2

        val (quagnoth, bears) = mindRot(driver, caster = me, victim = foe)
        driver.getGraveyard(foe).contains(quagnoth) shouldBe true
        driver.state.stack.size shouldBe 1
        driver.bothPass()

        driver.getHand(foe).contains(quagnoth) shouldBe true
        driver.getGraveyard(foe).contains(bears) shouldBe true
    }

    test("your own discard spell doesn't trigger it") {
        val driver = newDriver()
        val me = driver.player1

        val (quagnoth, _) = mindRot(driver, caster = me, victim = me)

        driver.getGraveyard(me).contains(quagnoth) shouldBe true
        driver.state.stack.isEmpty() shouldBe true
    }

    test("it returns from exile when Leyline of the Void exiled it instead") {
        val driver = newDriver()
        val me = driver.player1
        val foe = driver.player2
        driver.putPermanentOnBattlefield(me, "Leyline of the Void")

        val (quagnoth, bears) = mindRot(driver, caster = me, victim = foe)
        driver.getExile(foe).contains(quagnoth) shouldBe true
        driver.getExile(foe).contains(bears) shouldBe true
        driver.state.stack.size shouldBe 1
        driver.bothPass()

        driver.getHand(foe).contains(quagnoth) shouldBe true
        driver.getExile(foe).contains(bears) shouldBe true
    }

    test("it does nothing if the card left the graveyard before the ability resolves") {
        val driver = newDriver()
        val me = driver.player1
        val foe = driver.player2
        val crypt = driver.putPermanentOnBattlefield(me, "Tormod's Crypt")

        val (quagnoth, _) = mindRot(driver, caster = me, victim = foe)
        driver.state.stack.size shouldBe 1

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = crypt,
                abilityId = TormodsCrypt.activatedAbilities.first().id,
                targets = listOf(ChosenTarget.Player(foe)),
            )
        )
        driver.bothPass() // Tormod's Crypt exiles the graveyard
        driver.getExile(foe).contains(quagnoth) shouldBe true
        driver.bothPass() // Quagnoth's trigger resolves against a new object

        driver.getExile(foe).contains(quagnoth) shouldBe true
        driver.getHand(foe).contains(quagnoth) shouldBe false
    }
})
