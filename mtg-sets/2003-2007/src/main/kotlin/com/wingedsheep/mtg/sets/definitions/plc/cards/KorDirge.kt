package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Kor Dirge
 * {2}{B}
 * Instant
 * All damage that would be dealt this turn to target creature you control by a source of your choice
 * is dealt to another target creature instead.
 *
 * Both creatures are targeted on cast; the source is chosen on resolution and isn't targeted.
 */
val KorDirge = card("Kor Dirge") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "All damage that would be dealt this turn to target creature you control by a source of " +
        "your choice is dealt to another target creature instead."

    spell {
        val shielded = target(TargetFilter.CreatureYouControl)
        val recipient = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = shielded,
            redirectTo = recipient,
            scope = RedirectScope.CONTINUOUS,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "87"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Rath's new evincar eliminated the brutish moggs and took a new slave race, one more " +
            "reminiscent of her own feline grace."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6e1ec29-508f-4e5e-b601-79e27743bcea.jpg?1783943151"
        ruling(
            "2021-03-19",
            "You choose the two target creatures as you cast Kor Dirge, but you choose the source as it resolves."
        )
        ruling(
            "2021-03-19",
            "The damage dealt to the second target creature is dealt by the original source of damage, not by " +
                "Kor Dirge."
        )
        ruling(
            "2021-03-19",
            "If the second target creature is no longer on the battlefield as the damage is dealt, the damage " +
                "isn't redirected away from its original recipient. The same is true if the second target creature " +
                "isn't a creature (or a planeswalker) at that time."
        )
    }
}
