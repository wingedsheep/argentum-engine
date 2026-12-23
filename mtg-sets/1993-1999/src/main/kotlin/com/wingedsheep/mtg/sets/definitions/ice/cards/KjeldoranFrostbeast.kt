package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KjeldoranFrostbeast = card("Kjeldoran Frostbeast") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Elemental Beast"
    power = 2
    toughness = 4
    oracleText = "At end of combat, destroy all creatures blocking or blocked by this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        effect = Effects.DestroyCreaturesBlockingOrBlockedBySource()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "296"
        artist = "Mark Poole"
        flavorText = "\"Two of my Warriors found that the creature was dangerous not only in combat, but also in simple proximity.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fccb1d0-b324-4780-bb9e-4533240da06d.jpg?1783947465"
        ruling("2009-10-01", "Kjeldoran Frostbeast’s ability triggers only if it’s still on the battlefield when the end of combat step begins (after the combat damage step). For example, if it blocks a 7/7 creature and is destroyed, its ability won’t trigger at all. The 7/7 will remain on the battlefield.")
        ruling("2009-10-01", "Its ability will destroy all creatures it’s currently blocking or blocked by, not necessarily the creatures it had blocked or become blocked by during that combat phase. For example, if Kjeldoran Frostbeast is dealt lethal combat damage and regenerates, it’s removed from combat. Its ability will trigger at end of combat, but since it’s no longer blocking or blocked by any creatures, the ability won’t do anything.")
    }
}
