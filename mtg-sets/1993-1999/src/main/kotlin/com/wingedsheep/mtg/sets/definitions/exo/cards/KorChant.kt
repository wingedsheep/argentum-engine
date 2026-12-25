package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val KorChant = card("Kor Chant") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "All damage that would be dealt this turn to target creature you control by a source of your " +
        "choice is dealt to another target creature instead."

    spell {
        val shielded = target(TargetFilter.CreatureYouControl)
        val recipient = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = shielded,
            redirectTo = recipient,
            scope = RedirectScope.CONTINUOUS
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "John Matson"
        flavorText = "The true treasure no thief can touch."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dc61cc3-0312-44f4-9c23-4fc37c3fbbd5.jpg?1783946531"
        ruling("2021-03-19", "You choose the two target creatures as you cast Kor Chant, but you choose the source as it resolves.")
        ruling("2021-03-19", "The damage dealt to the second target creature is dealt by the original source of damage, not by Kor Chant.")
        ruling("2021-03-19", "If the second target creature is no longer on the battlefield as the damage is dealt, the damage isn't redirected away from its original recipient. The same is true if the second target creature isn't a creature (or a planeswalker) at that time.")
    }
}
