package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FendOff = card("Fend Off") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all combat damage that would be dealt by target creature this turn.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(t, direction = PreventionDirection.FromTarget, combatOnly = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7"
        artist = "Paolo Parente"
        flavorText = "The best defense is to not get hit."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a64d7a33-986d-45ad-8662-7bca80d3628d.jpg?1783946085"
        ruling("2008-10-01", "Cycling is an activated ability. Effects that interact with activated abilities (such as Stifle or Rings of Brighthearth) will interact with cycling. Effects that interact with spells (such as Remove Soul or Faerie Tauntings) will not.")
    }
}
