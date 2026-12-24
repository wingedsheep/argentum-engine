package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoggCannon = card("Mogg Cannon") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Target creature you control gets +1/+0 and gains flying until end of turn. Destroy that " +
        "creature at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(1, 0, t) then
            Effects.GrantKeyword(Keyword.FLYING, t) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                watchedTarget = t,
                effect = Effects.Destroy(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "298"
        artist = "Mike Raabe"
        flavorText = "Moggs never volunteer for anything twice."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ee64a77-5308-45c7-b865-400820968c74.jpg?1783946602"
    }
}
