package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherGale = card("Aether Gale") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return six target nonland permanents to their owners' hands."

    spell {
        targets(TargetFilter.NonlandPermanent, count = 6)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Jack Wang"
        flavorText = "The militia formed up in the central plaza awaiting the onslaught, but the giants never quite made it."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1ae3672-8361-4bdb-979a-75dd909d77ba.jpg?1783938872"
        ruling("2014-11-07", "You must choose six different legal targets in order to cast Aether Gale. If some, but not all, of those targets become illegal before Aether Gale resolves, the remaining legal targets will be put into their owners' hands.")
    }
}
