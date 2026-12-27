package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PoisonBladeMentor = card("Poison-Blade Mentor") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 2
    toughness = 1
    oracleText = "Deathtouch (Any amount of damage this deals to a creature is enough to destroy it.)\n" +
        "Whenever this creature attacks, another target Assassin you control gains deathtouch until end of turn."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.PermanentYouControl.other().withSubtype(Subtype.ASSASSIN))
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "288"
        artist = "Xabi Gaztelua"
        flavorText = "\"The poison is no substitute for accuracy. Don't expect it to do your job for you.\"\n—Pierre Bellec"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3efb96a-a722-493a-be0e-a64583f8c3df.jpg?1783910895"
    }
}
