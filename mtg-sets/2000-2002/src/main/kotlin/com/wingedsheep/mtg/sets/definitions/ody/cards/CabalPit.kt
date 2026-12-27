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

val CabalPit = card("Cabal Pit") {
    colorIdentity = "B"
    typeLine = "Land"
    oracleText = "{T}: Add {B}. This land deals 1 damage to you.\n" +
        "Threshold — {B}, {T}, Sacrifice this land: Target creature gets -2/-2 until end of turn. Activate " +
        "only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-2, -2, t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "315"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/848d686a-e2f7-488d-947f-a555099b74b1.jpg?1783945200"
    }
}
