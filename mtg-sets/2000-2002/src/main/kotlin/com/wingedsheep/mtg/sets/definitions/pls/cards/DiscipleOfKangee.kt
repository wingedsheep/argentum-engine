package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DiscipleOfKangee = card("Disciple of Kangee") {
    manaCost = "{2}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{U}, {T}: Target creature gains flying and becomes blue until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature) then
            Effects.ChangeColor(creature, setOf(Color.BLUE))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Wayne England"
        flavorText = "When no birds are available, Kangee's disciples fill the sky with anything that's willing to fight."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e268fe16-070b-4b78-9793-59755edb2fd5.jpg?1783945631"
    }
}
