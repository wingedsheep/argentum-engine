package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AsgardianInspiration = card("Asgardian Inspiration") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Exile the top card of your library. You may play it this turn.\n" +
        "Whenever a source you control deals noncombat damage to an opponent, you may pay {2}. If you do, " +
        "return this card from your graveyard to your hand."

    spell {
        effect = Patterns.Exile.impulse(1)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.Opponent, damageType = DamageType.NonCombat)
        triggerZones = setOf(Zone.GRAVEYARD)
        effect = Effects.MayPay(ManaCost.parse("{2}"), Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "678"
        artist = "Nathaniel Himawan"
        flavorText = "\"Mayhaps you've fought a Thor, but you've never fought this Thor.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1fe7eef-2636-484f-b476-4dc9c9dbfddd.jpg?1783903053"
    }
}
