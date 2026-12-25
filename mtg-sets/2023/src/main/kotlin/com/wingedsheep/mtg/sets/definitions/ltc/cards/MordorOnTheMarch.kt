package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MordorOnTheMarch = card("Mordor on the March") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Exile a creature card from your graveyard. Create a token that's a copy of it. It gains haste " +
        "until end of turn. Exile it at the beginning of the next end step.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    keywords(Keyword.STORM)

    spell {
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val chosen = chooseExactly(1, from = cards, prompt = "Exile a creature card to copy")
            exile(chosen)
            ifNotEmpty(chosen) {
                run(Effects.CreateTokenCopyOfTarget(chosen.asTarget, exileAtStep = Step.END))
                run(Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "512"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d553b1e-701b-4f09-80ce-2a16ab53e316.jpg?1783914194"
        ruling("2023-11-03", "Any enters-the-battlefield abilities of the copied creature card will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature card will also work.")
        ruling("2023-11-03", "Spells cast from zones other than a player's hand and spells that were countered or otherwise failed to resolve are still counted by the storm ability.")
        ruling("2023-11-03", "If Mordor on the March creates multiple tokens due to a replacement effect (such as the one Doubling Season creates), each of those tokens will gain haste, and you'll exile each of them at the beginning of the next end step.")
        ruling("2023-11-03", "The token copies exactly what was printed on the original creature card and nothing else.")
        ruling("2023-11-03", "If another creature becomes a copy of, or enters the battlefield as, a copy of the token, that creature will copy the creature card the token is copying. However, the new copy won't gain haste and you won't exile it at the beginning of the next end step.")
        ruling("2023-11-03", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won't affect the copies.")
        ruling("2023-11-03", "The copies of Mordor on the March created by its storm ability are put directly onto the stack. They aren't cast and won't be counted by other spells with storm cast later in the turn.")
        ruling("2023-11-03", "If the copied creature card has {X} in its mana cost, X is 0.")
    }
}
