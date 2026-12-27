package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SummoningStation = card("Summoning Station") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Create a 2/2 colorless Pincher creature token.\n" +
        "Whenever an artifact is put into a graveyard from the battlefield, you may untap this artifact."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateToken(2, 2, creatureTypes = setOf("Pincher"))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).dies()
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Stephen Tappin"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8072944-268a-41e0-a1d8-9fe33e964bff.jpg?1783944372"
    }
}
