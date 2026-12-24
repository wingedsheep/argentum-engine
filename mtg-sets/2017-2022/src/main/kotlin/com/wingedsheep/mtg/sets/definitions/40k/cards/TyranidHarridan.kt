package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.events.Recipient

val TyranidHarridan = card("Tyranid Harridan") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 4
    toughness = 4
    oracleText = "Flying, ward {4}\n" +
        "Shrieking Gargoyles — Whenever this creature or another Tyranid you control deals combat damage " +
        "to a player, create a 1/1 blue Tyranid Gargoyle creature token with flying."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{4}")))

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
            Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Tyranid")).dealsCombatDamage(Recipient.AnyPlayer)
        )
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Tyranid", "Gargoyle"),
            colors = setOf(Color.BLUE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/2/0/20171707-0670-42dd-a6c4-f0aa56fc0cd1.jpg?1783920666"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dff00a51-977e-43ba-a4bf-b251e62f1100.jpg?1783920831"
    }
}
