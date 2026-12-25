package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sound the Call
 * {2}{G}
 * Sorcery
 * Create a 1/1 green Wolf creature token. It has "This token gets +1/+1 for each card named Sound the
 * Call in each graveyard."
 *
 * The bonus is the token's own static ability, so it's recounted continuously and lost with the
 * token's other abilities.
 */
val SoundTheCall = card("Sound the Call") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create a 1/1 green Wolf creature token. It has \"This token gets +1/+1 for each card named " +
        "Sound the Call in each graveyard.\""

    spell {
        val calls = DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Sound the Call")
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf"),
            staticAbilities = listOf(
                GrantDynamicStats(
                    filter = GroupFilter.source(),
                    powerBonus = calls,
                    toughnessBonus = calls
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/e/0/e07312b9-f3c1-4e36-88fc-b29cde581eb6.jpg?1785497932"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Jim Nelson"
        flavorText = "\"If you call the wolves, ensure you have a worthy hunt, or you may become the hunted.\"\n—Taaveti of Kelsinko, elvish hunter"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae586221-c13c-4f4e-83ae-9b1ab0aeae61.jpg?1783943324"
        ruling("2006-07-15", "If Sound the Call resolves while all graveyards are empty, first a 1/1 token is created, then the Sound the Call card is put into your graveyard, which makes the token 2/2. Although the token is momentarily 1/1, state-based actions aren't checked until after the Sound the Call card used to create the token is in a graveyard. For example, if Night of Souls' Betrayal is on the battlefield, the Wolf will momentarily be 0/0. By the time state-based actions are checked, it will be 1/1, so it will remain on the battlefield.")
    }
}
