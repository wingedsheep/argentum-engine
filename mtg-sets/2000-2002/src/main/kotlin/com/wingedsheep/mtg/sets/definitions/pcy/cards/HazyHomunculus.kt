package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

val HazyHomunculus = card("Hazy Homunculus") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Homunculus Illusion"
    power = 1
    toughness = 1
    oracleText = "This creature can't be blocked as long as defending player controls an untapped land."

    staticAbility {
        condition = Exists(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land.untapped())
        ability = CantBeBlocked()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Anthony S. Waters"
        flavorText = "They hide in dreams and whispers and faraway thoughts."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f87489f2-82b7-4be6-80ae-3d5955d5ed92.jpg?1783945791"
    }
}
