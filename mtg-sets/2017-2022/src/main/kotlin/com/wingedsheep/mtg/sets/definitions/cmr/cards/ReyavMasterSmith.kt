package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReyavMasterSmith = card("Reyav, Master Smith") {
    manaCost = "{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Dwarf Artificer"
    power = 2
    toughness = 2
    oracleText = "Whenever a creature you control that's enchanted or equipped attacks, that creature gains double " +
        "strike until end of turn."

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.youControl()
                .withStatePredicate(StatePredicate.Or(listOf(StatePredicate.IsEnchanted, StatePredicate.IsEquipped)))
        ).attacks()
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "290"
        artist = "Scott Murphy"
        flavorText = "\"There's always room for improvement.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90307dd6-196d-4d51-9b3f-6ff339882d31.jpg?1783928769"
        ruling("2020-11-10", "If a creature you control that's enchanted and equipped attacks, Reyav's ability will trigger only once for that creature. (Don't worry. Multiple instances of double strike are redundant. You're not missing much.)")
        ruling("2020-11-10", "The creature needs to be enchanted or equipped at the moment it's declared as an attacker to cause Reyav's ability to trigger. If the creature is no longer enchanted or equipped (or no longer attacking) as the ability tries to resolve, the ability still resolves.")
    }
}
