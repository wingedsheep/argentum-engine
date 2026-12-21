package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cloudchaser Kestrel
 * {1}{W}{W}
 * Creature — Bird
 * 2/2
 * Flying
 * When this creature enters, destroy target enchantment.
 * {W}: Target permanent becomes white until end of turn.
 *
 * "Becomes white" replaces the permanent's colors (Layer 5), Purelace's [Effects.ChangeColor]
 * shape bounded by [Duration.EndOfTurn].
 */
val CloudchaserKestrel = card("Cloudchaser Kestrel") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, destroy target enchantment.\n" +
        "{W}: Target permanent becomes white until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val victim = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(victim)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChangeColor(permanent, setOf(Color.WHITE), Duration.EndOfTurn)
        description = "{W}: Target permanent becomes white until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87003295-fd7c-489a-b724-b76eef187b57.jpg?1783943257"
    }
}
