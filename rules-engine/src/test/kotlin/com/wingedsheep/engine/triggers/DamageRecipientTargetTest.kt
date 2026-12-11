package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Engine coverage for `EffectTarget.DamageRecipient` — "that creature / that planeswalker" in a
 * deals-damage trigger, the object that was dealt the damage.
 *
 * A deals-damage observer with a source filter ("whenever a creature you control deals combat
 * damage to …") binds the triggering entity to the damage's *source*, so the recipient needs its
 * own reference; on a self-bound deals-damage trigger it names the same object as the triggering
 * entity. Either way the attacker that dealt the damage is left alone.
 */
class DamageRecipientTargetTest : FunSpec({

    val attacker = card("Recipient Probe Attacker") {
        manaCost = "{1}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    val wall = card("Recipient Probe Wall") {
        manaCost = "{1}"
        typeLine = "Creature — Wall"
        power = 0
        toughness = 5
    }

    val observer = card("Recipient Probe Observer") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyCreature)
            effect = Effects.Destroy(EffectTarget.DamageRecipient)
        }
    }

    val selfStriker = card("Recipient Probe Striker") {
        manaCost = "{1}"
        typeLine = "Creature — Snake"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
            effect = Effects.Destroy(EffectTarget.DamageRecipient)
        }
    }

    val chump = card("Recipient Probe Chump") {
        manaCost = "{1}"
        typeLine = "Creature — Bear"
        power = 0
        toughness = 1
    }

    // "That creature's controller" (Greatbow Doyen): the recipient's controller, by last-known
    // information once the damage has killed it.
    val relay = card("Recipient Probe Relay") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsDamage(Recipient.AnyCreature)
            effect = Effects.LoseLife(
                DynamicAmounts.triggerDamageAmount(),
                EffectTarget.PlayerRef(Player.ControllerOf("that creature", EffectTarget.DamageRecipient))
            )
        }
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(attacker, wall, observer, selfStriker, chump, relay))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.attackIntoWall(
        attackerName: String,
        blockerName: String = "Recipient Probe Wall",
        prepareBlocker: GameTestDriver.(blocker: com.wingedsheep.sdk.model.EntityId) -> Unit = {},
    ) {
        val active = activePlayer!!
        val defender = getOpponent(active)
        val striker = putCreatureOnBattlefield(active, attackerName)
        val blocker = putCreatureOnBattlefield(defender, blockerName)
        prepareBlocker(blocker)
        removeSummoningSickness(striker)
        removeSummoningSickness(blocker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(active, listOf(striker), defender).error shouldBe null
        bothPass()
        declareBlockers(defender, mapOf(blocker to listOf(striker))).error shouldBe null
        passPriorityUntil(Step.END_COMBAT)
    }

    test("an observer with a source filter destroys the damaged creature, not the damage source") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        driver.putPermanentOnBattlefield(active, "Recipient Probe Observer")

        driver.attackIntoWall("Recipient Probe Attacker")

        val defender = driver.getOpponent(active)
        driver.findPermanent(defender, "Recipient Probe Wall") shouldBe null
        driver.findPermanent(active, "Recipient Probe Attacker") shouldNotBe null
    }

    test("a self-bound deals-damage trigger names the same recipient as the triggering entity") {
        val driver = createDriver()
        val active = driver.activePlayer!!

        driver.attackIntoWall("Recipient Probe Striker")

        val defender = driver.getOpponent(active)
        driver.findPermanent(defender, "Recipient Probe Wall") shouldBe null
        driver.findPermanent(active, "Recipient Probe Striker") shouldNotBe null
    }

    test("without the trigger the wall survives the 2 damage") {
        val driver = createDriver()
        val active = driver.activePlayer!!

        driver.attackIntoWall("Recipient Probe Attacker")

        driver.findPermanent(driver.getOpponent(active), "Recipient Probe Wall") shouldNotBe null
    }

    test("that creature's controller: read live while the damaged creature survives") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        val defender = driver.getOpponent(active)
        driver.putPermanentOnBattlefield(active, "Recipient Probe Relay")

        driver.attackIntoWall("Recipient Probe Attacker")

        driver.findPermanent(defender, "Recipient Probe Wall") shouldNotBe null
        driver.getLifeTotal(defender) shouldBe 18
        driver.getLifeTotal(active) shouldBe 20
    }

    test("that creature's controller: a token killed by the damage still names its controller") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        val defender = driver.getOpponent(active)
        driver.putPermanentOnBattlefield(active, "Recipient Probe Relay")

        driver.attackIntoWall("Recipient Probe Attacker", "Recipient Probe Chump") { addComponent(it, TokenComponent) }

        driver.findPermanent(defender, "Recipient Probe Chump") shouldBe null
        driver.getLifeTotal(defender) shouldBe 18
        driver.getLifeTotal(active) shouldBe 20
    }

    test("that creature's controller: a stolen creature killed by the damage names who controlled it, not its owner") {
        val driver = createDriver()
        val active = driver.activePlayer!!
        val defender = driver.getOpponent(active)
        driver.putPermanentOnBattlefield(active, "Recipient Probe Relay")

        // The blocker is owned by the attacking player but controlled by the defender, so it dies
        // into the attacking player's graveyard.
        val striker = driver.putCreatureOnBattlefield(active, "Recipient Probe Attacker")
        val stolen = driver.putCreatureOnBattlefield(active, "Recipient Probe Chump")
        driver.addComponent(stolen, ControllerComponent(defender))
        driver.removeSummoningSickness(striker)
        driver.removeSummoningSickness(stolen)
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(active, listOf(striker), defender).error shouldBe null
        driver.bothPass()
        driver.declareBlockers(defender, mapOf(stolen to listOf(striker))).error shouldBe null
        driver.passPriorityUntil(Step.END_COMBAT)

        driver.findPermanent(defender, "Recipient Probe Chump") shouldBe null
        driver.getLifeTotal(active) shouldBe 20
        driver.getLifeTotal(defender) shouldBe 18
    }
})
