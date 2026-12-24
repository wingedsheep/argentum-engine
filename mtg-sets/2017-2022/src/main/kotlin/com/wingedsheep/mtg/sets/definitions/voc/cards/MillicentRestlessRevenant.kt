package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient

val MillicentRestlessRevenant = card("Millicent, Restless Revenant") {
    manaCost = "{5}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Spirit Soldier"
    power = 4
    toughness = 4
    oracleText = "Affinity for Spirits (This spell costs {1} less to cast for each Spirit you control.)\n" +
        "Flying\n" +
        "Whenever Millicent or another nontoken Spirit you control dies or deals combat damage to a " +
        "player, create a 1/1 white Spirit creature token with flying."

    keywordAbility(KeywordAbility.AffinityForSubtype(Subtype.SPIRIT))

    keywords(Keyword.FLYING)

    val spirit = Triggers.a(
        GameObjectFilter.Any.sourceItself() or GameObjectFilter.Creature.nontoken().youControl().withSubtype("Spirit")
    )

    triggeredAbility {
        trigger = Triggers.or(
            spirit.dies(),
            spirit.dealsCombatDamage(Recipient.AnyPlayer)
        )
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/6/b/6bee4081-5d74-4cc2-ba2f-887bc8799513.jpg?1783924700"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Denman Rooke"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b86b538-0766-440d-a2cd-f5d5bfcfb010.jpg?1783925010"
    }
}
