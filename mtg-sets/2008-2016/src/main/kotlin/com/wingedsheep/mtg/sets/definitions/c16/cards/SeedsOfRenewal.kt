package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeedsOfRenewal = card("Seeds of Renewal") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Undaunted (This spell costs {1} less to cast for each opponent.)\n" +
        "Return up to two target cards from your graveyard to your hand. Exile Seeds of Renewal."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.playerCount()),
            ),
        )
    }

    spell {
        targets(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD), count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.Move(EffectTarget.ContextTarget(0), Zone.HAND))
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba13b3ba-c36e-4c79-aaa6-2c2619a2d999.jpg?1783937086"
        ruling("2016-11-08", "Causing an opponent to lose the game after you've announced that you're casting a spell with undaunted and determined its total cost won't cause you to have to pay more mana.")
        ruling("2016-11-08", "If each target is illegal as Seeds of Renewal resolves, Seeds of Renewal doesn't resolve and is put into its owner's graveyard. It's not exiled.")
        ruling("2016-11-08", "Effects that reduce what you pay to cast a spell don't affect its mana value.")
        ruling("2016-11-08", "If one target becomes illegal before Seeds of Renewal resolves, you'll still return the legal target from your graveyard to your hand.")
    }
}
