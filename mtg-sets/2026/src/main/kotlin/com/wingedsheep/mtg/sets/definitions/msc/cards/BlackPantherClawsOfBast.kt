package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackPantherClawsOfBast = card("Black Panther, Claws of Bast") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 3
    toughness = 3
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)\n" +
        "Whenever a creature you control attacks alone, put a +1/+1 counter on it."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "829"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"As guardian of Wakanda, I would not ask my people to risk danger in my stead.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cb5a5ad-35fb-4e90-bc8b-d70a9d3bfba7.jpg?1783903001"
    }
}
