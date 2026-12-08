package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Giltspire Avenger
 * {G}{W}{U}
 * Creature — Human Soldier
 * 2/2
 * Exalted
 * {T}: Destroy target creature that dealt damage to you this turn.
 */
val GiltspireAvenger = card("Giltspire Avenger") {
    manaCost = "{G}{W}{U}"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 " +
        "until end of turn.)\n{T}: Destroy target creature that dealt damage to you this turn."

    keywords(Keyword.EXALTED)

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.dealtDamageToSourceControllerThisTurn())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Chris Rahn"
        flavorText = "\"To trespass so far from home is to ask for a lonesome grave.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f1a67fd-6736-4f2b-8ed3-57a0a6afb98f.jpg?1783942468"
    }
}
