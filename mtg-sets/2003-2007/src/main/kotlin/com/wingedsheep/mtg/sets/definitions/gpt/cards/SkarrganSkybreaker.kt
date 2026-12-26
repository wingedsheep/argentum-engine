package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SkarrganSkybreaker = card("Skarrgan Skybreaker") {
    manaCost = "{4}{R}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Giant Shaman"
    power = 3
    toughness = 3
    oracleText = "Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with three +1/+1 counters on it.)\n" +
        "{1}, Sacrifice this creature: It deals damage equal to its power to any target."

    replacementEffect(Patterns.Mechanic.bloodthirst(3))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Dan Murayama Scott"
        flavorText = "\"The sky isn't falling—it's being thrown at us!\"\n—Otak, Tin Street shopkeep"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d24d84e-09ec-4300-914b-1a540e300692.jpg"
    }
}
