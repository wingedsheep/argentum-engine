package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WolfsbaneHighlandHero = card("Wolfsbane, Highland Hero") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Werewolf Hero"
    power = 2
    toughness = 2
    oracleText = "Trample (This creature can deal excess combat damage to the player she's attacking.)\n" +
        "{2}{G}: Wolfsbane gets +2/+2 until end of turn. Activate only once each turn."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "767"
        artist = "rk post"
        flavorText = "\"Life's so much simpler as a wolf. Sometimes I wish I could stay that way forever.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81c604fd-9e3e-4527-9ed8-2fdeaabf0870.jpg?1783903023"
    }
}
