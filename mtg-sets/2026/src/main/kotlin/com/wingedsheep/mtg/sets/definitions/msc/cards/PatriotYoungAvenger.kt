package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PatriotYoungAvenger = card("Patriot, Young Avenger") {
    manaCost = "{2}{R/W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 2
    oracleText = "Prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn.)\n" +
        "As long as Patriot is equipped, other creatures you control get +1/+0."

    prowess()

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter.OtherCreaturesYouControl)
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "570"
        artist = "Aniekan Udofia"
        flavorText = "\"I wear this uniform out of respect for Captain America . . . Isaiah Bradley, my grandfather.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea0705fd-5446-4960-8afc-ba005f006727.jpg?1783903095"
    }
}
