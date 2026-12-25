package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val LaForgePerceptiveEngineer = card("La Forge, Perceptive Engineer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 4
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "{T}: Add {U}. Spend this mana only to cast an artifact spell."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(
            Color.BLUE, restriction = ManaRestriction.AllOf(listOf(
                ManaRestriction.SpellsOnly,
                ManaRestriction.CannotCastSpellsOtherThan(setOf(CardType.ARTIFACT))
            ))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Elizabeth Peiró"
        flavorText = "\"Captain, the sensor sweep is fine, but my VISOR is picking up some disturbing fluctuations in the dilithium crystal matrix.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2412446-ddff-40fa-b180-9385c691a9fd.jpg?1785981065"
    }
}
