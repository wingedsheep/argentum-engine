package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ReveilleSquad = card("Reveille Squad") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more creatures attack you, if this creature is untapped, you may untap all " +
        "creatures you control."

    triggeredAbility {
        trigger = Triggers.you.isAttacked()
        interveningIf = Conditions.SourceIsUntapped
        effect = Effects.May(Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "\"To arms! To arms! The Lion roars!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f6385bb-18f9-461b-b541-3c2a5e59189b.jpg?1783945795"
    }
}
