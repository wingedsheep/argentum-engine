package com.wingedsheep.engine.replacement

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersUntapped
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Global "[filter] enter tapped / untapped" replacements and the simultaneous entry event.
 *
 * A replacement effect has to exist before the event it modifies, so a permanent entering at the
 * same time as another can't apply its replacement to it (Urabrask the Hidden ruling, 2017-11-17:
 * an opponent's creature entering alongside Urabrask isn't tapped). A mass put-onto-the-battlefield
 * (Living Death's last step) is one event, whatever order the engine places its cards in.
 *
 * Also pins the face-down cast: a face-down spell enters as a 2/2 creature and is tapped by a
 * "creatures your opponents control enter tapped" replacement like any other creature.
 */
class SimultaneousEntryEnterTappedTest : FunSpec({

    val warden = card("Gate Warden") {
        manaCost = "{2}"
        typeLine = "Creature — Soldier"
        power = 2
        toughness = 2
        replacementEffect(
            PermanentsEnterTapped(
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature.opponentControls(),
                    to = Zone.BATTLEFIELD,
                )
            )
        )
    }

    val herald = card("Dawn Herald") {
        manaCost = "{2}"
        typeLine = "Creature — Cleric"
        power = 1
        toughness = 1
        replacementEffect(
            EntersUntapped(
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature.youControl(),
                    to = Zone.BATTLEFIELD,
                )
            )
        )
    }

    // Each player's creature cards come back at once (Living Death's last step).
    val massReturn = card("Mass Return") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val creatures = gather(
                    CardSource.FromZone(zone = Zone.GRAVEYARD, player = Player.Each, filter = GameObjectFilter.Creature)
                )
                move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            }
        }
    }

    // Each player's creature cards come back tapped, at once.
    val tappedReturn = card("Tapped Return") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val creatures = gather(
                    CardSource.FromZone(zone = Zone.GRAVEYARD, player = Player.Each, filter = GameObjectFilter.Creature)
                )
                move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
            }
        }
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.registerCard(warden)
        d.registerCard(herald)
        d.registerCard(massReturn)
        d.registerCard(tappedReturn)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 30), skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.resolve(caster: EntityId, name: String) {
        giveMana(caster, Color.BLACK, 1)
        castSpell(caster, putCardInHand(caster, name)).error shouldBe null
        bothPass()
    }

    test("an opponent's creature returned together with the tapping permanent enters untapped") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putCardInGraveyard(me, "Gate Warden")
        d.putCardInGraveyard(opp, "Grizzly Bears")

        d.resolve(me, "Mass Return")

        d.isTapped(d.findPermanent(opp, "Grizzly Bears")!!) shouldBe false
        d.isTapped(d.findPermanent(me, "Gate Warden")!!) shouldBe false
    }

    test("the same holds whichever player's cards the event places first") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        // The tapping permanent is the opponent's now, so it is placed after the active player's bears.
        d.putCardInGraveyard(opp, "Gate Warden")
        d.putCardInGraveyard(me, "Grizzly Bears")

        d.resolve(me, "Mass Return")

        d.isTapped(d.findPermanent(me, "Grizzly Bears")!!) shouldBe false
    }

    test("a tapping permanent already on the battlefield still taps an opponent's mass-returned creature") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, "Gate Warden")
        d.putCardInGraveyard(opp, "Grizzly Bears")
        d.putCardInGraveyard(me, "Gate Warden")

        d.resolve(me, "Mass Return")

        d.isTapped(d.findPermanent(opp, "Grizzly Bears")!!) shouldBe true
    }

    test("an 'enters untapped' permanent entering in the same event doesn't untap its companions") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCardInGraveyard(me, "Dawn Herald")
        d.putCardInGraveyard(me, "Grizzly Bears")

        d.resolve(me, "Tapped Return")

        d.isTapped(d.findPermanent(me, "Grizzly Bears")!!) shouldBe true
        d.isTapped(d.findPermanent(me, "Dawn Herald")!!) shouldBe true
    }

    test("an opponent's face-down creature spell enters tapped") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(opp, "Gate Warden")
        val morph = d.putCardInHand(me, "Morph Test Creature")
        d.giveColorlessMana(me, 3)

        d.submit(CastSpell(me, morph, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.bothPass()

        d.state.getBattlefield().contains(morph) shouldBe true
        d.isTapped(morph) shouldBe true
    }

    test("your own face-down creature spell enters untapped") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Gate Warden")
        val morph = d.putCardInHand(me, "Morph Test Creature")
        d.giveColorlessMana(me, 3)

        d.submit(CastSpell(me, morph, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.bothPass()

        d.state.getBattlefield().contains(morph) shouldBe true
        d.isTapped(morph) shouldBe false
    }
})
