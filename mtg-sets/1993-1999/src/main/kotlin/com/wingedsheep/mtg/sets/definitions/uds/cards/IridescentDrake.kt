package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Iridescent Drake
 * {3}{U}
 * Creature — Drake
 * 2/2
 * Flying
 * When this creature enters, put target Aura card from a graveyard onto the battlefield under your control attached to this creature.
 */
val IridescentDrake = card("Iridescent Drake") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    oracleText = "Flying\nWhen this creature enters, put target Aura card from a graveyard onto the battlefield under your control attached to this creature."
    power = 2
    toughness = 2
    keywords(Keyword.FLYING)
    triggeredAbility {
        trigger = Triggers.self.enters()
        target(TargetFilter.CardInGraveyard.withSubtype(Subtype.AURA))
        effect = Effects.Pipeline {
            move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = EffectTarget.Self)
        }
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70cbc36d-3391-4086-9b81-fb1ef0b83046.jpg"
    }
}
