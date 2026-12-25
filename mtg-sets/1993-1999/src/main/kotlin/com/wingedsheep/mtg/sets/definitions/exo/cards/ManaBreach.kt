package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val ManaBreach = card("Mana Breach") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, that player returns a land they control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land, player = Player.You)
            val chosen = chooseExactly(1, lands)
            move(chosen, CardDestination.ToZone(Zone.HAND), underOwnersControl = true)
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Rebecca Guay"
        flavorText = "The wizard had it all—until she tried to use it."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a97f019-5ad9-4520-ba79-2c9b259748d9.jpg?1783946524"
        ruling("2004-10-04", "The ability itself is controlled by Mana Breach’s controller.")
        ruling("2004-10-04", "The person who cast the spell chooses which of their lands is affected.")
    }
}
