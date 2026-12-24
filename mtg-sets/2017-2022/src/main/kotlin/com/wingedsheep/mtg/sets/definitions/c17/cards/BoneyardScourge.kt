package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoneyardScourge = card("Boneyard Scourge") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Dragon"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever a Dragon you control dies while this card is in your graveyard, you may pay {1}{B}. If " +
        "you do, return this card from your graveyard to the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl().withSubtype(Subtype.DRAGON)).dies()
        triggerZones = setOf(Zone.GRAVEYARD)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{B}"),
            then = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Grzegorz Rutkowski"
        flavorText = "Death arrives on tattered wings and stolen bones."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55a3a094-48c5-4da5-8626-e30a0e8d8f3a.jpg?1783935947"
        ruling("2017-08-25", "If Boneyard Scourge leaves your graveyard before its triggered ability resolves, it won't be returned to the battlefield.")
        ruling("2017-08-25", "If Boneyard Scourge dies at the same time as another Dragon you control, its ability won't trigger.")
    }
}
