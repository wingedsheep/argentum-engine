package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IronManModernMarvel = card("Iron Man, Modern Marvel") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Other artifact creatures you control get +1/+1.\n" +
        "Whenever Iron Man attacks, if you control another artifact creature, draw a card."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouControl(GameObjectFilter.ArtifactCreature, excludeSelf = true)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "830"
        artist = "Milivoj Ćeran"
        flavorText = "\"Technology is iterative. I'm always better than ever.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32df31b8-21cd-4872-a775-2144074e6a73.jpg?1783903000"
    }
}
