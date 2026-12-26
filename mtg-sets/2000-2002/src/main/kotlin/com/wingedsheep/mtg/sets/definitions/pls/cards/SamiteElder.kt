package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SamiteElder = card("Samite Elder") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "{T}: Choose target permanent you control. Creatures you control gain protection from each of that " +
        "permanent's colors until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter.PermanentYouControl)
        effect = Effects.ForEachColorOf(
            permanent,
            Effects.ForEachInGroup(
                GroupFilter.AllCreaturesYouControl,
                Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3c5dccc-2a48-4dcc-a796-fa6fdc11a14e.jpg?1783945628"
        ruling("2004-10-04", "If the color of that permanent changes after the ability takes effect, the color of protection that was granted does not change.")
        ruling("2004-10-04", "The color is determined on resolution.")
    }
}
