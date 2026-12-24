package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChimericSphere = card("Chimeric Sphere") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}: Until end of turn, this artifact becomes a 2/1 Construct artifact creature with flying.\n" +
        "{2}: Until end of turn, this artifact becomes a 3/2 Construct artifact creature and loses flying."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            power = 2, toughness = 1, creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.FLYING)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            power = 3, toughness = 2, creatureTypes = setOf("Construct")
        ) then Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc96857c-b38e-4614-9838-cacd3700e3ee.jpg?1783946715"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2008-04-01", "If the first ability is activated and resolves, then the second ability is activated and resolves, Chimeric Sphere will be a 3/2 creature. It won’t have flying.")
    }
}
