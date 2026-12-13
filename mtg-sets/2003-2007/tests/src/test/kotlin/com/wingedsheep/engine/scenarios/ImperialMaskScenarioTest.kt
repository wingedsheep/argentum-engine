package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.ImperialMask
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Imperial Mask — {4}{W} Enchantment (Future Sight).
 *
 * "When this enchantment enters, if it's not a token, each of your teammates creates a token that's a
 * copy of this enchantment. You have hexproof."
 */
class ImperialMaskScenarioTest : FunSpec({

    val shatterMask = card("Shatter Mask") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val mask = target(TargetFilter(GameObjectFilter.Enchantment))
            effect = Effects.Destroy(mask)
        }
    }
    val cards = TestCards.all + listOf(ImperialMask, shatterMask)

    /** Two teams of three, seated alternately: 0, 2, 4 against 1, 3, 5. */
    fun teamGame(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply { registerCards(cards) }
        val players = d.initMultiplayer(
            List(6) { Deck.of("Plains" to 40) },
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 2, 4), listOf(1, 3, 5)),
            startingPlayer = 0,
        )
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to players
    }

    /** Pass, one player at a time, until only [size] objects are left on the stack. */
    fun GameTestDriver.resolveDownTo(size: Int) {
        var guard = 0
        while (stackSize > size && guard++ < 60) passPriority(state.priorityPlayerId!!)
    }

    fun GameTestDriver.resolveStack() = resolveDownTo(0)

    /** Pass until [player] has priority; seats are drawn at random, so turn order isn't list order. */
    fun GameTestDriver.passTo(player: EntityId) {
        var guard = 0
        while (state.priorityPlayerId != player && guard++ < 6) passPriority(state.priorityPlayerId!!)
        state.priorityPlayerId shouldBe player
    }

    fun GameTestDriver.castMask(caster: EntityId) {
        giveMana(caster, Color.WHITE, 5)
        castSpell(caster, putCardInHand(caster, "Imperial Mask")).outcome shouldBe Outcome.Done
    }

    fun GameTestDriver.masks(player: EntityId): List<EntityId> =
        getPermanents(player).filter { state.getEntity(it)?.get<CardComponent>()?.name == "Imperial Mask" }

    fun GameTestDriver.isToken(id: EntityId) = state.getEntity(id)?.has<TokenComponent>() == true

    /** The error from [caster] casting a Lightning Bolt at [victim], or null when the cast is legal. */
    fun GameTestDriver.boltError(caster: EntityId, victim: EntityId): String? {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        return castSpellWithTargets(caster, bolt, listOf(ChosenTarget.Player(victim))).error
    }

    test("each teammate creates their own token copy, and the tokens don't trigger again") {
        val (d, p) = teamGame()
        d.castMask(p[0])
        d.resolveStack()

        p.map { d.masks(it).size } shouldBe listOf(1, 0, 1, 0, 1, 0)
        d.isToken(d.masks(p[0]).single()) shouldBe false
        for (teammate in listOf(p[2], p[4])) {
            val copy = d.masks(teammate).single()
            d.isToken(copy) shouldBe true
            d.getController(copy) shouldBe teammate
            val entity = d.state.getEntity(copy)!!
            (entity.get<OwnerComponent>()?.playerId ?: entity.get<CardComponent>()?.ownerId) shouldBe teammate
        }
    }

    test("the caster and every teammate with a copy have hexproof; teammates can still target them") {
        val (d, p) = teamGame()
        d.castMask(p[0])
        d.resolveStack()

        // A teammate isn't an opponent, so hexproof doesn't stop them.
        d.boltError(p[0], p[2]) shouldBe null
        d.resolveStack()
        d.getLifeTotal(p[2]) shouldBe 17

        d.passTo(p[1])
        d.boltError(p[1], p[0]).shouldNotBeNull()
        d.boltError(p[1], p[2]).shouldNotBeNull()
        d.boltError(p[1], p[3]) shouldBe null
    }

    test("the tokens are still created when the original left before the trigger resolved") {
        val (d, p) = teamGame()
        d.castMask(p[0])
        while (d.findPermanent(p[0], "Imperial Mask") == null) d.passPriority(d.state.priorityPlayerId!!)
        val mask = d.findPermanent(p[0], "Imperial Mask")
        mask shouldNotBe null
        d.stackSize shouldBe 1

        d.castSpell(p[0], d.putCardInHand(p[0], "Shatter Mask"), listOf(mask!!)).outcome shouldBe Outcome.Done
        d.resolveStack()

        p.map { d.masks(it).size } shouldBe listOf(0, 0, 1, 0, 1, 0)
        // The caster has lost the original, and with it hexproof.
        d.passTo(p[1])
        d.boltError(p[1], p[0]) shouldBe null
    }

    test("a player who has left the game gets no token") {
        val (d, p) = teamGame()
        d.concede(p[2]).error shouldBe null
        d.castMask(p[0])
        d.resolveStack()
        listOf(p[0], p[4]).map { d.masks(it).size } shouldBe listOf(1, 1)
        d.masks(p[2]).size shouldBe 0
    }

    test("with no teammates it is just the hexproof enchantment") {
        val d = GameTestDriver().apply {
            registerCards(cards)
            initMirrorMatch(deck = Deck.of("Plains" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val you = d.activePlayer!!
        val opponent = d.getOpponent(you)
        d.castMask(you)
        d.resolveStack()
        d.masks(you).size shouldBe 1
        d.masks(opponent).size shouldBe 0
        d.passTo(opponent)
        d.boltError(opponent, you).shouldNotBeNull()
    }
})
