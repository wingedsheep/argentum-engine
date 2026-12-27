package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Llanowar Reborn — Future Sight #171
 * Land
 *
 * This land enters tapped.
 * {T}: Add {G}.
 * Graft 1
 *
 * Graft (CR 702.58) on a noncreature: the counter does nothing for the land itself until it is moved.
 */
val LlanowarReborn = card("Llanowar Reborn") {
    manaCost = ""
    colorIdentity = "G"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {G}.\n" +
        "Graft 1 (This land enters with a +1/+1 counter on it. Whenever a creature enters, you may move " +
        "a +1/+1 counter from this land onto it.)"

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    graft(1)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "171"
        artist = "Philip Straub"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04d07c6b-1afa-4321-b4f9-f22e81a0b818.jpg?1783943090"
        ruling("2007-05-01", "The +1/+1 counter won't affect Llanowar Reborn in any way unless another effect turns it into a creature.")
    }
}
