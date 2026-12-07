package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SkipStepOrPhase

/**
 * Dragon Appeasement
 * {3}{B}{R}{G}
 * Enchantment
 *
 * Skip your draw step.
 * Whenever you sacrifice a creature, you may draw a card.
 *
 * The skip is Necropotence's static [SkipStepOrPhase] on the draw step; the draw is Smothering
 * Abomination's sacrifice trigger made optional.
 */
val DragonAppeasement = card("Dragon Appeasement") {
    manaCost = "{3}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Enchantment"
    oracleText = "Skip your draw step.\nWhenever you sacrifice a creature, you may draw a card."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Creature)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Paul Bonner"
        flavorText = "\"Look there—they carry that one upon a sedan chair. It must be their leader. " +
            "Wait . . . Oh! Perhaps not.\"\n—Kaeda, aven scout"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bb8fb53-000a-4a04-afdf-38f2cd052c72.jpg?1783942416"

        ruling("2009-05-01", "Dragon Appeasement itself doesn't allow you to sacrifice any creatures. Its last ability triggers whenever you sacrifice a creature because some other spell, ability, or cost instructed you to.")
    }
}
