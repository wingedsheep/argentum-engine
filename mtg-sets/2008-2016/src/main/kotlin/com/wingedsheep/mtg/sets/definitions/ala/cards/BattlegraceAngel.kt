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
 * Battlegrace Angel — Shards of Alara #6 (canonical printing)
 * {3}{W}{W} · Creature — Angel · 4/4
 *
 * Flying
 * Exalted
 * Whenever a creature you control attacks alone, it gains lifelink until end of turn.
 *
 * Exalted is engine-handled from the keyword. The lifelink ability is the attacks-alone trigger
 * shared with Finest Hour / Sovereigns of Lost Alara, granting lifelink to the lone attacker
 * ([EffectTarget.TriggeringEntity]) until end of turn.
 */
val BattlegraceAngel = card("Battlegrace Angel") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    oracleText = "Flying\n" +
        "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)\n" +
        "Whenever a creature you control attacks alone, it gains lifelink until end of turn."
    power = 4
    toughness = 4

    keywords(Keyword.FLYING, Keyword.EXALTED)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.TriggeringEntity)
        description = "Whenever a creature you control attacks alone, it gains lifelink until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9be1142-3ba8-4915-9541-757e59ed046c.jpg?1783942583"
        ruling(
            "2009-10-01",
            "Battlegrace Angel could cause a creature to have multiple instances of lifelink. If a creature has " +
                "multiple instances of lifelink, they are redundant. You'll still only gain life equal to the " +
                "damage dealt."
        )
        ruling(
            "2008-10-01",
            "If you attack with multiple creatures, but then all but one are removed from combat, your exalted " +
                "abilities won't trigger."
        )
    }
}
