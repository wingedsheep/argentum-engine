package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.VengefulRebirth
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Vengeful Rebirth (ARB #62) — {4}{R}{G} Sorcery
 *
 *   Return target card from your graveyard to your hand. If you return a nonland card to your hand
 *   this way, Vengeful Rebirth deals damage equal to that card's mana value to any target.
 *   Exile Vengeful Rebirth.
 *
 * Damage follows the card actually returned: a land returns for no damage, and an illegal graveyard
 * target returns nothing and deals nothing, while the spell is still exiled (rulings).
 */
class VengefulRebirthScenarioTest : FunSpec({
    val relic = card("Vengeful Test Relic") {
        manaCost = "{4}"
        typeLine = "Artifact"
        oracleText = ""
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(VengefulRebirth, relic))
        initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(graveCard: EntityId): EntityId {
        val spell = putCardInHand(player1, "Vengeful Rebirth")
        giveMana(player1, Color.RED, 3)
        giveMana(player1, Color.GREEN, 3)
        val targets = listOf(
            ChosenTarget.Card(graveCard, player1, Zone.GRAVEYARD),
            ChosenTarget.Player(player2),
        )
        castSpellWithTargets(player1, spell, targets).error shouldBe null
        return spell
    }

    test("returns a nonland card and deals damage equal to its mana value, then exiles itself") {
        val d = driver()
        val grave = d.putCardInGraveyard(d.player1, "Vengeful Test Relic")
        val spell = d.cast(grave)
        d.bothPass().error shouldBe null

        d.state.getZone(ZoneKey(d.player1, Zone.HAND)).contains(grave) shouldBe true
        d.getLifeTotal(d.player2) shouldBe 16
        d.state.getZone(ZoneKey(d.player1, Zone.EXILE)).contains(spell) shouldBe true
    }

    test("returning a land card deals no damage") {
        val d = driver()
        val grave = d.putCardInGraveyard(d.player1, "Forest")
        d.cast(grave)
        d.bothPass().error shouldBe null

        d.state.getZone(ZoneKey(d.player1, Zone.HAND)).contains(grave) shouldBe true
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("an illegal graveyard target returns nothing and deals no damage, but the spell is still exiled") {
        val d = driver()
        val grave = d.putCardInGraveyard(d.player1, "Vengeful Test Relic")
        val spell = d.cast(grave)
        d.replaceState(
            d.state.removeFromZone(ZoneKey(d.player1, Zone.GRAVEYARD), grave)
                .addToZone(ZoneKey(d.player1, Zone.EXILE), grave)
        )
        d.bothPass().error shouldBe null

        d.state.getZone(ZoneKey(d.player1, Zone.HAND)).contains(grave) shouldBe false
        d.getLifeTotal(d.player2) shouldBe 20
        d.state.getZone(ZoneKey(d.player1, Zone.EXILE)).contains(spell) shouldBe true
    }
})
