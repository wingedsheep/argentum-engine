package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType

val MultanisDecree = card("Multani's Decree") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy all enchantments. You gain 2 life for each enchantment destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val enchantments = gather(GameObjectFilter.Enchantment)
            val destroyed = moveTracked(
                enchantments, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy
            )
            run(Effects.GainLife(destroyed.count * 2))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Eric Peterson"
        flavorText = "\"This is my place of power. Nothing can take root here unless I allow it.\"\n—Multani, maro-sorcerer"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58b4d5c8-23fc-4fb8-99d6-bb64e66cc4db.jpg?1783946061"
    }
}
