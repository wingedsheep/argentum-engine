package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PeggyCarterSecretAgent = card("Peggy Carter, Secret Agent") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Spy Hero"
    power = 2
    toughness = 1
    oracleText = "Whenever a creature you control attacks alone, it gains indestructible until end of turn. (Damage " +
        "and effects that say \"destroy\" don't destroy it.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "523"
        artist = "Michael MacRae"
        flavorText = "\"A lot of people told me I could never do this work. I've been proving those people wrong my whole life.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f98293e-9d94-4185-8546-8beaf281dfa3.jpg?1783903106"
    }
}
