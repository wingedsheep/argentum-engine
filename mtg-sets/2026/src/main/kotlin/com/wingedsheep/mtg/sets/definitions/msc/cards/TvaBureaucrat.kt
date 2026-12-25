package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TvaBureaucrat = card("TVA Bureaucrat") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "Whenever you cast a noncreature spell, this creature gets +1/+0 until end of turn and can't be " +
        "blocked this turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "761"
        artist = "Nino Is"
        flavorText = "\"Time is chaos. We supply order.\"\n—Mobius M. Mobius"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62da11c2-e37d-46e9-b225-ba864b7f2c11.jpg?1783903026"
    }
}
