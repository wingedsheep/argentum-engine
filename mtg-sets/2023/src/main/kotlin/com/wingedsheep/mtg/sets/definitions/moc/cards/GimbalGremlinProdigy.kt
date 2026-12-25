package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val GimbalGremlinProdigy = card("Gimbal, Gremlin Prodigy") {
    manaCost = "{2}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Gremlin Artificer"
    power = 4
    toughness = 4
    oracleText = "Artifact creatures you control have trample.\n" +
        "At the beginning of your end step, create a 0/0 red Gremlin artifact creature token. Put X +1/+1 " +
        "counters on it, where X is the number of differently named artifact tokens you control."

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Gremlin"),
            colors = setOf(Color.RED),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/2/3/23854999-2691-491c-aa7d-81f269e23b4e.jpg?1783916647"
        ) then Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact.token()).distinctNames(),
            CollectionSlot.CreatedTokens.asTarget
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Fajareka Setiawan"
        flavorText = "You are what you eat, and everything he'd eaten was brilliant."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a9aa899-752b-4106-89ba-9475ee777d41.jpg?1783917294"
        ruling("2023-04-14", "To determine the number of differently named artifact tokens you control, count each artifact token you control once, but only if its English name isn’t exactly the same as another artifact token you’ve already counted this way.")
        ruling("2023-04-14", "A token’s name is its subtypes plus the word “Token” unless it’s copying another object or it was given a specific name by the effect that created it. For example, the tokens created by Gimbal’s last ability are named “Gremlin Token.” These tokens have the same name as the 2/2 red Gremlin creature tokens created by Release the Gremlins.")
    }
}
