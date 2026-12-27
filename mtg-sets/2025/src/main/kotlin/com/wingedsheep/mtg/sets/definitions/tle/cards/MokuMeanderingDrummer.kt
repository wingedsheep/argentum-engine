package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MokuMeanderingDrummer = card("Moku, Meandering Drummer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Bard Ally"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a noncreature spell, you may pay {1}. If you do, Moku gets +2/+1 and creatures " +
        "you control gain haste until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.MayPay(ManaCost.parse("{1}"),
            Effects.ModifyStats(2, 1, EffectTarget.Self) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.youControl()),
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "ikeda_cpt"
        flavorText = "Moku marches to the beat of a different drum."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4144eca9-13c0-41a7-810b-8f30813945d0.jpg?1783904818"
    }
}
