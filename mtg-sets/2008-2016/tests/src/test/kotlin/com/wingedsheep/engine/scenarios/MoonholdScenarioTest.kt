package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.eve.cards.Moonhold
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import com.wingedsheep.sdk.dsl.card
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Moonhold (EVE #143) — {2}{R/W} Instant.
 *
 *   Target player can't play lands this turn if {R} was spent to cast this spell and can't cast
 *   creature spells this turn if {W} was spent to cast this spell. (Do both if {R}{W} was spent.)
 *
 * The player targets themself here so both locks are visible at sorcery speed in their own main
 * phase. Pins each colour's half, both together, and that the land lock holds against an
 * any-number-of-lands grant (Fastbond-style).
 */
class MoonholdScenarioTest : FunSpec({

    val openFields = card("Test Open Fields") {
        manaCost = "{G}"
        typeLine = "Enchantment"
        oracleText = "You may play any number of lands on each of your turns."
        staticAbility { ability = GrantAdditionalLandDrop(count = null) }
    }

    class Board(val d: GameTestDriver, val forest: EntityId, val bears: EntityId)

    fun cast(red: Int, white: Int, colorless: Int = 0, withOpenFields: Boolean = false): Board {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(Moonhold, openFields))
            initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        if (withOpenFields) d.putPermanentOnBattlefield(d.player1, "Test Open Fields")
        val moonhold = d.putCardInHand(d.player1, "Moonhold")
        if (red > 0) d.giveMana(d.player1, Color.RED, red)
        if (white > 0) d.giveMana(d.player1, Color.WHITE, white)
        if (colorless > 0) d.giveColorlessMana(d.player1, colorless)
        d.castSpell(d.player1, moonhold, listOf(d.player1)).error shouldBe null
        d.bothPass().error shouldBe null
        val forest = d.putCardInHand(d.player1, "Forest")
        val bears = d.putCardInHand(d.player1, "Grizzly Bears")
        d.giveMana(d.player1, Color.GREEN, 2)
        return Board(d, forest, bears)
    }

    fun Board.canPlayForest(): Boolean = LegalActionEnumerator.create(d.cardRegistry)
        .enumerate(d.state, d.player1).any { (it.action as? PlayLand)?.cardId == forest }

    fun Board.canCastBears(): Boolean = LegalActionEnumerator.create(d.cardRegistry)
        .enumerate(d.state, d.player1).any { (it.action as? CastSpell)?.cardId == bears }

    test("{R} only — no land plays this turn, creature spells still castable") {
        val b = cast(red = 1, white = 0, colorless = 2)
        b.canPlayForest() shouldBe false
        (b.d.playLand(b.d.player1, b.forest).error != null) shouldBe true
        b.canCastBears() shouldBe true
    }

    test("{W} only — no creature spells this turn, lands still playable") {
        val b = cast(red = 0, white = 1, colorless = 2)
        b.canCastBears() shouldBe false
        (b.d.castSpell(b.d.player1, b.bears).error != null) shouldBe true
        b.canPlayForest() shouldBe true
    }

    test("{R}{W} — both locks") {
        val b = cast(red = 1, white = 1, colorless = 1)
        b.canPlayForest() shouldBe false
        b.canCastBears() shouldBe false
    }

    test("the land lock holds against an any-number-of-lands grant") {
        val b = cast(red = 3, white = 0, withOpenFields = true)
        b.canPlayForest() shouldBe false
        (b.d.playLand(b.d.player1, b.forest).error != null) shouldBe true
    }
})
