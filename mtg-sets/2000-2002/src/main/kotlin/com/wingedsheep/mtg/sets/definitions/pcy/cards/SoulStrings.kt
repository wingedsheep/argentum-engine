package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulStrings = card("Soul Strings") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return two target creature cards from your graveyard to your hand unless any player pays {X}."

    spell {
        val creatures = targets(TargetFilter.CreatureInYourGraveyard, 2)
        effect = Effects.UnlessAnyPlayerPays(
            Costs.pay.Mana("{X}"),
            Effects.ForEachTargetOf(creatures, Effects.ReturnToHandFromGraveyard(EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Daren Bader"
        flavorText = "Everyone is manipulated. It's just more obvious with the dead."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e34f9d1b-a89a-439f-8aa9-b96a1bf892eb.jpg?1783945781"
        ruling("2004-10-04", "Each player gets the option to pay when this spell resolves.")
    }
}
