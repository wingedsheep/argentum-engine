package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DirtyWererat = card("Dirty Wererat") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rat Minion"
    power = 2
    toughness = 3
    oracleText = "{B}, Discard a card: Regenerate this creature.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +2/+2 " +
        "and can't block."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.DiscardCard)
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = CantBlock(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97d15534-310f-4f9d-be0d-59b0ed8a5f53.jpg?1783945247"
    }
}
