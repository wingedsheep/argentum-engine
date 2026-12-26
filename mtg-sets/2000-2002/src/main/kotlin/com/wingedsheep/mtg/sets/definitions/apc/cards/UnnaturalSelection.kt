package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnnaturalSelection = card("Unnatural Selection") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{1}: Choose a creature type other than Wall. Target creature becomes that type until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeCreatureType(target = t, excludedTypes = listOf("Wall"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Kev Walker"
        flavorText = "What nature makes, magic can modify."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c575e2cb-3990-4c73-b81c-e16311ec6bbb.jpg?1783945352"
        ruling("2004-10-04", "You must choose a creature type that already exists in Magic.")
    }
}
