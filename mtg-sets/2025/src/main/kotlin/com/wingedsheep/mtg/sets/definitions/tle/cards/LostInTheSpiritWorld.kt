package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LostInTheSpiritWorld = card("Lost in the Spirit World") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return up to one target creature to its owner's hand. Create a 1/1 colorless Spirit creature token " +
        "with \"This token can't block or be blocked by non-Spirit creatures.\""

    spell {
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.ReturnToHand(t) then Effects.CreateToken(
            1, 1, emptySet(), setOf("Spirit"), name = "Spirit",
            imageUri = "https://cards.scryfall.io/normal/front/f/5/f59eba51-458a-40e0-b754-999f91d5d839.jpg?1764117653",
            staticAbilities = listOf(
                CantBeBlockedExceptBy(blockerFilter = GameObjectFilter.Creature.withSubtype("Spirit")),
                CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withSubtype("Spirit"))
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "224"
        artist = "Shahab Alizadeh"
        flavorText = "A place of infinite wonders and endless perils."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88745474-d8e7-407e-80df-02541ad1ab0b.jpg?1783904783"
    }
}
