package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val DirectorNickFury = card("Director Nick Fury") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Spy Hero"
    power = 2
    toughness = 4
    oracleText = "Hero spells you cast cost {1} less to cast.\n" +
        "Whenever you attack, look at the top four cards of your library. You may reveal a Hero card from " +
        "among them and put that card into your hand. Put the rest on the bottom of your library in a " +
        "random order."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Hero")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            4, GameObjectFilter.Any.withSubtype("Hero"), "You may reveal a Hero card and put it into your hand"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "81"
        artist = "Javier Charro"
        flavorText = "\"All the heroes are out there fighting their own battles. Someone has to connect the dots.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a19d4ec-399a-4371-acc3-0956dd4dcb84.jpg?1783903269"
    }
}
