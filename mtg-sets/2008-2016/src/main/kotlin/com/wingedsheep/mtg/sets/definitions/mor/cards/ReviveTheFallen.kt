package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Revive the Fallen — Morningtide #76
 * {1}{B} · Sorcery
 *
 * Return target creature card from a graveyard to its owner's hand. Clash with an opponent. If you win,
 * return Revive the Fallen to its owner's hand.
 *
 * - "a graveyard" is any player's graveyard, so the target filter has no `ownedByYou()`; [Effects.Move]
 *   to [Zone.HAND] puts the card in its owner's hand (the Disturbing Plot shape).
 * - The rebuy is the Research the Deep shape: on a win, `CardSource.Entity(EffectTarget.Self)` gathers
 *   the resolving spell off the stack into its owner's hand during resolution, so the CR 608.2n graveyard
 *   step finds nothing to move.
 */
val ReviveTheFallen = card("Revive the Fallen") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return target creature card from a graveyard to its owner's hand. Clash with an opponent. " +
        "If you win, return Revive the Fallen to its owner's hand. (Each clashing player reveals the top card " +
        "of their library, then puts that card on their choice of the top or bottom. A player wins if their " +
        "card had a greater mana value.)"

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature, zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.HAND) then
            Patterns.Mechanic.clash(
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b0aa3c8-9e11-4917-956b-35b77a100761.jpg?1783942790"
        ruling(
            "2008-04-01",
            "If you win the clash, the spell moves from the stack to your hand as part of its resolution. " +
                "It never hits the graveyard. If you don't win the clash, the spell is put into the graveyard " +
                "from the stack as normal."
        )
        ruling(
            "2008-04-01",
            "If the spell is countered or doesn't resolve for any reason (for example, if all its targets " +
                "become illegal), none of its effects happen. There is no clash, and the spell card won't be " +
                "returned to your hand."
        )
    }
}
