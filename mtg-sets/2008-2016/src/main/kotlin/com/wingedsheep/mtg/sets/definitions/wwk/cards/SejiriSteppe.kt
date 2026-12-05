package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sejiri Steppe — Worldwake #142 (canonical printing)
 * Land
 *
 * This land enters tapped.
 * When this land enters, target creature you control gains protection from the color of your
 *   choice until end of turn.
 * {T}: Add {W}.
 *
 * The protection grant is Mother of Runes's shape (color chosen on resolution), carried on an
 * enters trigger.
 */
val SejiriSteppe = card("Sejiri Steppe") {
    manaCost = ""
    colorIdentity = "W"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "When this land enters, target creature you control gains protection from the color of your choice until end of turn.\n" +
        "{T}: Add {W}."

    replacementEffect(EntersTapped())

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(t))
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/668f5732-da88-4d42-9186-70cfef81f689.jpg"
    }
}
