package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ThunderhawkGunship = card("Thunderhawk Gunship") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "When this Vehicle enters, create two 2/2 white Astartes Warrior creature tokens with vigilance.\n" +
        "Whenever this Vehicle attacks, attacking creatures you control gain flying until end of turn.\n" +
        "Crew 2"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Astartes", "Warrior"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.VIGILANCE),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/2077e1c1-744b-4379-b4ab-220642873c2d.jpg?1783920668"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.grantKeywordToAll(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl().attacking()))
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6790720a-e1f3-4533-acd8-b002c8e91929.jpg?1783920811"
    }
}
