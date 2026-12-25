package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CalamityOfTheTitans = card("Calamity of the Titans") {
    manaCost = "{4}{C}{C}"
    colorIdentity = ""
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, reveal a colorless creature card from your hand.\n" +
        "Exile each creature and planeswalker with mana value less than the revealed card's mana value."

    additionalCost(Costs.additional.RevealFromHand(GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsColorless)))

    spell {
        effect = Effects.Pipeline {
            val limit = DynamicAmounts.manaValueOf(EffectTarget.RevealedAsCost())
            val targets = gather(CardSource.BattlefieldMatching(
                filter = (GameObjectFilter.Creature or GameObjectFilter.Planeswalker).manaValueAtMostDynamic(limit - 1)
            ))
            exile(targets)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "713"
        artist = "Svetlin Velinov"
        flavorText = "To the Zendikari, an apocalypse. To the Eldrazi, a day like any other."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/839a3a89-a87e-4108-87c5-74f656a6249f.jpg?1783915488"
        ruling("2023-07-28", "The colorless creature card you reveal doesn't have to still be in your hand as Calamity of the Titans resolves. If it's not, use its mana value as it last existed in your hand.")
        ruling("2023-07-28", "The colorless creature card stays revealed until Calamity of the Titans leaves the stack.")
    }
}
