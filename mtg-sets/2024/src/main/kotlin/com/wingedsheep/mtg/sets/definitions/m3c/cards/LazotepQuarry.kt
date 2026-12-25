package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LazotepQuarry = card("Lazotep Quarry") {
    colorIdentity = ""
    typeLine = "Land — Desert"
    oracleText = "{T}: Add {C}.\n" +
        "{T}, Sacrifice a creature: Add one mana of any color.\n" +
        "{X}{2}, {T}, Sacrifice a Desert: Exile target creature card with mana value X from your " +
        "graveyard. Create a token that's a copy of it, except it's a 4/4 black Zombie. Activate only as a " +
        "sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Desert")))
        val t = target(TargetFilter.CreatureInYourGraveyard.manaValueEqualsX())
        effect = Effects.Exile(t) then Effects.CreateTokenCopyOfTarget(
            target = t,
            overridePower = 4,
            overrideToughness = 4,
            overrideColors = setOf(Color.BLACK),
            overrideSubtypes = setOf(Subtype.ZOMBIE),
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Sam Burley"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff73b7f3-62f3-4a05-b439-bae2d0f63d2f.jpg?1783911415"
        ruling("2024-06-07", "If the copied card has {X} in its mana cost, {X} is 0.")
        ruling("2024-06-07", "If a card copied by the token had any \"when [this creature] enters the battlefield\" abilities, the token also has those abilities and will trigger them when it's created. Similarly, any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities that the token has copied will also work.")
        ruling("2024-06-07", "Except for the listed exceptions, the token created by Lazotep Quarry's last ability copies exactly what was printed on the original card and nothing else. It doesn't copy any information about the object that card was before it was put into your graveyard.")
        ruling("2024-06-07", "The token is a Zombie instead of its other creature types, and it's black instead of its other colors. These are copiable values of the token that other effects may copy.")
    }
}
