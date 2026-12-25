package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ScrivTheObligator = card("Scriv, the Obligator") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Inkling Bird"
    power = 2
    toughness = 3
    oracleText = "Flying, deathtouch\n" +
        "Whenever Scriv enters or attacks, create a white Aura enchantment token named Contract attached " +
        "to target creature an opponent controls. The token has enchant creature and \"Whenever enchanted " +
        "creature attacks, it gets +2/+0 until end of turn if it's attacking one of your opponents. " +
        "Otherwise, its controller loses 2 life.\""

    keywords(Keyword.FLYING, Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.CreateAuraToken("Contract", t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "9"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c133a860-7b8d-485d-b9a2-bf8ae3a68f47.jpg?1783903867"
        ruling("2026-03-20", "If the target creature is an illegal target as Scriv's last ability tries to resolve, it won't resolve and none of its effects will happen. The Contract token won't be created.")
        ruling("2026-03-20", "In the rare case that the target creature is a legal target as Scriv's first ability resolves but the target creature can't legally be enchanted by the Contract token, the token won't be created at all.")
    }
}
