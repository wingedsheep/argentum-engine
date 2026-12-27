package com.wingedsheep.mtg.sets.definitions.tla.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Earth Kingdom Jailer
 * {2}{W}
 * Creature — Human Soldier Ally
 * 3/3
 *
 * When this creature enters, exile up to one target artifact, creature, or enchantment
 * an opponent controls with mana value 3 or greater until this creature leaves the
 * battlefield.
 *
 * "Up to one target" is an optional target ([TargetPermanent.optional]); the exile lasts as long as
 * this creature does ([Effects.MoveUntilSourceLeaves]).
 */
val EarthKingdomJailer = card("Earth Kingdom Jailer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier Ally"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, exile up to one target artifact, creature, or enchantment an opponent controls with mana value 3 or greater until this creature leaves the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(
            TargetFilter(
                GameObjectFilter.ArtifactCreatureOrEnchantment
                    .opponentControls()
                    .manaValueAtLeast(3)
            ),
            optional = true,
        )
        effect = Effects.MoveUntilSourceLeaves(permanent, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Danciao"
        flavorText = "\"Go ahead and run. My ostrich-horse loves a good chase.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9207362c-3605-4794-803f-ad1d0175fcca.jpg?1764119978"
    }
}
