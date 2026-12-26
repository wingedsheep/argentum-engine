package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val Replenish = card("Replenish") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return all enchantment cards from your graveyard to the battlefield. (Auras with nothing to " +
        "enchant remain in your graveyard.)"

    spell {
        effect = Effects.Pipeline {
            val enchantments = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Enchantment)
            move(enchantments, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Jim Nelson"
        flavorText = "Treasures, trinkets, trash—the relics of the past are brought forth again."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fd2fe13-bbc0-42b7-bc42-3b51910ce118.jpg?1783946084"
        ruling("2005-08-01", "You must return Auras if possible, even if this means enchanting an opponent's permanent with a good enchantment.")
        ruling("2005-08-01", "Auras can only be placed on permanents that were on the battlefield before this effect started to resolve. You can't put an enchantment onto the battlefield with Replenish and put an Aura that is also entering onto one of those enchantments.")
        ruling("2004-10-04", "It determines what enchantments to return when its resolution starts. If more enchantments go to the graveyard during the resolution, those additional enchantments are ignored.")
    }
}
