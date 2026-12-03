package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Victory's Herald
 * {3}{W}{W}{W}
 * Creature — Angel
 * 4/4
 * Flying
 * Whenever this creature attacks, attacking creatures gain flying and lifelink until end of turn.
 */
val VictorysHerald = card("Victory's Herald") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\nWhenever this creature attacks, attacking creatures gain flying and lifelink " +
        "until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking()),
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "rk post"
        flavorText = "The corruption stirred the heavens above, awaking a shining champion."
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac76f857-faf6-482d-a82e-7ff681f8007b.jpg?1783941390"
    }
}
