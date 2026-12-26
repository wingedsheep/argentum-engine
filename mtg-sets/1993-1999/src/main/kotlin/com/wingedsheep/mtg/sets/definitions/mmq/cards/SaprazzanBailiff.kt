package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SaprazzanBailiff = card("Saprazzan Bailiff") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, exile all artifact and enchantment cards from all graveyards.\n" +
        "When this creature leaves the battlefield, return all artifact and enchantment cards from all " +
        "graveyards to their owners' hands."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.ArtifactOrEnchantment)
            exile(cards)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.ArtifactOrEnchantment)
            toHand(cards)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9f50964-1b57-426a-ac46-c90c045c7e40.jpg?1783945962"
    }
}
