package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ChocoboKnights = card("Chocobo Knights") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Whenever you attack, creatures you control with counters on them gain double strike until end of " +
        "turn."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Patterns.Group.grantKeywordToAll(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Néstor Ossandón Leal"
        flavorText = "Only a select few can become Chocobo Knights. You have to be a skilled rider or achieve some combat merit to become one."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e874e435-7ade-4299-9803-1358c0f07a8f.jpg?1783906370"
    }
}
