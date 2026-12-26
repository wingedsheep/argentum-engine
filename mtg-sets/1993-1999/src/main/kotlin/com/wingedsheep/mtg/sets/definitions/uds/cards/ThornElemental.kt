package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked

val ThornElemental = card("Thorn Elemental") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 7
    oracleText = "You may have this creature assign its combat damage as though it weren't blocked."

    staticAbility {
        ability = AssignCombatDamageAsUnblocked()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "rk post"
        flavorText = "Rain from this storm leaves you pinned to the ground like an insect."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/971d4b0d-fe3e-46f5-86df-3fbac6b900b0.jpg?1783946059"
        ruling("2018-04-27", "You can decide to assign damage to the defending player or planeswalker even if the blocking creature has protection from green or damage preventing effects on it.")
        ruling("2018-04-27", "When assigning combat damage, you choose whether you want to assign all damage to blocking creatures, or if you want to assign all of it to the player or planeswalker this creature is attacking. You can’t split the damage assignment between them.")
        ruling("2018-04-27", "If blocked by a creature with banding, the defending player decides whether or not the damage is assigned “as though it weren’t blocked”.")
    }
}
