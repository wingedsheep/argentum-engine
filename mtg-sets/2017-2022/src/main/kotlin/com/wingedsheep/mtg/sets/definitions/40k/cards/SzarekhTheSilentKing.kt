package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SzarekhTheSilentKing = card("Szarekh, the Silent King") {
    manaCost = "{1}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Necron"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "My Will Be Done — Whenever Szarekh attacks, mill three cards. You may put an artifact creature " +
        "card or Vehicle card from among the cards milled this way into your hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val milled = mill(3)
            val chosen = chooseUpTo(
                1, milled, filter = GameObjectFilter.ArtifactCreature or GameObjectFilter.Any.withSubtype("Vehicle"),
                prompt = "Put an artifact creature or Vehicle card into your hand",
                selectedLabel = "Put into hand", remainderLabel = "Leave in graveyard"
            )
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Anton Solovianchyk"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e11174b2-2423-4a6e-9dcf-ff550eee7e5a.jpg?1783920952"
    }
}
