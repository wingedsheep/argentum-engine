package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * `RedirectZoneChange.placement` — where a redirect into a library puts the card. `Bottom` is
 * "put it on the bottom of its owner's library instead" (Nissa's Chosen); `Shuffled` is the
 * Darksteel Colossus family, covered by [RedirectShuffleIntoLibraryOnResolveScenarioTest].
 *
 * Checked on both read paths a die can go through — an effect's destroy (`ZoneTransitionService`)
 * and a state-based death from lethal damage (`SbaZoneMovementHelper`) — for a card-intrinsic
 * (`selfOnly`) redirect and for one a battlefield permanent applies to other creatures.
 */
class RedirectZoneChangeLibraryPlacementTest : FunSpec({

    val dies = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD)

    val selfBottom = card("Test Bottom Elf") {
        manaCost = "{G}{G}"
        typeLine = "Creature — Elf"
        power = 2
        toughness = 3
        replacementEffect(
            RedirectZoneChange(Zone.LIBRARY, dies, selfOnly = true, placement = ZonePlacement.Bottom)
        )
    }

    val bottomLord = card("Test Bottom Warden") {
        manaCost = "{3}"
        typeLine = "Artifact"
        replacementEffect(
            RedirectZoneChange(
                Zone.LIBRARY,
                EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature.youControl(),
                    from = Zone.BATTLEFIELD,
                    to = Zone.GRAVEYARD,
                ),
                placement = ZonePlacement.Bottom,
            )
        )
    }

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(selfBottom, bottomLord))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.library(player: EntityId) = state.getZone(ZoneKey(player, Zone.LIBRARY))

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (stackSize > 0 && guard++ < 20) bothPass()
    }

    fun GameTestDriver.kill(caster: EntityId, victim: EntityId, spell: String, color: Color, mana: Int) {
        giveMana(caster, color, mana)
        val card = putCardInHand(caster, spell)
        castSpellWithTargets(caster, card, listOf(ChosenTarget.Permanent(victim))).error shouldBe null
        resolveStack()
    }

    test("a self-redirect with placement Bottom puts a destroyed creature on the bottom of its owner's library") {
        val d = newGame()
        val you = d.activePlayer!!
        val elf = d.putCreatureOnBattlefield(you, "Test Bottom Elf")
        val before = d.library(you)

        d.kill(you, elf, "Doom Blade", Color.BLACK, 2)

        withClue("the elf went to the library, not the graveyard") { d.getGraveyard(you) shouldNotContain elf }
        d.library(you).size shouldBe before.size + 1
        withClue("bottom, below every card that was already there") { d.library(you).last() shouldBe elf }
        d.library(you).dropLast(1) shouldBe before
    }

    test("a state-based death from lethal damage goes to the bottom too") {
        val d = newGame()
        val you = d.activePlayer!!
        val elf = d.putCreatureOnBattlefield(you, "Test Bottom Elf")

        d.kill(you, elf, "Lightning Bolt", Color.RED, 1)

        d.getGraveyard(you) shouldNotContain elf
        d.library(you).last() shouldBe elf
    }

    test("a battlefield permanent's redirect puts the creatures it covers on the bottom") {
        val d = newGame()
        val you = d.activePlayer!!
        d.putPermanentOnBattlefield(you, "Test Bottom Warden")
        val courser = d.putCreatureOnBattlefield(you, "Centaur Courser")
        val before = d.library(you)

        d.kill(you, courser, "Lightning Bolt", Color.RED, 1)

        d.getGraveyard(you) shouldNotContain courser
        d.library(you).last() shouldBe courser
        d.library(you).dropLast(1) shouldBe before
    }

    test("placement is read only on a library redirect, and only as Default, Bottom or Shuffled") {
        shouldThrow<IllegalArgumentException> {
            RedirectZoneChange(Zone.EXILE, dies, placement = ZonePlacement.Bottom)
        }
        shouldThrow<IllegalArgumentException> {
            RedirectZoneChange(Zone.LIBRARY, dies, placement = ZonePlacement.Tapped)
        }
        RedirectZoneChange(Zone.LIBRARY, dies, placement = ZonePlacement.Bottom).description shouldBe
            "If ${dies.description}, put it on the bottom of its owner's library instead"
    }
})
