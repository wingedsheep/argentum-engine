package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JandorFortunedTraveler = card("Jandor, Fortuned Traveler") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Citizen"
    power = 2
    toughness = 4
    oracleText = "Each Beast, Camel, Horse, Elephant, and Wolf creature you control is a Mount in addition to its " +
        "other types and has saddle 2. (Tap any number of other creatures you control with total power 2 " +
        "or more: That Mount becomes saddled until end of turn. Saddle only as a sorcery.)\n" +
        "Whenever a saddled creature you control attacks, it gets +2/+2 until end of turn. Draw a card. " +
        "Create a Food token."

    val mounts = GroupFilter(GameObjectFilter.Creature.youControl().withAnySubtype("Beast", "Camel", "Horse", "Elephant", "Wolf"))

    staticAbility {
        ability = GrantSubtype("Mount", mounts)
    }

    staticAbility {
        ability = GrantKeyword(KeywordAbility.grantedSaddle(2), mounts)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().saddled()).attacks()
        effect = Effects.ModifyStats(2, 2, EffectTarget.TriggeringEntity) then Effects.DrawCards(1) then Effects.CreateFood()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Justin Gerard"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05c31120-7d4a-42d9-adad-53970fdf566e.jpg?1796744294"
    }
}
