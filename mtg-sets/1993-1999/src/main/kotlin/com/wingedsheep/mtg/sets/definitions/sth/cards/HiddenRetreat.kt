package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HiddenRetreat = card("Hidden Retreat") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Put a card from your hand on top of your library: Prevent all damage that would be dealt by " +
        "target instant or sorcery spell this turn."

    activatedAbility {
        cost = Costs.PutFromHandOnTopOfLibrary()
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.PreventAllDamageDealtBy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Terese Nielsen"
        flavorText = "After an hour in the hidey-hole, Squee seriously pondered the advantages of danger over boredom."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5be86f1f-c85a-4396-aa16-a39fbf493c96.jpg?1783946574"
        ruling("2004-10-04", "This can be used on damage to a creature, player, or planeswalker.")
        ruling("2004-10-04", "This can be used on instant or sorcery spells on the stack, but not on abilities.")
    }
}
