package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider

val AnimalAttendant = card("Animal Attendant") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Citizen"
    power = 2
    toughness = 2
    oracleText = "{T}: Add one mana of any color. If that mana is spent to cast a non-Human creature spell, that " +
        "creature enters with an additional +1/+1 counter on it."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            riders = setOf(ManaSpellRider.EntersWithCountersWhenSpent(GameObjectFilter.Creature.notSubtype(Subtype.HUMAN)))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Phima"
        flavorText = "Despite a lack of funds, the elderly zookeeper tried his very best to care for his animals."
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3e6ff4d-bf7d-488f-a02f-f40e7f8761ca.jpg?1783904817"
    }
}
