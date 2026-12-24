package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val AuthorOfShadows = card("Author of Shadows") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade Warlock"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, exile all opponents' graveyards. Choose a nonland card exiled this " +
        "way. You may cast that card for as long as it remains exiled, and you may spend mana as though it " +
        "were mana of any color to cast that spell."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val graveyards = gather(Zone.GRAVEYARD, Player.EachOpponent)
            val exiled = moveTracked(graveyards, CardDestination.ToZone(Zone.EXILE))
            val card = chooseExactly(1, exiled, filter = GameObjectFilter.Nonland, prompt = "Choose a nonland card to cast later")
            run(Effects.GrantMayPlayFromExile(
                card, MayPlayExpiry.Permanent, withAnyManaColor = true, nonLandOnly = true,
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Alex Brock"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95b5fc08-5c50-4ec9-9788-54f95c4ce916.jpg?1783927602"
    }
}
