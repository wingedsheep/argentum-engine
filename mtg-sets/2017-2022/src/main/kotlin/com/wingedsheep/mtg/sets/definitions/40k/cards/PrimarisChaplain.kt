package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimarisChaplain = card("Primaris Chaplain") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Astartes Cleric"
    power = 3
    toughness = 3
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end of " +
        "turn.)\n" +
        "Rosarius — Whenever this creature attacks, it gains indestructible until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter(GameObjectFilter.Creature.youControl().attacking(), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Diego Gisbert"
        flavorText = "Every kill is a sacrament of the Emperor's glory."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b7cb578-968c-408b-b58a-8f38cfc7696b.jpg?1783920838"
    }
}
