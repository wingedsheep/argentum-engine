package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.player.CantPlayLandsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * `Effects.CantPlayLandsThisTurn` (Turf Wound, Rock Jockey, Moonhold) is a turn-long lock on the
 * player, not just a zeroed land-drop count: a static "any number of lands" grant (Fastbond) or an
 * additional land play granted after the lock (Explore) must not let a land through, the lock ends
 * with the turn, and putting a land onto the battlefield (not playing it) stays legal.
 */
class TurnLongLandLockTest : FunSpec({

    val lockSpell = card("Test Land Lockdown") {
        manaCost = "{R}"
        typeLine = "Instant"
        oracleText = "Target player can't play lands this turn."
        spell {
            val player = target(Targets.Player)
            effect = Effects.CantPlayLandsThisTurn(player)
        }
    }
    val anyNumberOfLands = card("Test Open Fields") {
        manaCost = "{G}"
        typeLine = "Enchantment"
        oracleText = "You may play any number of lands on each of your turns."
        staticAbility { ability = GrantAdditionalLandDrop(count = null) }
    }
    val extraLand = card("Test Late Explore") {
        manaCost = "{G}"
        typeLine = "Sorcery"
        oracleText = "You may play an additional land this turn."
        spell { effect = Effects.PlayAdditionalLands(1) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(lockSpell, anyNumberOfLands, extraLand))
        initMirrorMatch(Deck.of("Forest" to 40), startingLife = 20, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.landPlaysFor(playerId: EntityId, cardId: EntityId): List<PlayLand> =
        LegalActionEnumerator.create(cardRegistry)
            .enumerate(state, playerId)
            .mapNotNull { it.action as? PlayLand }
            .filter { it.cardId == cardId }

    fun GameTestDriver.lockOut(caster: EntityId, victim: EntityId) {
        giveMana(caster, Color.RED, 1)
        val spell = putCardInHand(caster, "Test Land Lockdown")
        castSpell(caster, spell, listOf(victim)).outcome shouldBe Outcome.Done
        bothPass()
        state.getEntity(victim)?.has<CantPlayLandsComponent>() shouldBe true
    }

    test("a static any-number-of-lands grant doesn't get around the lock") {
        val d = driver()
        val p = d.activePlayer!!
        d.putPermanentOnBattlefield(p, "Test Open Fields")
        val forest = d.putCardInHand(p, "Forest")
        d.landPlaysFor(p, forest).shouldNotBeEmpty()

        d.lockOut(p, p)

        d.landPlaysFor(p, forest).shouldBeEmpty()
        d.playLand(p, forest).error shouldNotBe null
    }

    test("an additional land play granted after the lock doesn't get around it") {
        val d = driver()
        val p = d.activePlayer!!
        d.lockOut(p, p)

        d.giveMana(p, Color.GREEN, 1)
        val explore = d.putCardInHand(p, "Test Late Explore")
        d.castSpell(p, explore).outcome shouldBe Outcome.Done
        d.bothPass()

        val forest = d.putCardInHand(p, "Forest")
        d.landPlaysFor(p, forest).shouldBeEmpty()
        d.playLand(p, forest).error shouldNotBe null
    }

    test("putting a land onto the battlefield isn't playing it and stays legal") {
        val d = driver()
        val p = d.activePlayer!!
        d.lockOut(p, p)
        val before = d.state.getBattlefield().size
        d.putPermanentOnBattlefield(p, "Forest")
        d.state.getBattlefield().size shouldBe before + 1
    }

    test("the lock binds only the targeted player and ends with the turn") {
        val d = driver()
        val p = d.activePlayer!!
        val opponent = d.getOpponent(p)
        d.lockOut(p, opponent)
        d.state.getEntity(p)?.has<CantPlayLandsComponent>() shouldBe false
        val mine = d.putCardInHand(p, "Forest")
        d.landPlaysFor(p, mine).shouldNotBeEmpty()

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = opponent)
        d.state.getEntity(opponent)?.has<CantPlayLandsComponent>() shouldBe false
        val theirs = d.putCardInHand(opponent, "Forest")
        d.landPlaysFor(opponent, theirs).shouldNotBeEmpty()
        d.playLand(opponent, theirs).outcome shouldBe Outcome.Done
    }
})
