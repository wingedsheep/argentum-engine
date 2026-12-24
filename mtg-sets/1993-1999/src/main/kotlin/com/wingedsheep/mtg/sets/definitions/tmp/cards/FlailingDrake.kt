package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlailingDrake = card("Flailing Drake") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature blocks or becomes blocked by a creature, that creature gets +1/+1 until " +
        "end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "227"
        artist = "Heather Hudson"
        flavorText = "Too many choices will always distract a greedy beast."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43d246ac-1ca5-4c55-856c-4a83a4d638ab.jpg?1783946619"
    }
}
