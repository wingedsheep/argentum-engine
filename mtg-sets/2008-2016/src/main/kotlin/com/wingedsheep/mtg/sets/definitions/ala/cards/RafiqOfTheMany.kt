package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rafiq of the Many — Shards of Alara #185 (canonical printing)
 * {1}{G}{W}{U} · Legendary Creature — Human Knight · 3/3
 *
 * Exalted
 * Whenever a creature you control attacks alone, it gains double strike until end of turn.
 *
 * Same shape as Battlegrace Angel: exalted is engine-handled from the keyword, and the
 * attacks-alone trigger grants double strike to the lone attacker ([EffectTarget.TriggeringEntity]).
 */
val RafiqOfTheMany = card("Rafiq of the Many") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Legendary Creature — Human Knight"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)\n" +
        "Whenever a creature you control attacks alone, it gains double strike until end of turn."
    power = 3
    toughness = 3

    keywords(Keyword.EXALTED)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.TriggeringEntity)
        description = "Whenever a creature you control attacks alone, it gains double strike until end of turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "185"
        artist = "Michael Komarck"
        flavorText = "Many sigils, one purpose."
        imageUri = "https://cards.scryfall.io/normal/front/2/4/249c188d-c11d-46f7-a2d8-a67df4ba401b.jpg?1783942541"
        ruling(
            "2008-10-01",
            "If you attack with multiple creatures, but then all but one are removed from combat, your exalted " +
                "abilities won't trigger."
        )
    }
}
