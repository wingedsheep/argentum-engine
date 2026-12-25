package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoliathMassManipulator = card("Goliath, Mass Manipulator") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 2
    toughness = 2
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Power-up — {4}{G}: Put two +1/+1 counters on Goliath. Then draw a card for each creature you " +
        "control with power 4 or greater. (Activate each power-up ability only once. Reduce the cost by " +
        "his mana cost if he entered this turn.)"

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{4}{G}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().powerAtLeast(4)).count())
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "766"
        artist = "Björn Barends"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78216454-a0d5-4b4d-bd72-b96c742202b4.jpg?1783903023"
    }
}
