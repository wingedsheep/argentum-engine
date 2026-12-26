package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Lunge = card("Lunge") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Lunge deals 2 damage to target creature and 2 damage to target player or planeswalker."

    spell {
        val creature = target(TargetFilter.Creature)
        val recipient = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, creature) then Effects.DealDamage(2, recipient)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "203"
        artist = "Dan Frazier"
        flavorText = "Cho-Arrim righteousness was no match for Benalish combat training."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9e43349-429c-43f7-b808-c4bf37370a9f.jpg?1783945937"
    }
}
