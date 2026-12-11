package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lunk Errant — MOR #94
 * {5}{R} · Creature — Giant Warrior 4/4
 *
 * Whenever this creature attacks alone, it gets +1/+1 and gains trample until end of turn.
 */
val LunkErrant = card("Lunk Errant") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks alone, it gets +1/+1 and gains trample until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.Alone))
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
        description = "Whenever this creature attacks alone, it gets +1/+1 and gains trample until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Warren Mahy"
        flavorText = "\"One's plenty,\" observed the merrow. \"Way too plenty,\" agreed the boggart."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f459acfa-a9db-43c6-b0e9-ed66d772a335.jpg?1783942786"
    }
}
