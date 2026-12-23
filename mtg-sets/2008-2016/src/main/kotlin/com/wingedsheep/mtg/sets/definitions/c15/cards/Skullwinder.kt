package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Skullwinder = card("Skullwinder") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 1
    toughness = 3
    oracleText = "Deathtouch\n" +
        "When this creature enters, return target card from your graveyard to your hand, then choose an " +
        "opponent. That player returns a card from their graveyard to their hand."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t) then
            Effects.ChooseOpponent() then Effects.Pipeline {
                val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.ChosenOpponent))
                val chosen = chooseExactly(
                    1, cards, chooser = Chooser.ChosenOpponent,
                    prompt = "Choose a card to return to your hand",
                )
                toHand(chosen, Player.ChosenOpponent)
            }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb7f2e86-5445-4835-8cad-e08aea651ebb.jpg?1783938108"
        ruling("2015-11-04", "Skullwinder's enters-the-battlefield ability targets only the card in your graveyard. If that card is an illegal target as the ability tries to resolve, the ability won't resolve and none of its effects will happen. No cards will be returned to any player's hand.")
        ruling("2015-11-04", "You choose the opponent as the ability is resolving. You may choose an opponent with no cards in their graveyard.")
        ruling("2022-06-10", "You may choose an opponent with no cards in their graveyard. In that case, they will not get to return anything.")
        ruling("2022-06-10", "The chosen opponent gets to choose which card to return from their graveyard to their hand.")
        ruling("2022-06-10", "Skullwinder's enters-the-battlefield ability targets only the card in your graveyard. If that card is an illegal target as the ability tries to resolve, the ability won't resolve and none of its effects will happen. No cards will be returned to any player's hand.")
        ruling("2022-06-10", "You choose the target card as you put Skullwinder's triggered ability on the stack, but you don't choose an opponent until after you have returned the card to your hand.")
    }
}
