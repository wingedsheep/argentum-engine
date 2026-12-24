package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Paradise Plume
 * {4}
 * Artifact
 *
 * As this artifact enters, choose a color.
 * Whenever a player casts a spell of the chosen color, you may gain 1 life.
 * {T}: Add one mana of the chosen color.
 */
val ParadisePlume = card("Paradise Plume") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a color.\n" +
        "Whenever a player casts a spell of the chosen color, you may gain 1 life.\n" +
        "{T}: Add one mana of the chosen color."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.sharingChosenColorWithSource())
        optional = true
        effect = Effects.GainLife(1)
        description = "Whenever a player casts a spell of the chosen color, you may gain 1 life."
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChosenColor()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "260"
        artist = "Wayne England"
        flavorText = "A last wisp of paradise in a fallen world."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1205ac7e-4d4e-4849-b3ae-1e4e0558fd96.jpg?1783943197"
        ruling("2021-03-19", "If there's somehow no color chosen for Paradise Plume, its middle ability can't trigger and its last ability produces no mana. The former doesn't trigger when colorless spells are cast and the latter doesn't produce colorless mana.")
    }
}
