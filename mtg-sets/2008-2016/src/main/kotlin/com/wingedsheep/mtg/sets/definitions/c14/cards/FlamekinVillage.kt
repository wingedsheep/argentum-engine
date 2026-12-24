package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlamekinVillage = card("Flamekin Village") {
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "As this land enters, you may reveal an Elemental card from your hand. If you don't, this land " +
        "enters tapped.\n" +
        "{T}: Add {R}.\n" +
        "{R}, {T}: Target creature gains haste until end of turn."

    replacementEffect(
        OnEnterRun(
            Effects.MayRevealCardFromHand(
                filter = GameObjectFilter.Any.withSubtype("Elemental"),
                otherwise = Effects.EnterTapped(),
            )
        )
    )

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.HASTE, creature)
        description = "{R}, {T}: Target creature gains haste until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88d589b9-2da2-4323-ae9d-086a6d5ab2bf.jpg?1783938861"
    }
}
