package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BabaLysagaNightWitch = card("Baba Lysaga, Night Witch") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Warlock"
    power = 3
    toughness = 3
    oracleText = "{T}, Sacrifice up to three permanents: If there were three or more card types among the " +
        "sacrificed permanents, each opponent loses 3 life, you gain 3 life, and you draw three cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificePermanents(GameObjectFilter.Permanent, minCount = 0, maxCount = 3))
        effect = Effects.Pipeline {
            val offered = gather(CardSource.SacrificedThisWay)
            run(Effects.If(Conditions.CompareAmounts(DynamicAmounts.distinctCardTypesIn(offered), ComparisonOperator.GTE, DynamicAmounts.fixed(3)), Effects.LoseLife(3, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(3) then Effects.DrawCards(3)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "266"
        artist = "Slawomir Maniak"
        flavorText = "Better the cold night than her warm hospitality."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ef42c3f-f22e-4e99-adb0-9e8f8d442347.jpg?1783922697"
        ruling("2022-06-10", "You may sacrifice permanents that aren't different card types to pay the cost of Baba Lysaga's activated ability, but if you do, it will have no effect.")
        ruling("2022-06-10", "Check the types of those permanents as they last existed on the battlefield to see if there were three or more card types among the sacrificed permanents.")
    }
}
