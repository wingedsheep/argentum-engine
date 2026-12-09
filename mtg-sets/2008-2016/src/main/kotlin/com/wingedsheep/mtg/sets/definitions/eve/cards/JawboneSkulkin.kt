package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Jawbone Skulkin
 * {1}
 * Artifact Creature — Scarecrow
 * 1/1
 * {2}: Target red creature gains haste until end of turn.
 */
val JawboneSkulkin = card("Jawbone Skulkin") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 1
    toughness = 1
    oracleText = "{2}: Target red creature gains haste until end of turn."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val creature = target(TargetFilter.Creature.withColor(Color.RED))
        effect = Effects.GrantKeyword(Keyword.HASTE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "170"
        artist = "Jeff Easley"
        flavorText = "\"Ah, skull of shrew—a very potent substance. In powdered form, it gives thrice the zing " +
            "of noggle hoof pulp.\"\n—Boghald, Barrenton medic"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a88f807-96ce-432f-aaf5-d0097d234a4b.jpg"
    }
}
