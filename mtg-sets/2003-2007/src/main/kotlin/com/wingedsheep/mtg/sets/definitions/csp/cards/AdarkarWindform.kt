package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AdarkarWindform = card("Adarkar Windform") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Illusion"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "{1}{S}: Target creature loses flying until end of turn. ({S} can be paid with one mana from a snow source.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{S}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveKeyword(Keyword.FLYING, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Randy Gallegos"
        flavorText = "Terisiare has only two kinds of weather: cold and weird."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c18bce4a-9afb-4b91-bc9a-d62634b0f8dd.jpg?1783943364"
    }
}
