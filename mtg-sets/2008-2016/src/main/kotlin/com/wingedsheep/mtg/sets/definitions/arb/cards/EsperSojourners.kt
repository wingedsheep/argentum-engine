package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Esper Sojourners
 * {W}{U}{B}
 * Artifact Creature — Vedalken Wizard
 * 2/3
 * When you cycle this card and when this creature dies, you may tap or untap target permanent.
 * Cycling {2}{U}
 *
 * The oracle's "and when" is two triggers sharing one effect: [Triggers.self.isCycled] and
 * [Triggers.self.dies]. "Tap or untap" is a two-mode choice under the "you may", the same shape
 * as Captain of the Mists.
 */
val EsperSojourners = card("Esper Sojourners") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "BUW"
    typeLine = "Artifact Creature — Vedalken Wizard"
    power = 2
    toughness = 3
    oracleText = "When you cycle this card and when this creature dies, you may tap or untap target permanent.\n" +
        "Cycling {2}{U} ({2}{U}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{U}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent), "Tap target"),
                    Mode.noTarget(Effects.Untap(permanent), "Untap target"),
                ),
                countsAsModalSpell = false,
            )
        )
        description = "When you cycle this card, you may tap or untap target permanent."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent), "Tap target"),
                    Mode.noTarget(Effects.Untap(permanent), "Untap target"),
                ),
                countsAsModalSpell = false,
            )
        )
        description = "When this creature dies, you may tap or untap target permanent."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "107"
        artist = "John Avon"
        flavorText = "The wilder the frontier, the greater the need for a controlling hand."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/896d502a-d9c3-4101-92af-a8c9d945f47b.jpg"
    }
}
