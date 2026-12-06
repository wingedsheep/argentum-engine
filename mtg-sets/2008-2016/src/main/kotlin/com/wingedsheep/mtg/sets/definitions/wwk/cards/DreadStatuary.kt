package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dread Statuary
 * Land
 *
 * {T}: Add {C}.
 * {4}: This land becomes a 4/2 Golem artifact creature until end of turn. It's still a land.
 */
val DreadStatuary = card("Dread Statuary") {
    typeLine = "Land"
    colorIdentity = ""
    oracleText = "{T}: Add {C}.\n" +
        "{4}: This land becomes a 4/2 Golem artifact creature until end of turn. It's still a land."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 4,
            toughness = 2,
            creatureTypes = setOf(Subtype.GOLEM.value),
            addTypes = setOf(CardType.ARTIFACT.name),
            duration = Duration.EndOfTurn,
        )
        description = "{4}: This land becomes a 4/2 Golem artifact creature until end of turn. " +
            "It's still a land."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6814d15f-e7a5-4a73-9adc-88a1a4dec6cc.jpg?1783942037"
    }
}
