package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Desertion = card("Desertion") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If an artifact or creature spell is countered this way, put that card onto " +
        "the battlefield under your control instead of into its owner's graveyard."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(GameObjectFilter.CreatureOrArtifact, spell),
            then = Effects.CounterSpellToBattlefield(),
            otherwise = Effects.CounterSpell()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Richard Kane Ferguson"
        flavorText = "First the insult, then the injury."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a2a1779-af08-4a9a-aba4-e6892ce2332c.jpg?1783947001"
        ruling("2024-04-12", "This spell includes a replacement effect. If the target is an artifact or creature spell, it never goes to the graveyard.")
        ruling("2004-10-04", "The card is put onto the battlefield, but any effects that check if the original card was \"cast from your hand\" will not trigger or otherwise consider the card to have been cast from your hand. The card was put onto the battlefield by the effect of Desertion instead.")
        ruling("2004-10-04", "If the spell is not countered (because the spell it targets can't be countered), then this card's ability does not put the card onto the battlefield. The spell continues to resolve as normal.")
    }
}
