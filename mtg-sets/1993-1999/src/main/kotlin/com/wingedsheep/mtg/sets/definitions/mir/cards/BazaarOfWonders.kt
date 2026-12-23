package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BazaarOfWonders = card("Bazaar of Wonders") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "World Enchantment"
    oracleText = "When this enchantment enters, exile all graveyards.\n" +
        "Whenever a player casts a spell, counter it if a card with the same name is in a graveyard or a " +
        "nontoken permanent with the same name is on the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            exile(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Any)))
        }
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        val matches = GameObjectFilter.Any.sharingNameWith(EffectTarget.TriggeringEntity)
        effect = Effects.If(
            Conditions.Any(
                Conditions.AnyPlayerControls(matches.nontoken()),
                Conditions.CompareAmounts(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, matches), ComparisonOperator.GT, 0)
            ),
            Effects.CounterTriggeringSpell()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78e7a165-e135-4b85-943d-8352b6e65870.jpg?1783947112"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
