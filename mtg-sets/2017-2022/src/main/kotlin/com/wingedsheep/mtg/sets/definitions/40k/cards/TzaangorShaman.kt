package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val TzaangorShaman = card("Tzaangor Shaman") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Mutant Shaman"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Sorcerous Elixir — Whenever this creature deals combat damage to a player, copy the next instant " +
        "or sorcery spell you cast this turn when you cast it. You may choose new targets for the copy."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CopyNextSpellCast()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146★"
        artist = "Wisnu Tan"
        flavorText = "Tzeentch's beastmen twist reality as they themselves are twisted."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/0649cc35-80e6-403a-aef3-d8c1ee35f67b.jpg?1783920829"
        ruling("2022-10-07", "If Tzaangor Shaman deals combat damage to a player more than one time in a turn, perhaps because it has gained double strike, its delayed triggered ability will trigger that many times when you cast your next instant or sorcery spell this turn.")
    }
}
