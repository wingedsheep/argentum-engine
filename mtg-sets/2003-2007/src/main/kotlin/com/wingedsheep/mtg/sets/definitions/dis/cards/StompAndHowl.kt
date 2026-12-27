package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StompAndHowl = card("Stomp and Howl") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact and target enchantment."

    spell {
        target(TargetFilter.Artifact)
        target(TargetFilter.Enchantment)
        // One destroy over both targets, so they leave at the same time.
        effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Carl Critchlow"
        flavorText = "\"Mizzium may be impervious to fire, but obviously certain other things can . . . modify its form.\"\n—Ivos Koba, indrik handler"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be523140-7c68-4231-a692-7b3af417d858.jpg?1783943407"
        ruling("2006-05-01", "This spell can't be cast unless there are both an artifact and an enchantment on the battlefield to target. If a permanent is both an artifact and an enchantment, it can be both targets.")
    }
}
