package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Darksteel Juggernaut
 * {5}
 * Artifact Creature — Juggernaut
 * * / *
 * Indestructible
 * Darksteel Juggernaut's power and toughness are each equal to the number of artifacts you control.
 * This creature attacks each combat if able.
 *
 * The characteristic-defining P/T counts every artifact you control — itself included.
 */
val DarksteelJuggernaut = card("Darksteel Juggernaut") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    oracleText = "Indestructible\n" +
        "Darksteel Juggernaut's power and toughness are each equal to the number of artifacts you control.\n" +
        "This creature attacks each combat if able."

    dynamicStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count())

    keywords(Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Randis Albion"
        flavorText = "One part unstoppable force, one part immovable object."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed1f540f-0d51-4e32-a4f9-c8977834572a.jpg?1783941710"
    }
}
