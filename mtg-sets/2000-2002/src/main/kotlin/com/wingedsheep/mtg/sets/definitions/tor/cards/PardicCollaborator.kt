package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Pardic Collaborator
 * {3}{R}
 * Creature — Human Barbarian
 * 2/2
 * First strike
 * {B}: This creature gets +1/+1 until end of turn.
 */
val PardicCollaborator = card("Pardic Collaborator") {
    manaCost = "{3}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Barbarian"
    oracleText = "First strike\n{B}: This creature gets +1/+1 until end of turn."
    power = 2
    toughness = 2
    keywords(Keyword.FIRST_STRIKE)
    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Pete Venters"
        flavorText = "\"We've been taught that strength is everything. So how can an alliance with the strongest be a betrayal?\""
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9a60f33-1d1a-4c7c-9eb2-d9fc0d56b127.jpg"
    }
}
