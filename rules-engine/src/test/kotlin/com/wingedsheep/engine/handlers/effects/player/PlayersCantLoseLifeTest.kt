package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.PlayersCantLoseLife
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [PlayersCantLoseLife] — the static "You can't lose life" (CR 119.8). Pins:
 * - damage and "lose N life" leave a covered player's total unchanged;
 * - "your life total becomes N" can't lower it, but can still raise it (only loss is forbidden);
 * - a life payment above 0 can't be paid in any context, while paying 0 still can (CR 119.4);
 * - `affected` is relative to the source's controller (`You`, `EachOpponent`, `Each`);
 * - it is a static: it ends when the source leaves, and a source that lost its abilities forbids nothing.
 */
class PlayersCantLoseLifeTest : FunSpec({

    fun instant(name: String, script: CardScript) =
        CardDefinition.instant(name = name, manaCost = ManaCost.parse("{W}"), oracleText = name, script = script)

    fun warden(name: String, ability: PlayersCantLoseLife) = card(name) {
        manaCost = "{W}"
        typeLine = "Creature — Human Cleric"
        power = 1
        toughness = 1
        staticAbility { this.ability = ability }
    }

    val selfOnly = warden("Self Life Warden", PlayersCantLoseLife())
    val opponentsOnly = warden("Opponents Life Warden", PlayersCantLoseLife(affected = Player.EachOpponent))
    val everyone = warden("Everyone Life Warden", PlayersCantLoseLife(affected = Player.Each))

    val silence = card("Creature Silence") {
        manaCost = "{W}"
        typeLine = "Enchantment"
        staticAbility { ability = LoseAllAbilities(filter = GroupFilter(GameObjectFilter.Creature)) }
    }

    val burnMe = instant("Burn Me", CardScript.spell(Effects.DealDamage(3, EffectTarget.Controller)))
    val drainMe = instant("Drain Me", CardScript.spell(Effects.LoseLife(4, EffectTarget.Controller)))
    val lowerMe = instant("Lower Me", CardScript.spell(Effects.SetLifeTotal(5)))
    val raiseMe = instant("Raise Me", CardScript.spell(Effects.SetLifeTotal(30)))

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(
            TestCards.all + listOf(selfOnly, opponentsOnly, everyone, silence, burnMe, drainMe, lowerMe, raiseMe)
        )
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun cast(driver: GameTestDriver, player: EntityId, name: String) =
        driver.putCardInHand(player, name).let { card ->
            driver.giveMana(player, Color.WHITE, 1)
            driver.castSpell(player, card).also { if (it.error == null) driver.bothPass() }
        }

    test("damage and life loss leave the covered player's total unchanged") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Self Life Warden")

        cast(driver, me, "Burn Me").error shouldBe null
        cast(driver, me, "Drain Me").error shouldBe null
        driver.getLifeTotal(me) shouldBe 20
    }

    test("a set life total can't lower the total but can still raise it") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Self Life Warden")

        cast(driver, me, "Lower Me").error shouldBe null
        driver.getLifeTotal(me) shouldBe 20
        withClue("only loss is forbidden — gaining by a set life total still happens") {
            cast(driver, me, "Raise Me").error shouldBe null
            driver.getLifeTotal(me) shouldBe 30
        }
    }

    test("life above 0 can't be paid in any context; 0 can") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Self Life Warden")

        LifePaymentPurpose.entries.forEach { purpose ->
            withClue(purpose) {
                driver.state.canPayLife(me, 2, purpose) shouldBe false
                driver.state.canPayLife(me, 0, purpose) shouldBe true
            }
        }
    }

    test("affected is read relative to the source's controller") {
        val driver = newDriver()
        val me = driver.player1
        val opponent = driver.player2

        val self = driver.putPermanentOnBattlefield(opponent, "Self Life Warden")
        driver.state.isLifeLossLocked(opponent) shouldBe true
        driver.state.isLifeLossLocked(me) shouldBe false
        driver.moveToGraveyard(self)

        val theirs = driver.putPermanentOnBattlefield(me, "Opponents Life Warden")
        driver.state.isLifeLossLocked(me) shouldBe false
        driver.state.isLifeLossLocked(opponent) shouldBe true
        driver.moveToGraveyard(theirs)

        driver.putPermanentOnBattlefield(me, "Everyone Life Warden")
        driver.state.isLifeLossLocked(me) shouldBe true
        driver.state.isLifeLossLocked(opponent) shouldBe true
    }

    test("the prohibition ends when its source leaves the battlefield") {
        val driver = newDriver()
        val me = driver.player1
        val warden = driver.putPermanentOnBattlefield(me, "Self Life Warden")
        driver.state.isLifeLossLocked(me) shouldBe true

        driver.moveToGraveyard(warden)
        cast(driver, me, "Drain Me").error shouldBe null
        driver.getLifeTotal(me) shouldBe 16
    }

    test("a source that has lost all its abilities forbids nothing") {
        val driver = newDriver()
        val me = driver.player1
        driver.putPermanentOnBattlefield(me, "Self Life Warden")
        driver.putPermanentOnBattlefield(me, "Creature Silence")

        driver.state.isLifeLossLocked(me) shouldBe false
        cast(driver, me, "Burn Me").error shouldBe null
        driver.getLifeTotal(me) shouldBe 17
    }

    test("description reads the printed wording") {
        PlayersCantLoseLife().description shouldBe "You can't lose life"
        PlayersCantLoseLife(Player.EachOpponent).description shouldBe "Your opponents can't lose life"
        PlayersCantLoseLife(Player.Each).description shouldBe "Players can't lose life"
    }
})
