package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DiamondFaerie = card("Diamond Faerie") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Snow Creature — Faerie"
    oracleText = "Flying\n" +
        "{1}{S}: Snow creatures you control get +1/+1 until end of turn. ({S} can be paid with one mana from a " +
        "snow source.)"
    power = 3
    toughness = 3

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{S}")
        effect = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter(GameObjectFilter.Creature.snow().youControl()))
        description = "{1}{S}: Snow creatures you control get +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Heather Hudson"
        flavorText = "\"That such delicate creatures could become so powerful in the embrace of winter is yet more " +
            "proof that I am right.\"\n—Heidar, Rimewind master"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0072cf13-284b-4fb8-ab2c-b2e15388a30a.jpg?1783943324"
    }
}
