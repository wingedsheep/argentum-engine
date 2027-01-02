package com.wingedsheep.engine.view

import com.wingedsheep.engine.core.CardsChosenAtRandomEvent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/** A card picked at random from a hand tells other players only what the game then shows them. */
class RandomCardsMaskingTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
    }

    fun GameTestDriver.pick(owner: EntityId, discarding: Boolean): CardsChosenAtRandomEvent {
        val hand = state.getZone(owner, Zone.HAND)
        return CardsChosenAtRandomEvent(owner, Zone.HAND, null, "Hymn", hand, hand.take(1), listOf("Forest"), discarding)
    }

    fun GameTestDriver.seenBy(viewer: EntityId, event: CardsChosenAtRandomEvent) =
        ClientEventTransformer.transform(listOf(event), viewer, state).single() as ClientEvent.CardsChosenAtRandom

    test("the owner sees the whole hand it was picked from") {
        val d = driver()
        val you = d.activePlayer!!
        val event = d.pick(you, discarding = true)
        val seen = d.seenBy(you, event)
        seen.candidateIds shouldBe event.candidateIds
        seen.chosen.single().name shouldBe "Forest"
    }

    test("an opponent sees the discarded card, and nothing of the rest of the hand") {
        val d = driver()
        val you = d.activePlayer!!
        val seen = d.seenBy(d.getOpponent(you), d.pick(you, discarding = true))
        seen.candidateIds.shouldBeEmpty()
        seen.chosen.single().name shouldBe "Forest"
        seen.description shouldBe "Hymn: Forest was chosen at random to be discarded"
    }

    test("an opponent does not learn a card that stays hidden") {
        val d = driver()
        val you = d.activePlayer!!
        val seen = d.seenBy(d.getOpponent(you), d.pick(you, discarding = false))
        seen.chosen shouldBe listOf(ClientEvent.RandomlyChosenCard(null, null, null))
        seen.description shouldBe "Hymn: a card was chosen at random"
    }
})
