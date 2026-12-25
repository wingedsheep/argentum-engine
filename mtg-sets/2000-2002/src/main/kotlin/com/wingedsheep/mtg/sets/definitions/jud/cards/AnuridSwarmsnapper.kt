package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AnuridSwarmsnapper = card("Anurid Swarmsnapper") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog Beast"
    power = 1
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "{1}{G}: This creature can block an additional creature this turn."

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.GrantStaticAbility(
            CanBlockAdditionalForCreatureGroup(filter = GroupFilter.source()),
            EffectTarget.Self,
            gainsAbility = false,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3636a9f8-d1d7-4452-8a53-788b514fdb97.jpg"
    }
}
