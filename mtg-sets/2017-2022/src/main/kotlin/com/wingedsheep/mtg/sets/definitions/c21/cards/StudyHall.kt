package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StudyHall = card("Study Hall") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}, {T}: Add one mana of any color. When you spend this mana to cast your commander, scry X, " +
        "where X is the number of times it's been cast from the command zone this game."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddManaOfChoice(
            riders = setOf(ManaSpellRider.TriggersWhenSpent(
                GameObjectFilter.Any.commander().ownedByYou(),
                Patterns.Library.scry(DynamicAmounts.commanderCastCount(EffectTarget.TriggeringEntity)),
            )),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Andreas Rocha"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3de9859-98b6-4efe-847a-43bac5b1ef9f.jpg?1783927583"
    }
}
