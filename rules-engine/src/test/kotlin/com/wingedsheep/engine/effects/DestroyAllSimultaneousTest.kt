package com.wingedsheep.engine.effects

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "Destroy all …" destroys every matching permanent at once (CR 701.7), so whether each one is
 * indestructible is decided against the board as it stood before the wipe — not against a board the
 * wipe has already half-cleared. A lord that grants its team indestructible (Knight Exemplar) still
 * protects them from the same wipe that destroys the lord itself, whatever order the battlefield
 * lists them in.
 */
class DestroyAllSimultaneousTest : FunSpec({

    val warden = card("Test Warden") {
        manaCost = "{2}"
        typeLine = "Creature — Human"
        power = 2
        toughness = 2
        staticAbility {
            ability = GrantKeyword(
                Keyword.INDESTRUCTIBLE,
                GroupFilter(GameObjectFilter.Creature.youControl(), excludeSelf = true)
            )
        }
    }
    val freeWrath = card("Free Wrath") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.DestroyAll(GameObjectFilter.Creature) }
    }

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(warden, freeWrath))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun GameTestDriver.wrath(player: EntityId) {
        castSpell(player, putCardInHand(player, "Free Wrath")).error shouldBe null
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 20) bothPass()
    }

    test("the lord dies but the creatures it made indestructible survive, lord listed first") {
        val (driver, player) = setup()
        val lord = driver.putCreatureOnBattlefield(player, "Test Warden")
        val lions = driver.putCreatureOnBattlefield(player, "Savannah Lions")
        val courser = driver.putCreatureOnBattlefield(player, "Centaur Courser")

        driver.wrath(player)

        driver.state.getBattlefield() shouldNotContain lord
        driver.state.getBattlefield() shouldContain lions
        driver.state.getBattlefield() shouldContain courser
    }

    test("the same holds with the lord listed last") {
        val (driver, player) = setup()
        val lions = driver.putCreatureOnBattlefield(player, "Savannah Lions")
        val lord = driver.putCreatureOnBattlefield(player, "Test Warden")

        driver.wrath(player)

        driver.state.getBattlefield() shouldNotContain lord
        driver.state.getBattlefield() shouldContain lions
    }

    test("an opponent's creature the lord doesn't cover is destroyed") {
        val (driver, player) = setup()
        driver.putCreatureOnBattlefield(player, "Test Warden")
        val opponent = driver.state.turnOrder.first { it != player }
        val theirs = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        driver.wrath(player)

        driver.state.getBattlefield() shouldNotContain theirs
    }
})
