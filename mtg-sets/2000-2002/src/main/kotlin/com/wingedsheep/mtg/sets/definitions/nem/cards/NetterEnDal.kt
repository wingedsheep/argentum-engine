package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NetterEnDal = card("Netter en-Dal") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}, Discard a card: Target creature can't attack this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap, Costs.Discard())
        val t = target(TargetFilter.Creature)
        effect = Effects.CantAttack(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Matt Cavotta"
        flavorText = "The wizard's vocabulary of mogg profanities increased with every net she cast."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2190649d-f898-4693-8ccf-80e6709d8496.jpg?1783945841"
        ruling("2004-10-04", "The ability only does something if used before attackers are declared during a turn. If used after the creature is declared as an attacker, nothing happens.")
    }
}
