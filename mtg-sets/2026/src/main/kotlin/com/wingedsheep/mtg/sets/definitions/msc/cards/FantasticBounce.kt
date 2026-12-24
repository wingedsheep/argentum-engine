package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FantasticBounce = card("Fantastic Bounce") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "This spell costs {2} less to cast if it targets a tapped creature.\n" +
        "Return target nonland permanent to its owner's hand.\n" +
        "Draw a card."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(2, GameObjectFilter.Creature.tapped())
            )
        )
    }

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.ReturnToHand(t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "620"
        artist = "Thomas Chamberlain-Keen"
        flavorText = "\"I don't know if I'd call that 'an equal and opposite reaction,' but it sure was fun to watch!\"\n—Invisible Woman, Sue Storm"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/715ccf9c-5f3b-49b7-a8c3-704cd5fb7731.jpg?1783903074"
    }
}
