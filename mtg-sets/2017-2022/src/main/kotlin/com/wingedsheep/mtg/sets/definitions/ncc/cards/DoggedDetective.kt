package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DoggedDetective = card("Dogged Detective") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, surveil 2. (Look at the top two cards of your library, then put any " +
        "number of them into your graveyard and the rest on top of your library in any order.)\n" +
        "Whenever an opponent draws their second card each turn, you may return this card from your " +
        "graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(2)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.drawsNth(2)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db794d5d-79e3-41a4-97ff-46442d87ca3b.jpg?1783923366"
        ruling("2022-04-29", "Dogged Detective doesn't need to be in the graveyard when the first card is drawn for its last ability to trigger. As long as it is in the graveyard when an opponent draws their second card in a turn, it will trigger.")
        ruling("2024-01-12", "When you surveil, you may put all the cards you look at back on top of your library, you may put all of those cards into your graveyard, or you may put some of those cards on top and the rest of them into your graveyard.")
    }
}
