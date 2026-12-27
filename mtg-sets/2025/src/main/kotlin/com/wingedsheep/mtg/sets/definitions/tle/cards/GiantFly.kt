package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GiantFly = card("Giant Fly") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever you sacrifice another permanent, this creature gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.sacrificesAnother(GameObjectFilter.Permanent)
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Alfonso Santano"
        flavorText = "Large carcasses lead to large flies. Large flies lead to large problems."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/686e3587-6f0a-4648-99e0-3dae9cdda3de.jpg?1783904825"
    }
}
