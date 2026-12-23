package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DwarvenPony = card("Dwarven Pony") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Horse"
    power = 1
    toughness = 1
    oracleText = "{1}{R}, {T}: Target Dwarf creature gains mountainwalk until end of turn. (It can't be blocked as " +
        "long as defending player controls a Mountain.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val dwarf = target(TargetFilter.Creature.withSubtype(Subtype.DWARF))
        effect = Effects.GrantKeyword(Keyword.MOUNTAINWALK, dwarf)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Margaret Organ-Kean"
        flavorText = "\"I hear Halina's got a pony that can count to six—and likes to eat meat.\"\n—Chandler"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53a3019f-0b27-4ba3-be4c-73ed50eb9514.jpg?1783947285"
    }
}
