package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShowerOfSparks = card("Shower of Sparks") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Shower of Sparks deals 1 damage to target creature and 1 damage to target player or planeswalker."

    spell {
        val creature = target(TargetFilter.Creature)
        val player = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(1, creature) then Effects.DealDamage(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "217"
        artist = "Christopher Moeller"
        flavorText = "The viashino had learned how to operate the rig through trial and error—mostly error."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54428999-a83d-40a5-9753-dfefdf705a9e.jpg?1783946324"
        ruling("2004-10-04", "If the creature leaves the battlefield before this resolves, it still damages the player.")
    }
}
