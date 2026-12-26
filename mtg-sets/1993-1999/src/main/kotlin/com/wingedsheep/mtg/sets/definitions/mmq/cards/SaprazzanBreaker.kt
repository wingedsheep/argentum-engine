package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaprazzanBreaker = card("Saprazzan Breaker") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "{U}: Mill a card. If a land card was milled this way, this creature can't be blocked this turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Pipeline {
            val milled = mill(1)
            run(Effects.If(
                Conditions.CollectionContainsMatch(milled, GameObjectFilter.Land),
                then = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2de7bf0f-5ad5-467b-ad80-28517951bbe1.jpg?1783945962"
    }
}
