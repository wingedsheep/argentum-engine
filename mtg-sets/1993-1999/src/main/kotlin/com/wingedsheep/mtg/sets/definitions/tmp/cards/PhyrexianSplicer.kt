package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PhyrexianSplicer = card("Phyrexian Splicer") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Choose flying, first strike, trample, or shadow: Until end of turn, target creature " +
        "with the chosen ability loses it and another target creature gains it."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Modal(
            modes = listOf(Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.TRAMPLE, Keyword.SHADOW).map { keyword ->
                mode("Choose ${keyword.displayName.lowercase()}") {
                    val donor = target(TargetFilter.Creature.withKeyword(keyword))
                    val recipient = target(TargetFilter.Creature.otherThan(donor))
                    effect = Effects.RemoveKeyword(keyword, donor) then Effects.GrantKeyword(keyword, recipient)
                }
            },
            countsAsModalSpell = false
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "303"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1e9061a-b9e6-49ec-bc7e-c18557da9fd5.jpg?1783946601"
        ruling("2004-10-04", "If the target which is having the ability removed does not have that ability during the resolution of this effect, then this effect still grants the chosen ability. The reason is that the second target is still legal even if the first one is not.")
    }
}
