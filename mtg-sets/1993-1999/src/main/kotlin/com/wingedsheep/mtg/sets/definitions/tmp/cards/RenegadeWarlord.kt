package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RenegadeWarlord = card("Renegade Warlord") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "Whenever this creature attacks, each other attacking creature gets +1/+0 until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(
            1, 0, GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "197"
        artist = "Ron Spencer"
        flavorText = "\"His tongue must be honey, the way he gathers ants to fight with him.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a69ea676-60ba-4807-bc9b-976bf5666485.jpg?1783946625"
    }
}
