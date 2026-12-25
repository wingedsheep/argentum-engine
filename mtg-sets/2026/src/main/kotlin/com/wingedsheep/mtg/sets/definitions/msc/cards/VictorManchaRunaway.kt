package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VictorManchaRunaway = card("Victor Mancha, Runaway") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 4
    toughness = 4
    oracleText = "When Victor Mancha enters, exile target card from your graveyard. You may play it for as long as " +
        "you control Victor Mancha."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(t))
            exile(card)
            run(Effects.GrantMayPlayFromExile(card, expiry = MayPlayExpiry.WhileYouControlSource()))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "574"
        artist = "Nathaniel Himawan"
        flavorText = "\"Truly, you are my greatest creation.\"\n—Ultron"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d9bc6d6-fada-41f9-8a85-483e8806bb4b.jpg?1783903092"
    }
}
