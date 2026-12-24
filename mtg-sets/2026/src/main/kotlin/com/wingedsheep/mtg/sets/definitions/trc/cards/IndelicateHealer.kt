package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IndelicateHealer = card("Indelicate Healer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Klingon Warrior Doctor"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature or another Klingon or Warrior you control enters, creatures you control " +
        "gain lifelink until end of turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another((GameObjectFilter.Creature.youControl().withSubtype("Klingon") or GameObjectFilter.Creature.youControl().withSubtype("Warrior"))).enters())
        effect = Patterns.Group.grantKeywordToAll(Keyword.LIFELINK, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Monztre"
        flavorText = "Klingon healers are admired for their efficiency and feared for their bedside manner."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39da1e17-d5d1-4252-bdd7-42e6541e6ab6.jpg?1793196875"
        ruling("2026-10-07", "Multiple instances of lifelink are redundant.")
    }
}
