package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Pardic Lancer
 * {4}{R}
 * Creature — Human Barbarian
 * 3/2
 * Discard a card at random: This creature gets +1/+0 and gains first strike until end of turn.
 */
val PardicLancer = card("Pardic Lancer") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    oracleText = "Discard a card at random: This creature gets +1/+0 and gains first strike until end of turn."
    power = 3
    toughness = 2
    activatedAbility {
        cost = Costs.DiscardAtRandom(1)
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "Justin Sweet"
        flavorText = "He gets to the point right away."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f487a6a7-066a-49bb-ab76-d79fc4300c29.jpg"
    }
}
