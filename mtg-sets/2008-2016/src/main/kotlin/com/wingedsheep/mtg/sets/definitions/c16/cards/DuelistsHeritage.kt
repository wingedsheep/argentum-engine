package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DuelistsHeritage = card("Duelist's Heritage") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever one or more creatures attack, you may have target attacking creature gain double strike " +
        "until end of turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        optional = true
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Lake Hurwitz"
        flavorText = "The best techniques outlive their creators."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/003db299-c62b-405e-9833-5ebaef9c8301.jpg?1783937091"
        ruling("2016-11-08", "The ability of Duelist's Heritage triggers whenever any player attacks with one or more creatures, not just when you do. You know which players and planeswalkers the creatures are attacking before you choose the target creature.")
    }
}
