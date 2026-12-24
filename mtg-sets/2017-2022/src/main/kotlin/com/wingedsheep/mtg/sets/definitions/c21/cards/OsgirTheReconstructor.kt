package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OsgirTheReconstructor = card("Osgir, the Reconstructor") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Giant Artificer"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "{1}, Sacrifice an artifact: Target creature you control gets +2/+0 until end of turn.\n" +
        "{X}, {T}, Exile an artifact card with mana value X from your graveyard: Create two tokens that " +
        "are copies of the exiled card. Activate only as a sorcery."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Artifact))
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(2, 0, t)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{X}"), Costs.Tap,
            Costs.ExileFromGraveyard(1, GameObjectFilter.Artifact.manaValueEqualsX()),
        )
        effect = Effects.CreateTokenCopyOfTarget(EffectTarget.ExiledAsCost(), count = 2)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5815fe6e-e26b-4918-a090-55d6442722c1.jpg?1783927612"
    }
}
