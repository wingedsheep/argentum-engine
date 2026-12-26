package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CentaurGarden = card("Centaur Garden") {
    colorIdentity = "G"
    typeLine = "Land"
    oracleText = "{T}: Add {G}. This land deals 1 damage to you.\n" +
        "Threshold — {G}, {T}, Sacrifice this land: Target creature gets +3/+3 until end of turn. Activate " +
        "only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "316"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca041d5e-c65f-4e7e-ae4f-9c748a069aa3.jpg?1783945199"
    }
}
