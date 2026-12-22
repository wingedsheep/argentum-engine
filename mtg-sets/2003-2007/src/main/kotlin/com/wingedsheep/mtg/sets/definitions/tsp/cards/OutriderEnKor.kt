package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Outrider en-Kor — Time Spiral #31
 * {2}{W} · Creature — Kor Rebel Knight · 2/2 · Uncommon
 *
 * Flanking
 * {0}: The next 1 damage that would be dealt to this creature this turn is dealt to target
 * creature you control instead.
 *
 * Each resolution creates its own one-point redirection shield, so activating it several times
 * moves several points, each to its own target. The original source still deals the damage, and a
 * shield whose recipient has left the battlefield or stopped being a creature or planeswalker
 * redirects nothing.
 */
val OutriderEnKor = card("Outrider en-Kor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Rebel Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature you control instead."

    keywords(Keyword.FLANKING)

    activatedAbility {
        cost = Costs.Free
        val recipient = target(TargetFilter.CreatureYouControl)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Self),
            redirectTo = recipient,
            amount = 1
        )
        description = "{0}: The next 1 damage that would be dealt to this creature this turn is dealt to target creature you control instead."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3e0d923-d94f-4f12-a025-86587b18878f.jpg?1783943251"
        ruling("2021-03-19", "After Outrider en-Kor's activated ability has resolved, if multiple sources would deal damage to Outrider en-Kor simultaneously that turn (which can happen if Outrider en-Kor is blocked by multiple creatures, for example), you choose which source has its 1 damage redirected. If Outrider en-Kor's ability has resolved more than once that turn, you may choose a different source for each redirection effect.")
        ruling("2021-03-19", "The damage dealt to the target is dealt by the original source of damage, not by Outrider en-Kor.")
        ruling("2021-03-19", "If the targeted creature leaves the battlefield after the activated ability resolves but before Outrider en-Kor would be dealt damage, the damage isn't redirected away from Outrider en-Kor. The same is true if the target is no longer a creature (or a planeswalker) at that time.")
    }
}
